package com.sms.repository;

import com.sms.model.ComplaintCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ComplaintCategoryRepository extends JpaRepository<ComplaintCategory, Integer> {
    List<ComplaintCategory> findByIsActive(Integer isActive);
}