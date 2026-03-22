package com.sms.controller;

import com.sms.model.ComplaintCategory;
import com.sms.repository.ComplaintCategoryRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/categories")
public class ComplaintCategoryController {

    @Autowired
    private ComplaintCategoryRepository categoryRepository;

    // ✅ View all categories
    @GetMapping
    public String allCategories(HttpSession session, Model model) {
        if (session.getAttribute("admin") == null) return "redirect:/login";
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/categories";
    }

    // ✅ Add new category
    @PostMapping("/add")
    public String addCategory(@RequestParam String categoryName,
                              @RequestParam Integer weight,
                              @RequestParam(required = false) String description,
                              HttpSession session) {
        if (session.getAttribute("admin") == null) return "redirect:/login";

        ComplaintCategory category = new ComplaintCategory();
        category.setCategoryName(categoryName);
        category.setWeight(weight);
        category.setDescription(description);
        category.setIsActive(1);
        categoryRepository.save(category);
        return "redirect:/admin/categories";
    }

    // ✅ Toggle category active/inactive
    @GetMapping("/toggle/{id}")
    public String toggleCategory(@PathVariable Integer id, HttpSession session) {
        if (session.getAttribute("admin") == null) return "redirect:/login";

        ComplaintCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        category.setIsActive(category.getIsActive() == 1 ? 0 : 1);
        categoryRepository.save(category);
        return "redirect:/admin/categories";
    }

    // ✅ Delete category
    @GetMapping("/delete/{id}")
    public String deleteCategory(@PathVariable Integer id, HttpSession session) {
        if (session.getAttribute("admin") == null) return "redirect:/login";
        categoryRepository.deleteById(id);
        return "redirect:/admin/categories";
    }
}
