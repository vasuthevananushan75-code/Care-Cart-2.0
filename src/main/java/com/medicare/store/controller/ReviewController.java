package com.medicare.store.controller;

import com.medicare.store.model.Review;
import com.medicare.store.model.User;
import com.medicare.store.model.Medicine;
import com.medicare.store.service.ReviewService;
import com.medicare.store.service.MedicineService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;
    
    @Autowired
    private MedicineService medicineService;

    @GetMapping
    public String listAllReviews(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }
        
        model.addAttribute("reviews", reviewService.getAllReviews());
        return "store/reviews";
    }

    @PostMapping("/add")
    public String addReview(@RequestParam Long medicineId, @RequestParam Integer rating, @RequestParam String comment, 
                            HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }
        
        Medicine medicine = medicineService.getMedicineById(medicineId);
        if (medicine != null) {
            Review review = new Review();
            review.setUser(user);
            review.setMedicine(medicine);
            review.setRating(rating);
            review.setComment(comment);
            reviewService.saveReview(review);
            redirectAttributes.addFlashAttribute("success", "Review added successfully.");
        }
        return "redirect:/medicines";
    }

    @GetMapping("/delete/{id}")
    public String deleteReview(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }
        
        reviewService.deleteReview(id);
        redirectAttributes.addFlashAttribute("success", "Review deleted successfully.");
        return "redirect:/reviews";
    }
}
