package com.example.crm.service;

import com.example.crm.dto.CrmLeadDTO;
import com.example.crm.entity.Lead;
import com.example.crm.enumClass.CallStatus;
import com.example.crm.enumClass.LeadStage;
import com.example.crm.repository.LeadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CrmSyncService {

    private final RestTemplate restTemplate;
    private final LeadRepository leadRepository;

    private static final String ADMIN_URL =
            "http://localhost:8080/api/admin/crm/leads";

    public void syncLeadsFromAdmin() {

        CrmLeadDTO[] adminLeads =
                restTemplate.getForObject(ADMIN_URL, CrmLeadDTO[].class);

        if (adminLeads == null) return;

        for (CrmLeadDTO dto : adminLeads) {

            Lead lead = leadRepository.findByPhone(dto.getPhone())
                    .orElseGet(Lead::new);

            lead.setName(dto.getName());
            lead.setPhone(dto.getPhone());
            lead.setEmail(dto.getEmail());

            if (lead.getId() == null) {
                lead.setStage(LeadStage.NEW);
                lead.setCallStatus(CallStatus.NOT_CONNECTED);
                lead.setCreatedAt(LocalDateTime.now());
            }

            leadRepository.save(lead);
        }
    }
}

