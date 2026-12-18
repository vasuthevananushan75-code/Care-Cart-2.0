package com.medicare.store.controller;

import com.medicare.store.model.Prescription;
import com.medicare.store.model.User;
import com.medicare.store.service.PrescriptionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/prescriptions")
public class PrescriptionController {

    @Autowired
    private PrescriptionService prescriptionService;

    @GetMapping
    public String viewPrescriptions(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }
        
        boolean isAdmin = "ADMIN".equals(user.getRole()) || "PHARMACIST".equals(user.getRole());
        model.addAttribute("isAdmin", isAdmin);
        
        if (isAdmin) {
            model.addAttribute("prescriptions", prescriptionService.getAllPrescriptions());
        } else {
            model.addAttribute("prescriptions", prescriptionService.getUserPrescriptions(user.getId()));
        }
        
        return "store/prescriptions";
    }

    @PostMapping("/upload")
    public String uploadPrescription(@RequestParam String filePath, @RequestParam String patientNotes, 
                                     HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }
        
        Prescription prescription = new Prescription();
        prescription.setUser(user);
        prescription.setFilePath(filePath);
        prescription.setPatientNotes(patientNotes);
        
        prescriptionService.savePrescription(prescription);
        redirectAttributes.addFlashAttribute("success", "Prescription uploaded successfully.");
        return "redirect:/prescriptions";
    }

    @PostMapping("/update-status")
    public String updateStatus(@RequestParam Long id, @RequestParam String status, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || (!"ADMIN".equals(user.getRole()) && !"PHARMACIST".equals(user.getRole()))) {
            return "redirect:/login";
        }
        
        Prescription prescription = prescriptionService.getPrescriptionById(id);
        if (prescription != null) {
            prescription.setStatus(status);
            prescription.setReviewedBy(user);
            prescriptionService.savePrescription(prescription);
            redirectAttributes.addFlashAttribute("success", "Prescription status updated.");
        }
        return "redirect:/prescriptions";
    }
}
