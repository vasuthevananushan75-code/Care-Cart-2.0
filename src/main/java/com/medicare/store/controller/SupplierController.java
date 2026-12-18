package com.medicare.store.controller;

import com.medicare.store.model.Supplier;
import com.medicare.store.model.User;
import com.medicare.store.service.SupplierService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/suppliers")
public class SupplierController {

    @Autowired
    private SupplierService supplierService;

    @GetMapping
    public String listSuppliers(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || (!"ADMIN".equals(user.getRole()) && !"PHARMACIST".equals(user.getRole()))) {
            return "redirect:/login";
        }
        
        model.addAttribute("suppliers", supplierService.getAllSuppliers());
        model.addAttribute("newSupplier", new Supplier());
        return "store/suppliers";
    }

    @PostMapping("/add")
    public String addSupplier(@ModelAttribute Supplier supplier, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }
        
        try {
            supplierService.saveSupplier(supplier);
            redirectAttributes.addFlashAttribute("success", "Supplier added successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error adding supplier.");
        }
        return "redirect:/suppliers";
    }

    @GetMapping("/delete/{id}")
    public String deleteSupplier(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }
        
        try {
            supplierService.deleteSupplier(id);
            redirectAttributes.addFlashAttribute("success", "Supplier deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Cannot delete supplier. They may be linked to medicines.");
        }
        return "redirect:/suppliers";
    }
}
