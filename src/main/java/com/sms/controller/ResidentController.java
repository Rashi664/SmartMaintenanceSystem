package com.sms.controller;

import com.sms.model.Complaint;
import com.sms.model.ComplaintCategory;
import com.sms.model.Resident;
import com.sms.repository.ComplaintCategoryRepository;
import com.sms.service.AdminService;
import com.sms.service.ComplaintService;
import com.sms.service.ResidentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/resident")
public class ResidentController {

    @Autowired
    private ComplaintService complaintService;

    @Autowired
    private ResidentService residentService;

    @Autowired
    private AdminService adminService;

    @Autowired
    private ComplaintCategoryRepository categoryRepository;

    // ✅ Resident dashboard
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Resident resident = (Resident) session.getAttribute("resident");
        if (resident == null) return "redirect:/login";

        List<Complaint> complaints = complaintService.getComplaintsByResident(resident);
        model.addAttribute("resident", resident);
        model.addAttribute("complaints", complaints);
        model.addAttribute("notices", adminService.getAllNotices());
        return "resident/dashboard";
    }

    // ✅ Show complaint form
    @GetMapping("/complaint/new")
    public String newComplaintForm(HttpSession session, Model model) {
        if (session.getAttribute("resident") == null) return "redirect:/login";

        List<ComplaintCategory> categories = categoryRepository.findByIsActive(1);
        model.addAttribute("categories", categories);
        model.addAttribute("complaint", new Complaint());
        return "resident/complaint-form";
    }

    // ✅ Submit complaint
    @PostMapping("/complaint/submit")
    public String submitComplaint(@RequestParam String title,
                                  @RequestParam String description,
                                  @RequestParam Integer categoryId,
                                  @RequestParam Integer impactLevel,
                                  @RequestParam Integer urgencyLevel,
                                  HttpSession session,
                                  Model model) {
        Resident resident = (Resident) session.getAttribute("resident");
        if (resident == null) return "redirect:/login";

        try {
            ComplaintCategory category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new RuntimeException("Category not found"));

            Complaint complaint = new Complaint();
            complaint.setResident(resident);
            complaint.setCategory(category);
            complaint.setTitle(title);
            complaint.setDescription(description);
            complaint.setImpactLevel(impactLevel);
            complaint.setUrgencyLevel(urgencyLevel);

            complaintService.submitComplaint(complaint);
            return "redirect:/resident/dashboard";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "redirect:/resident/complaint/new";
        }
    }

    // ✅ View my complaints
    @GetMapping("/complaints")
    public String myComplaints(HttpSession session, Model model) {
        Resident resident = (Resident) session.getAttribute("resident");
        if (resident == null) return "redirect:/login";

        model.addAttribute("complaints", complaintService.getComplaintsByResident(resident));
        model.addAttribute("resident", resident);
        return "resident/complaints";
    }

    // ✅ View bills
    @GetMapping("/bills")
    public String myBills(HttpSession session, Model model) {
        Resident resident = (Resident) session.getAttribute("resident");
        if (resident == null) return "redirect:/login";

        model.addAttribute("bills", adminService.getAllBills());
        model.addAttribute("resident", resident);
        return "resident/bills";
    }

    // ✅ View notices
    @GetMapping("/notices")
    public String notices(HttpSession session, Model model) {
        if (session.getAttribute("resident") == null) return "redirect:/login";
        model.addAttribute("notices", adminService.getAllNotices());
        return "resident/notices";
    }
}
