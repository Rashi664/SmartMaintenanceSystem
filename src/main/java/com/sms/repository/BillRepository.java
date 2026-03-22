package com.sms.repository;

import com.sms.model.Bill;
import com.sms.model.Resident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BillRepository extends JpaRepository<Bill, Integer> {
    List<Bill> findByResident(Resident resident);
    List<Bill> findByStatus(String status);
    List<Bill> findByResidentAndStatus(Resident resident, String status);
}
