package com.example.smart_healthcare.controller;

import com.example.smart_healthcare.dto.request.LoginRequest;
import com.example.smart_healthcare.dto.request.RegisterRequest;
import com.example.smart_healthcare.enums.Role;
import com.example.smart_healthcare.model.*;
import com.example.smart_healthcare.repository.*;
import com.example.smart_healthcare.service.AuthService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final SpecialtyRepository specialtyRepository;
    private final DoctorRepository doctorRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    // GET /auth/login
    @GetMapping("/login")
    public String loginPage(Model model, HttpSession session) {
        if (session.getAttribute("loggedInUser") != null) {
            return redirectByRole((User) session.getAttribute("loggedInUser"));
        }
        model.addAttribute("loginRequest", new LoginRequest());
        return "auth/login";
    }

    // POST /auth/login
    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("loginRequest") LoginRequest request,
                        BindingResult bindingResult,
                        HttpSession session,
                        Model model) {
        if (bindingResult.hasErrors()) {
            return "auth/login";
        }
        try {
            User user = authService.login(request);
            session.setAttribute("loggedInUser", user);
            session.setMaxInactiveInterval(30 * 60);
            return redirectByRole(user);
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("loginRequest", request);
            return "auth/login";
        }
    }

    // GET /auth/register
    @GetMapping("/register")
    public String registerPage(Model model, HttpSession session) {
        if (session.getAttribute("loggedInUser") != null) {
            return redirectByRole((User) session.getAttribute("loggedInUser"));
        }
        model.addAttribute("registerRequest", new RegisterRequest());
        return "auth/register";
    }

    // POST /auth/register
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerRequest") RegisterRequest request,
                           BindingResult bindingResult,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }
        request.setRole(Role.PATIENT);
        try {
            authService.register(request);
            redirectAttributes.addFlashAttribute("success",
                    "Dang ky thanh cong! Vui long dang nhap.");
            return "redirect:/auth/login";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }

    // GET /auth/logout
    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("success", "Da dang xuat thanh cong.");
        return "redirect:/auth/login";
    }

    // ===================== SETUP (Chi chay 1 lan) =====================

    // GET /auth/setup
    @GetMapping("/setup")
    @ResponseBody
    public String setup() {
        StringBuilder result = new StringBuilder();

        // Tao Admin
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .passwordHash(passwordEncoder.encode("123456"))
                    .role(Role.ADMIN)
                    .active(true)
                    .build();
            admin = userRepository.save(admin);

            UserProfile adminProfile = UserProfile.builder()
                    .user(admin)
                    .fullName("Quan Tri Vien")
                    .email("admin@hospital.com")
                    .phone("0900000001")
                    .build();
            userProfileRepository.save(adminProfile);
            result.append("✓ Tao admin thanh cong (admin / 123456)\n");
        } else {
            result.append("→ Admin da ton tai\n");
        }

        // Tao Doctor
        if (!userRepository.existsByUsername("doctor1")) {
            User doctorUser = User.builder()
                    .username("doctor1")
                    .passwordHash(passwordEncoder.encode("123456"))
                    .role(Role.DOCTOR)
                    .active(true)
                    .build();
            doctorUser = userRepository.save(doctorUser);

            UserProfile doctorProfile = UserProfile.builder()
                    .user(doctorUser)
                    .fullName("BS. Nguyen Van An")
                    .email("doctor1@hospital.com")
                    .phone("0900000002")
                    .build();
            userProfileRepository.save(doctorProfile);

            Specialty specialty = specialtyRepository.findById(1L).orElse(null);
            if (specialty != null) {
                Doctor doctor = Doctor.builder()
                        .user(doctorUser)
                        .specialty(specialty)
                        .licenseNumber("BS-001")
                        .experienceYears(5)
                        .build();
                doctorRepository.save(doctor);
                result.append("✓ Tao doctor1 thanh cong (doctor1 / 123456)\n");
            } else {
                result.append("✗ Chua co chuyen khoa, chay lai sau\n");
            }
        } else {
            result.append("→ Doctor1 da ton tai\n");
        }

        // Tao Doctor 2
        if (!userRepository.existsByUsername("doctor2")) {
            User doctorUser2 = User.builder()
                    .username("doctor2")
                    .passwordHash(passwordEncoder.encode("123456"))
                    .role(Role.DOCTOR)
                    .active(true)
                    .build();
            doctorUser2 = userRepository.save(doctorUser2);

            UserProfile doctorProfile2 = UserProfile.builder()
                    .user(doctorUser2)
                    .fullName("BS. Tran Thi Bich")
                    .email("doctor2@hospital.com")
                    .phone("0900000003")
                    .build();
            userProfileRepository.save(doctorProfile2);

            Specialty specialty2 = specialtyRepository.findById(2L).orElse(null);
            if (specialty2 != null) {
                Doctor doctor2 = Doctor.builder()
                        .user(doctorUser2)
                        .specialty(specialty2)
                        .licenseNumber("BS-002")
                        .experienceYears(8)
                        .build();
                doctorRepository.save(doctor2);
                result.append("✓ Tao doctor2 thanh cong (doctor2 / 123456)\n");
            }
        } else {
            result.append("→ Doctor2 da ton tai\n");
        }

        // Tao Patient mau
        if (!userRepository.existsByUsername("patient1")) {
            User patientUser = User.builder()
                    .username("patient1")
                    .passwordHash(passwordEncoder.encode("123456"))
                    .role(Role.PATIENT)
                    .active(true)
                    .build();
            patientUser = userRepository.save(patientUser);

            UserProfile patientProfile = UserProfile.builder()
                    .user(patientUser)
                    .fullName("Nguyen Thi Binh")
                    .email("patient1@gmail.com")
                    .phone("0900000004")
                    .build();
            userProfileRepository.save(patientProfile);
            result.append("✓ Tao patient1 thanh cong (patient1 / 123456)\n");
        } else {
            result.append("→ Patient1 da ton tai\n");
        }

        result.append("\n=== HUONG DAN ===\n");
        result.append("Admin  : http://localhost:8080/auth/login -> admin / 123456\n");
        result.append("Doctor : http://localhost:8080/auth/login -> doctor1 / 123456\n");
        result.append("Patient: http://localhost:8080/auth/login -> patient1 / 123456\n");
        result.append("\nHoac dang ky Patient moi tai: http://localhost:8080/auth/register\n");

        return result.toString().replace("\n", "<br>");
    }

    // Helper redirect theo role
    private String redirectByRole(User user) {
        return switch (user.getRole()) {
            case ADMIN -> "redirect:/admin/dashboard";
            case DOCTOR -> "redirect:/doctor/dashboard";
            case PATIENT -> "redirect:/patient/dashboard";
            default -> "redirect:/auth/login";
        };
    }
}