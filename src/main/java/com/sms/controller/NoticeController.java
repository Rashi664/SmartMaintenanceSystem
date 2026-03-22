package com.sms.controller;

import com.sms.service.AdminService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/notices")
public class NoticeController {

    @Autowired
    private AdminService adminService;

    // ✅ Public notices page (visible to all logged in users)
    @GetMapping
    public String allNotices(HttpSession session, Model model) {
        if (session.getAttribute("resident") == null &&
                session.getAttribute("admin") == null) {
            return "redirect:/login";
        }
        model.addAttribute("notices", adminService.getAllNotices());
        return "notices";
    }
}
