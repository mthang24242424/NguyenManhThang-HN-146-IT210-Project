package com.example.smart_healthcare.controller;

import com.example.smart_healthcare.dto.request.MedicineRequest;
import com.example.smart_healthcare.dto.response.PrescriptionResponse;
import com.example.smart_healthcare.model.Medicine;
import com.example.smart_healthcare.model.Specialty;
import com.example.smart_healthcare.model.TestType;
import com.example.smart_healthcare.model.User;
import com.example.smart_healthcare.repository.SpecialtyRepository;
import com.example.smart_healthcare.repository.TestTypeRepository;
import com.example.smart_healthcare.service.AdminService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final SpecialtyRepository specialtyRepository;
    private final TestTypeRepository testTypeRepository;

    private User getSessionUser(HttpSession session) {
        return (User) session.getAttribute("loggedInUser");
    }

    // GET /admin/dashboard
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User user = getSessionUser(session);
        List<PrescriptionResponse> pendingPrescriptions =
                adminService.getPendingPrescriptions();

        model.addAttribute("user", user);
        model.addAttribute("pendingPrescriptions", pendingPrescriptions);
        return "admin/dashboard";
    }

    // ===================== MEDICINE CRUD (CORE-04) =====================

    // GET /admin/medicines
    @GetMapping("/medicines")
    public String medicinesPage(HttpSession session, Model model) {
        User user = getSessionUser(session);
        List<Medicine> medicines = adminService.getAllMedicines();

        model.addAttribute("user", user);
        model.addAttribute("medicines", medicines);
        model.addAttribute("medicineRequest", new MedicineRequest());
        return "admin/medicines";
    }

    // POST /admin/medicines/create
    @PostMapping("/medicines/create")
    public String createMedicine(
            @Valid @ModelAttribute("medicineRequest") MedicineRequest request,
            BindingResult bindingResult,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("user", getSessionUser(session));
            model.addAttribute("medicines", adminService.getAllMedicines());
            model.addAttribute("showModal", true);
            return "admin/medicines";
        }

        try {
            adminService.createMedicine(request);
            redirectAttributes.addFlashAttribute("success", "Them thuoc thanh cong!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/medicines";
    }

    // GET /admin/medicines/edit/{id}
    @GetMapping("/medicines/edit/{id}")
    public String editMedicinePage(@PathVariable Long id,
                                   HttpSession session,
                                   Model model) {
        User user = getSessionUser(session);
        Medicine medicine = adminService.getAllMedicines().stream()
                .filter(m -> m.getMedicineId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Thuoc khong ton tai"));

        MedicineRequest request = MedicineRequest.builder()
                .name(medicine.getName())
                .description(medicine.getDescription())
                .stockQuantity(medicine.getStockQuantity())
                .unit(medicine.getUnit())
                .price(medicine.getPrice())
                .build();

        model.addAttribute("user", user);
        model.addAttribute("medicineId", id);
        model.addAttribute("medicineRequest", request);
        return "admin/medicine-edit";
    }

    // POST /admin/medicines/edit/{id}
    @PostMapping("/medicines/edit/{id}")
    public String updateMedicine(
            @PathVariable Long id,
            @Valid @ModelAttribute("medicineRequest") MedicineRequest request,
            BindingResult bindingResult,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("user", getSessionUser(session));
            model.addAttribute("medicineId", id);
            return "admin/medicine-edit";
        }

        try {
            adminService.updateMedicine(id, request);
            redirectAttributes.addFlashAttribute("success", "Cap nhat thuoc thanh cong!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/medicines";
    }

    // POST /admin/medicines/delete/{id}
    @PostMapping("/medicines/delete/{id}")
    public String deleteMedicine(@PathVariable Long id,
                                 RedirectAttributes redirectAttributes) {
        try {
            adminService.deleteMedicine(id);
            redirectAttributes.addFlashAttribute("success", "Xoa thuoc thanh cong!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/medicines";
    }

    // ===================== DISPENSE (CORE-08) =====================

    // POST /admin/prescriptions/dispense/{id}
    @PostMapping("/prescriptions/dispense/{id}")
    public String dispensePrescription(@PathVariable Long id,
                                       RedirectAttributes redirectAttributes) {
        try {
            adminService.dispensePrescription(id);
            redirectAttributes.addFlashAttribute("success",
                    "Cap phat thuoc thanh cong!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    // ===================== READ-ONLY CATALOGS =====================

    // GET /admin/specialties - Xem danh mục chuyên khoa
    @GetMapping("/specialties")
    public String specialtiesPage(HttpSession session, Model model) {
        User user = getSessionUser(session);
        List<Specialty> specialties = specialtyRepository.findAll();

        model.addAttribute("user", user);
        model.addAttribute("specialties", specialties);
        return "admin/specialties";
    }

    // GET /admin/test-types - Xem danh mục loại xét nghiệm
    @GetMapping("/test-types")
    public String testTypesPage(HttpSession session, Model model) {
        User user = getSessionUser(session);
        List<TestType> testTypes = testTypeRepository.findAll();

        model.addAttribute("user", user);
        model.addAttribute("testTypes", testTypes);
        return "admin/test-types";
    }
}