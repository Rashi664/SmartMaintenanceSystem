package com.sms.service;

import com.sms.model.Resident;
import com.sms.repository.ResidentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ResidentService {

    @Autowired
    private ResidentRepository residentRepository;

    // ✅ Register new resident
    public Resident registerResident(Resident resident) {
        if (residentRepository.existsByEmail(resident.getEmail())) {
            throw new RuntimeException("Email already registered");
        }
        return residentRepository.save(resident);
    }

    // ✅ Login resident
    public Resident loginResident(String email, String password) {
        Optional<Resident> resident = residentRepository.findByEmail(email);
        if (resident.isPresent() && resident.get().getPassword().equals(password)) {
            return resident.get();
        }
        throw new RuntimeException("Invalid email or password");
    }

    // ✅ Get resident by ID
    public Resident getResidentById(Integer id) {
        return residentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resident not found"));
    }

    // ✅ Get all residents
    public List<Resident> getAllResidents() {
        return residentRepository.findAll();
    }

    // ✅ Get resident by email
    public Optional<Resident> getResidentByEmail(String email) {
        return residentRepository.findByEmail(email);
    }
}