package com.sms.service;

import com.sms.model.Complaint;
import com.sms.model.ComplaintCategory;
import com.sms.model.Resident;
import com.sms.repository.ComplaintRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.List;

@Service
public class ComplaintService {

    @Autowired
    private ComplaintRepository complaintRepository;

    // ✅ Calculate priority score and assign priority label
    public void calculatePriority(Complaint complaint) {
        int weight = complaint.getCategory().getWeight();
        int impact = complaint.getImpactLevel();
        int urgency = complaint.getUrgencyLevel();

        int score = (weight * 2) + (impact * 3) + (urgency * 2);
        complaint.setPriorityScore(score);

        if (score >= 8) {
            complaint.setPriority("High");
        } else if (score >= 4) {
            complaint.setPriority("Medium");
        } else {
            complaint.setPriority("Low");
        }
    }

    // ✅ Time-based escalation logic (Java Layer - Option A)
    public void applyEscalation(Complaint complaint) {
        if (complaint.getStatus().equals("Resolved")) {
            return; // No escalation for resolved complaints
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime created = complaint.getCreatedAt();
        long hoursElapsed = Duration.between(created, now).toHours();

        if (hoursElapsed >= 72) {
            complaint.setPriority("High");
            complaint.setEscalationLevel(2);
            if (complaint.getPriorityScore() < 8) {
                complaint.setPriorityScore(8);
            }
        } else if (hoursElapsed >= 48) {
            int newScore = complaint.getPriorityScore() + 2;
            complaint.setPriorityScore(newScore);
            complaint.setEscalationLevel(1);
            if (newScore >= 8) {
                complaint.setPriority("High");
            } else if (newScore >= 4) {
                complaint.setPriority("Medium");
            }
        }
    }

    // ✅ Submit new complaint
    public Complaint submitComplaint(Complaint complaint) {
        calculatePriority(complaint);
        return complaintRepository.save(complaint);
    }

    // ✅ Get all complaints with escalation applied
    public List<Complaint> getAllComplaintsWithEscalation() {
        List<Complaint> complaints = complaintRepository.findAll();
        for (Complaint c : complaints) {
            if (c.getStatus().equals("Pending")) {
                applyEscalation(c);
                complaintRepository.save(c);
            }
        }
        return complaints;
    }

    // ✅ Get complaints by resident
    public List<Complaint> getComplaintsByResident(Resident resident) {
        return complaintRepository.findByResident(resident);
    }

    // ✅ Update complaint status
    public Complaint updateStatus(Integer complaintId, String status) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));
        complaint.setStatus(status);
        return complaintRepository.save(complaint);
    }

    // ✅ Get single complaint
    public Complaint getComplaintById(Integer id) {
        return complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));
    }
}