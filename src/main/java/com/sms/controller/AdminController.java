package com.sms.controller;

import com.sms.model.Bill;
import com.sms.model.Notice;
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

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private ComplaintService complaintService;

    @Autowired
    private AdminService adminService;

    @Autowired
    private ResidentService residentService;

    @Autowired
    private ComplaintCategoryRepository categoryRepository;

    // ✅ Admin dashboard
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (session.getAttribute("admin") == null) return "redirect:/login";

        model.addAttribute("complaints", complaintService.getAllComplaintsWithEscalation());
        model.addAttribute("notices", adminService.getAllNotices());
        model.addAttribute("bills", adminService.getAllBills());
        model.addAttribute("residents", residentService.getAllResidents());
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/dashboard";
    }

    // ✅ View all complaints
    @GetMapping("/complaints")
    public String allComplaints(HttpSession session, Model model) {
        if (session.getAttribute("admin") == null) return "redirect:/login";

        model.addAttribute("complaints", complaintService.getAllComplaintsWithEscalation());
        return "admin/complaints";
    }

    // ✅ Update complaint status
    @PostMapping("/complaint/update-status")
    public String updateStatus(@RequestParam Integer complaintId,
                               @RequestParam String status,
                               HttpSession session) {
        if (session.getAttribute("admin") == null) return "redirect:/login";
        complaintService.updateStatus(complaintId, status);
        return "redirect:/admin/complaints";
    }

    // ✅ Add notice
    @PostMapping("/notice/add")
    public String addNotice(@RequestParam String title,
                            @RequestParam String message,
                            HttpSession session) {
        if (session.getAttribute("admin") == null) return "redirect:/login";

        Notice notice = new Notice();
        notice.setTitle(title);
        notice.setMessage(message);
        adminService.addNotice(notice);
        return "redirect:/admin/dashboard";
    }

    // ✅ Delete notice
    @GetMapping("/notice/delete/{id}")
    public String deleteNotice(@PathVariable Integer id, HttpSession session) {
        if (session.getAttribute("admin") == null) return "redirect:/login";
        adminService.deleteNotice(id);
        return "redirect:/admin/dashboard";
    }

    // ✅ Add bill
    @PostMapping("/bill/add")
    public String addBill(@RequestParam Integer residentId,
                          @RequestParam Double amount,
                          @RequestParam String billMonth,
                          @RequestParam String dueDate,
                          HttpSession session) {
        if (session.getAttribute("admin") == null) return "redirect:/login";

        Resident resident = residentService.getResidentById(residentId);
        Bill bill = new Bill();
        bill.setResident(resident);
        bill.setAmount(amount);
        bill.setBillMonth(billMonth);
        bill.setDueDate(LocalDate.parse(dueDate));
        adminService.addBill(bill);
        return "redirect:/admin/dashboard";
    }

    // ✅ Update bill status
    @PostMapping("/bill/update-status")
    public String updateBillStatus(@RequestParam Integer billId,
                                   @RequestParam String status,
                                   HttpSession session) {
        if (session.getAttribute("admin") == null) return "redirect:/login";
        adminService.updateBillStatus(billId, status);
        return "redirect:/admin/dashboard";
    }

    // ✅ Delete bill
    @GetMapping("/bill/delete/{id}")
    public String deleteBill(@PathVariable Integer id, HttpSession session) {
        if (session.getAttribute("admin") == null) return "redirect:/login";
        adminService.deleteBill(id);
        return "redirect:/admin/dashboard";
    }

    // ✅ View all residents
    @GetMapping("/residents")
    public String allResidents(HttpSession session, Model model) {
        if (session.getAttribute("admin") == null) return "redirect:/login";
        model.addAttribute("residents", residentService.getAllResidents());
        return "admin/residents";
    }
}