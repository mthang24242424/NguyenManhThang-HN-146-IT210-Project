package com.example.smart_healthcare.controller;

import com.example.smart_healthcare.dto.request.AppointmentRequest;
import com.example.smart_healthcare.dto.request.UpdateProfileRequest;
import com.example.smart_healthcare.dto.response.AppointmentResponse;
import com.example.smart_healthcare.dto.response.MedicalRecordResponse;
import com.example.smart_healthcare.model.Doctor;
import com.example.smart_healthcare.model.Specialty;
import com.example.smart_healthcare.model.User;
import com.example.smart_healthcare.model.UserProfile;
import com.example.smart_healthcare.repository.UserProfileRepository;
import com.example.smart_healthcare.service.AppointmentService;
import com.example.smart_healthcare.service.AuthService;
import com.example.smart_healthcare.service.PatientService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/patient")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;
    private final AppointmentService appointmentService;
    private final AuthService authService;
    private final UserProfileRepository userProfileRepository;

    // Helper lấy user từ session
    private User getSessionUser(HttpSession session) {
        return (User) session.getAttribute("loggedInUser");
    }

    // GET /patient/dashboard
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User user = getSessionUser(session);
        List<AppointmentResponse> appointments =
                appointmentService.getPatientAppointments(user.getUserId());

        model.addAttribute("user", user);
        model.addAttribute("appointments", appointments);
        return "patient/dashboard";
    }

    // GET /patient/profile
    @GetMapping("/profile")
    public String profilePage(HttpSession session, Model model) {
        User user = getSessionUser(session);
        UserProfile profile = userProfileRepository
                .findByUserUserId(user.getUserId())
                .orElse(new UserProfile());

        UpdateProfileRequest request = UpdateProfileRequest.builder()
                .fullName(profile.getFullName())
                .email(profile.getEmail())
                .phone(profile.getPhone())
                .dob(profile.getDob())
                .gender(profile.getGender())
                .address(profile.getAddress())
                .build();

        model.addAttribute("user", user);
        model.addAttribute("profileRequest", request);
        return "patient/profile";
    }

    // POST /patient/profile
    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("profileRequest") UpdateProfileRequest request,
                                BindingResult bindingResult,
                                HttpSession session,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("user", getSessionUser(session));
            return "patient/profile";
        }

        User user = getSessionUser(session);
        try {
            authService.updateProfile(user.getUserId(), request);
            redirectAttributes.addFlashAttribute("success", "Cap nhat ho so thanh cong!");
            return "redirect:/patient/profile";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("user", user);
            return "patient/profile";
        }
    }

    // GET /patient/book-appointment - Bước 1: Chọn chuyên khoa
    @GetMapping("/book-appointment")
    public String bookAppointmentPage(HttpSession session, Model model) {
        List<Specialty> specialties = patientService.getAllSpecialties();
        model.addAttribute("user", getSessionUser(session));
        model.addAttribute("specialties", specialties);
        model.addAttribute("appointmentRequest", new AppointmentRequest());
        return "patient/book-appointment";
    }

    // GET /patient/doctors?specialtyId=1 - Bước 2: Lấy danh sách bác sĩ theo chuyên khoa
    @GetMapping("/doctors")
    @ResponseBody
    public List<Doctor> getDoctorsBySpecialty(@RequestParam Long specialtyId) {
        return patientService.getDoctorsBySpecialty(specialtyId);
    }

    // GET /patient/available-slots?doctorId=1&date=2024-12-25T00:00:00
    // Bước 3: Lấy slot còn trống
    @GetMapping("/available-slots")
    @ResponseBody
    public List<LocalDateTime> getAvailableSlots(
            @RequestParam Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        return appointmentService.getAvailableSlots(doctorId, date);
    }

    // POST /patient/book-appointment - Đặt lịch
    @PostMapping("/book-appointment")
    public String bookAppointment(
            @Valid @ModelAttribute("appointmentRequest") AppointmentRequest request,
            BindingResult bindingResult,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("specialties", patientService.getAllSpecialties());
            model.addAttribute("user", getSessionUser(session));
            return "patient/book-appointment";
        }

        User user = getSessionUser(session);
        try {
            appointmentService.bookAppointment(user.getUserId(), request);
            redirectAttributes.addFlashAttribute("success",
                    "Dat lich kham thanh cong!");
            return "redirect:/patient/dashboard";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("specialties", patientService.getAllSpecialties());
            model.addAttribute("user", user);
            return "patient/book-appointment";
        }
    }

    // POST /patient/cancel-appointment/{id} - Hủy lịch (CORE-09)
    @PostMapping("/cancel-appointment/{id}")
    public String cancelAppointment(@PathVariable Long id,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        User user = getSessionUser(session);
        try {
            appointmentService.cancelAppointment(id, user.getUserId());
            redirectAttributes.addFlashAttribute("success", "Huy lich kham thanh cong!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/patient/dashboard";
    }

    // GET /patient/medical-history - Xem lịch sử bệnh án (CORE-07)
    @GetMapping("/medical-history")
    public String medicalHistory(HttpSession session, Model model) {
        User user = getSessionUser(session);
        List<MedicalRecordResponse> records =
                patientService.getMedicalHistory(user.getUserId());

        model.addAttribute("user", user);
        model.addAttribute("records", records);
        return "patient/medical-history";
    }
}