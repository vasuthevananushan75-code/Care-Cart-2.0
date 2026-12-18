package com.medicare.store.controller;

import com.medicare.store.model.Category;
import com.medicare.store.model.User;
import com.medicare.store.service.CategoryService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping
    public String listCategories(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        boolean isAdmin = user != null && "ADMIN".equals(user.getRole());
        
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("isAdmin", isAdmin);
        if (isAdmin) {
            model.addAttribute("newCategory", new Category());
        }
        return "store/categories";
    }

    @PostMapping("/add")
    public String addCategory(@ModelAttribute Category category, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }
        try {
            categoryService.saveCategory(category);
            redirectAttributes.addFlashAttribute("success", "Category added successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error adding category. Name might exist.");
        }
        return "redirect:/categories";
    }

    @GetMapping("/delete/{id}")
    public String deleteCategory(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }
        try {
            categoryService.deleteCategory(id);
            redirectAttributes.addFlashAttribute("success", "Category deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Cannot delete category because it has medicines associated with it.");
        }
        return "redirect:/categories";
    }
}
