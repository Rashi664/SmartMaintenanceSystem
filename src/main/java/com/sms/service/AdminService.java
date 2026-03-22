package com.sms.service;

import com.sms.model.Admin;
import com.sms.model.Bill;
import com.sms.model.Notice;
import com.sms.repository.AdminRepository;
import com.sms.repository.BillRepository;
import com.sms.repository.NoticeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AdminService {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private BillRepository billRepository;

    @Autowired
    private NoticeRepository noticeRepository;

    // ✅ Admin login
    public Admin loginAdmin(String username, String password) {
        Optional<Admin> admin = adminRepository.findByUsername(username);
        if (admin.isPresent() && admin.get().getPassword().equals(password)) {
            return admin.get();
        }
        throw new RuntimeException("Invalid username or password");
    }

    // ✅ Add new notice
    public Notice addNotice(Notice notice) {
        return noticeRepository.save(notice);
    }

    // ✅ Get all notices
    public List<Notice> getAllNotices() {
        return noticeRepository.findAllByOrderByCreatedAtDesc();
    }

    // ✅ Delete notice
    public void deleteNotice(Integer noticeId) {
        noticeRepository.deleteById(noticeId);
    }

    // ✅ Add new bill
    public Bill addBill(Bill bill) {
        return billRepository.save(bill);
    }

    // ✅ Get all bills
    public List<Bill> getAllBills() {
        return billRepository.findAll();
    }

    // ✅ Update bill status
    public Bill updateBillStatus(Integer billId, String status) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new RuntimeException("Bill not found"));
        bill.setStatus(status);
        return billRepository.save(bill);
    }

    // ✅ Delete bill
    public void deleteBill(Integer billId) {
        billRepository.deleteById(billId);
    }
}
