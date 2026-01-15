package com.example.crm.service;


import com.example.crm.dto.LeadCreateRequest;
import com.example.crm.entity.Lead;
import com.example.crm.enumClass.CallStatus;
import com.example.crm.enumClass.LeadStage;
import com.example.crm.repository.LeadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

//@Service
//@RequiredArgsConstructor
//public class LeadService {
//
//    private final LeadRepository leadRepository;
//    private final WelcomeEmailService emailService;
//
//    public Lead createLeadFromLogin(LeadCreateRequest request) {
//
//        if (leadRepository.existsByPhone(request.getPhone()) || leadRepository.existsByEmail(request.getEmail())) {
//            return null;
//        }
//
//        Lead lead = new Lead();
//        lead.setName(request.getName());
//        lead.setEmail(request.getEmail());
//        lead.setPhone(request.getPhone());
//
//        lead.setStage(LeadStage.NEW);
//        lead.setLeadGenerated(false);
//        lead.setHotLead(false);
//        lead.setWelcomeMessageSent(false);
//        lead.setCreatedAt(LocalDateTime.now());
//
//        return leadRepository.save(lead);
//    }
//
//
//
//
//    public Lead saveOrUpdateLead(Lead lead) {
//
//        if (Boolean.TRUE.equals(lead.getLeadGenerated())
//                && Boolean.FALSE.equals(lead.getEmailSent())) {
//
//            emailService.sendWelcomeMail(
//                    lead.getEmail(),
//                    lead.getName()
//            );
//
//            lead.setEmailSent(true);
//            lead.setStage(LeadStage.INTERESTED);
//        }
//
//        return leadRepository.save(lead);
//    }
//}
//
//
//
//
//



@Service
@RequiredArgsConstructor
public class LeadService {

    private final LeadRepository leadRepository;
    private final WelcomeEmailService emailService;

    //lead created after login
    public Lead createLeadFromLogin(LeadCreateRequest request) {

        if (leadRepository.existsByPhone(request.getPhone())
                || leadRepository.existsByEmail(request.getEmail())) {
            return null;
        }

        Lead lead = new Lead();
        lead.setName(request.getName());
        lead.setEmail(request.getEmail());
        lead.setPhone(request.getPhone());

        lead.setStage(LeadStage.NEW);
        lead.setCallStatus(CallStatus.NOT_CONNECTED);
        lead.setLeadGenerated(false);
        lead.setHotLead(false);
        lead.setWelcomeMessageSent(false);
        lead.setEmailSent(false);
        lead.setFollowUpDue(false);
        lead.setCreatedAt(LocalDateTime.now());

        return leadRepository.save(lead);
    }


    public Lead saveOrUpdateLead(Lead updatedLead) {

        Lead lead = leadRepository.findById(updatedLead.getId())
                .orElseThrow(() -> new RuntimeException("Lead not found"));

        // Update fields from UI
        lead.setCallStatus(updatedLead.getCallStatus());
        lead.setStage(updatedLead.getStage());
        lead.setLeadGenerated(updatedLead.getLeadGenerated());
        lead.setRemarks(updatedLead.getRemarks());

//auto follow up logic
        if (updatedLead.getCallStatus() == CallStatus.NOT_CONNECTED
                || updatedLead.getCallStatus() == CallStatus.NOT_RESPONDING) {

            lead.setFollowUpDate(LocalDateTime.now().plusDays(1));
            lead.setFollowUpDue(true);
        } else {
            lead.setFollowUpDue(false);
        }

        if (Boolean.TRUE.equals(lead.getLeadGenerated())
                && Boolean.FALSE.equals(lead.getEmailSent())) {

            emailService.sendWelcomeMail(
                    lead.getEmail(),
                    lead.getName()
            );

            lead.setEmailSent(true);
            lead.setStage(LeadStage.INTERESTED);
        }

        return leadRepository.save(lead);
    }
}


//
//@Service
//@RequiredArgsConstructor
//public class LeadService {
//
//    private final LeadRepository leadRepository;
//    private final WelcomeEmailService emailService;
//
//    public Lead createLeadFromLogin(LeadCreateRequest request) {
//        if (leadRepository.existsByPhone(request.getPhone()) && leadRepository.existsByEmail(request.getEmail())) {
//            return null;
//        }
//
//        Lead lead = new Lead();
//        lead.setName(request.getName());
//        lead.setEmail(request.getEmail());
//        lead.setPhone(request.getPhone());
//
//        lead.setStage(LeadStage.NEW);
//        lead.setLeadGenerated(false);
//        lead.setHotLead(false);
//        lead.setWelcomeMessageSent(false);
//        lead.setEmailSent(false);
//        lead.setCreatedAt(LocalDateTime.now());
//
//        return leadRepository.save(lead);
//    }
//
//    public Lead saveOrUpdateLead(Lead lead) {
//        if (Boolean.TRUE.equals(lead.getLeadGenerated()) && Boolean.FALSE.equals(lead.getEmailSent())) {
//            emailService.sendWelcomeMail(lead.getEmail(), lead.getName());
//            lead.setEmailSent(true);
//            lead.setStage(LeadStage.INTERESTED);
//        }
//        return leadRepository.save(lead);
//    }
//}