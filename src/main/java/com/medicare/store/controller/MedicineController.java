package com.medicare.store.controller;

import com.medicare.store.model.Medicine;
import com.medicare.store.model.User;
import com.medicare.store.service.CategoryService;
import com.medicare.store.service.MedicineService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/medicines")
public class MedicineController {

    @Autowired
    private MedicineService medicineService;
    
    @Autowired
    private CategoryService categoryService;

    @GetMapping
    public String listMedicines(@RequestParam(required = false) Long category,
                                @RequestParam(required = false) String search,
                                Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        boolean isAdmin = user != null && "ADMIN".equals(user.getRole());
        
        List<Medicine> medicines;
        if (category != null) {
            medicines = medicineService.getMedicinesByCategory(category);
        } else if (search != null) {
            medicines = medicineService.searchMedicines(search);
        } else {
            medicines = medicineService.getAllMedicines();
        }
        
        model.addAttribute("medicines", medicines);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("isAdmin", isAdmin);
        
        if (isAdmin) {
            model.addAttribute("newMedicine", new Medicine());
        }
        return "store/medicines";
    }

    @PostMapping("/add")
    public String addMedicine(@ModelAttribute Medicine medicine, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }
        try {
            medicineService.saveMedicine(medicine);
            redirectAttributes.addFlashAttribute("success", "Medicine added successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error adding medicine.");
        }
        return "redirect:/medicines";
    }

    @GetMapping("/delete/{id}")
    public String deleteMedicine(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }
        try {
            medicineService.deleteMedicine(id);
            redirectAttributes.addFlashAttribute("success", "Medicine deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Cannot delete medicine.");
        }
        return "redirect:/medicines";
    }
}
