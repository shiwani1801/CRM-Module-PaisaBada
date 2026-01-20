//package com.example.crm.service;
//
//import com.example.crm.dto.CrmLeadDTO;
//import com.example.crm.entity.Lead;
//import com.example.crm.enumClass.CallStatus;
//import com.example.crm.enumClass.LeadStage;
//import com.example.crm.repository.LeadRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//import org.springframework.web.client.RestTemplate;
//
//import java.time.LocalDateTime;
//import java.util.Arrays;
//import java.util.Collections;
//import java.util.List;
//
//@Service
//@RequiredArgsConstructor
//public class CrmSyncService {
//
////    private final RestTemplate restTemplate;
////    private final LeadRepository leadRepository;
////
////    private final String ADMIN_URL =
////            "http://localhost:8080/api/admin/crm/leads";
////
//////    public void syncLeadsFromAdmin() {
//////
//////        CrmLeadDTO[] leads =
//////                restTemplate.getForObject(ADMIN_URL, CrmLeadDTO[].class);
//////
//////        for (CrmLeadDTO dto : leads) {
//////
//////            if (!leadRepository.existsByPhone(dto.getPhone())) {
//////
//////                Lead lead = new Lead();
//////                lead.setName(dto.getName());
//////                lead.setPhone(dto.getPhone());
//////                lead.setEmail(dto.getEmail());
//////                lead.setStage(LeadStage.NEW);
//////                lead.setCallStatus(CallStatus.NOT_CONNECTED);
//////                lead.setCreatedAt(LocalDateTime.now());
//////
//////                leadRepository.save(lead);
//////            }
//////        }
////
////    public void syncLeadsFromAdmin() {
////
////        CrmLeadDTO[] leads =
////                restTemplate.getForObject(ADMIN_URL, CrmLeadDTO[].class);
////
////        if (leads == null) return;
////
////        for (CrmLeadDTO dto : leads) {
////
////            if (!leadRepository.existsByPhone(dto.getPhone())) {
////
////                Lead lead = new Lead();
////                lead.setName(dto.getName());
////                lead.setPhone(dto.getPhone());
////                lead.setEmail(dto.getEmail());
////
////                // DEFAULT CRM VALUES
////                lead.setStage(LeadStage.NEW);
////                lead.setCallStatus(CallStatus.NOT_CONNECTED);
////                lead.setLeadGenerated(false);
////                lead.setEmailSent(false);
////                lead.setFollowUpDue(false);
////                lead.setCreatedAt(LocalDateTime.now());
////
////                leadRepository.save(lead);
////            }
////        }
////
////}
//
//
//
//
//private final RestTemplate restTemplate;
//    private final LeadRepository leadRepository;
//
//    private final String ADMIN_URL = "http://localhost:8080/api/admin/crm/leads";
//
//    // Fetch leads from Admin API
//    public List<CrmLeadDTO> fetchLeadsFromAdmin() {
//        CrmLeadDTO[] leads = restTemplate.getForObject(ADMIN_URL, CrmLeadDTO[].class);
//        if (leads == null) return Collections.emptyList();
//        return Arrays.asList(leads);
//    }
//
//    // Save lead in DB if not exists
//    public Lead saveLeadFromDTO(CrmLeadDTO dto) {
//        if (!leadRepository.existsByPhone(dto.getPhone())) {
//            Lead lead = new Lead();
//            lead.setName(dto.getName());
//            lead.setPhone(dto.getPhone());
//            lead.setEmail(dto.getEmail());
//            lead.setStage(LeadStage.NEW);
//            lead.setCallStatus(CallStatus.NOT_CONNECTED);
//            lead.setCreatedAt(LocalDateTime.now());
//            return leadRepository.save(lead);
//        }
//        return leadRepository.findByPhone(dto.getPhone()).orElse(null);
//    }
//}
//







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

