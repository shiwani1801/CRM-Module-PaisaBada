package com.example.crm.repository;

import com.example.crm.entity.Lead;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LeadRepository extends JpaRepository<Lead, Long> {

    // Get all hot leads
    List<Lead> findByHotLeadTrue();

    // Get leads by stage (NEW, CONTACTED, etc.)
    List<Lead> findByStage(String stage);

    // Search by phone
    Lead findByPhone(String phone);
}
