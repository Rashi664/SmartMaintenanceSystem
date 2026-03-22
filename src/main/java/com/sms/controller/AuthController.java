package com.sms.controller;

import com.sms.model.Admin;
import com.sms.model.Resident;
import com.sms.service.AdminService;
import com.sms.service.ResidentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    @Autowired
    private ResidentService residentService;

    @Autowired
    private AdminService adminService;

    // ✅ Home page
    @GetMapping("/")
    public String home() {
        return "index";
    }

    // ✅ Show login page
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // ✅ Resident login
    @PostMapping("/login/resident")
    public String residentLogin(@RequestParam String email,
                                @RequestParam String password,
                                HttpSession session,
                                Model model) {
        try {
            Resident resident = residentService.loginResident(email, password);
            session.setAttribute("resident", resident);
            session.setAttribute("residentId", resident.getResidentId());
            return "redirect:/resident/dashboard";
        } catch (Exception e) {
            model.addAttribute("error", "Invalid email or password");
            return "login";
        }
    }

    // ✅ Admin login
    @PostMapping("/login/admin")
    public String adminLogin(@RequestParam String username,
                             @RequestParam String password,
                             HttpSession session,
                             Model model) {
        try {
            Admin admin = adminService.loginAdmin(username, password);
            session.setAttribute("admin", admin);
            return "redirect:/admin/dashboard";
        } catch (Exception e) {
            model.addAttribute("error", "Invalid username or password");
            return "login";
        }
    }

    // ✅ Show register page
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    // ✅ Register resident
    @PostMapping("/register")
    public String registerResident(@ModelAttribute Resident resident,
                                   Model model) {
        try {
            residentService.registerResident(resident);
            return "redirect:/login";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }

    // ✅ Logout
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
