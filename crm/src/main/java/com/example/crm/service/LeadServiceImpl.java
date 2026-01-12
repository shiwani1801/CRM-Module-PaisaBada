package com.example.crm.service;


import com.example.crm.entity.Lead;
import com.example.crm.repository.LeadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LeadServiceImpl implements LeadService {

    private final LeadRepository leadRepository;

    @Override
    public Lead createLeadIfNotExists(String name, String phone, String email) {

        Lead existingLead = leadRepository.findByPhone(phone);
        if (existingLead != null) {
            return existingLead;
        }

        Lead lead = Lead.builder()
                .name(name)
                .phone(phone)
                .email(email)
                .build();

        return leadRepository.save(lead);
    }

    @Override
    public Lead getLead(Long id) {
        return leadRepository.findById(id).orElse(null);
    }

    @Override
    public List<Lead> getAllLeads() {
        return leadRepository.findAll();
    }

    @Override
    public Lead updateLead(Lead lead) {

        // 1️⃣ Call Status logic
        if ("CONNECTED".equals(lead.getCallStatus())) {
            lead.setStage("CONTACTED");
        }

        // 2️⃣ Hot Lead logic
        if ("CONNECTED".equals(lead.getCallStatus())
                && Boolean.TRUE.equals(lead.getLeadGenerated())) {

            lead.setHotLead(true);
            lead.setStage("INTERESTED");
        }

        // 3️⃣ Follow-up default (24 hrs)
        if (!"CONNECTED".equals(lead.getCallStatus())
                && lead.getFollowUpTime() == null) {

            lead.setFollowUpTime(LocalDateTime.now().plusHours(24));
        }

        return leadRepository.save(lead);
    }
}
