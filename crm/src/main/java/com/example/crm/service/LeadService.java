package com.example.crm.service;

import com.example.crm.dto.LeadCreateRequest;
import com.example.crm.entity.Lead;
import com.example.crm.enumClass.CallStatus;
import com.example.crm.enumClass.LeadStage;
import com.example.crm.repository.LeadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class LeadService {

    private final LeadRepository leadRepository;
    private final WelcomeEmailService emailService;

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


//    public Lead saveOrUpdateLead(Lead updatedLead) {
//
//        Lead lead = leadRepository.findById(updatedLead.getId())
//                .orElseThrow(() -> new RuntimeException("Lead not found"));
//
//        // -------------------------
//        // BASIC FIELD UPDATES
//        // -------------------------
//        lead.setCallStatus(updatedLead.getCallStatus());
//        lead.setRemarks(updatedLead.getRemarks());
//        lead.setLeadGenerated(updatedLead.getLeadGenerated());
//
//        // -------------------------
//        // FOLLOW-UP LOGIC
//        // -------------------------
//        if (updatedLead.getCallStatus() == CallStatus.NOT_CONNECTED
//                || updatedLead.getCallStatus() == CallStatus.NOT_RESPONDING) {
//
//            lead.setFollowUpDate(LocalDateTime.now().plusDays(1));
//            lead.setFollowUpDue(true);
//
//            // Auto stage update
//            if (lead.getStage() == LeadStage.NEW) {
//                lead.setStage(LeadStage.CONTACTED);
//            }
//
//        } else {
//            lead.setFollowUpDue(false);
//            lead.setFollowUpDate(null);
//        }
//
//        // -------------------------
//        // LEAD GENERATED → EMAIL LOGIC
//        // -------------------------
//        if (Boolean.TRUE.equals(updatedLead.getLeadGenerated())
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
//        // -------------------------
//        // FINAL SAVE
//        // -------------------------
//        return leadRepository.save(lead);
//    }




    public Lead saveOrUpdateLead(Lead updatedLead) {

        if (updatedLead == null || updatedLead.getId() == null) {
            throw new IllegalArgumentException("Invalid lead data");
        }

        Lead lead = leadRepository.findById(updatedLead.getId())
                .orElseThrow(() -> new RuntimeException("Lead not found"));

        // ------------------------------------
        // BASIC FIELD UPDATES (FROM UI)
        // ------------------------------------
        if (updatedLead.getCallStatus() != null) {
            lead.setCallStatus(updatedLead.getCallStatus());
        }

        lead.setRemarks(updatedLead.getRemarks());

        lead.setLeadGenerated(
                updatedLead.getLeadGenerated() != null && updatedLead.getLeadGenerated()
        );

        // ------------------------------------
        // FOLLOW-UP LOGIC
        // ------------------------------------
        if (lead.getCallStatus() == CallStatus.NOT_CONNECTED
                || lead.getCallStatus() == CallStatus.NOT_RESPONDING) {

            lead.setFollowUpDate(LocalDateTime.now().plusDays(1));
            lead.setFollowUpDue(true);

            // Auto move stage → CONTACTED
            if (lead.getStage() == null || lead.getStage() == LeadStage.NEW) {
                lead.setStage(LeadStage.CONTACTED);
            }

        } else {
            lead.setFollowUpDue(false);
            lead.setFollowUpDate(null);
        }

        // ------------------------------------
        // LEAD GENERATED → SEND EMAIL
        // ------------------------------------
        if (Boolean.TRUE.equals(lead.getLeadGenerated())
                && Boolean.FALSE.equals(lead.getEmailSent())) {

            emailService.sendWelcomeMail(
                    lead.getEmail(),
                    lead.getName()
            );

            lead.setEmailSent(true);
            lead.setWelcomeMessageSent(true);
            lead.setHotLead(true);

            // Move stage → INTERESTED
            lead.setStage(LeadStage.INTERESTED);
        }

        // ------------------------------------
        // FINAL SAFETY DEFAULTS
        // ------------------------------------
        if (lead.getStage() == null) {
            lead.setStage(LeadStage.NEW);
        }

        if (lead.getCallStatus() == null) {
            lead.setCallStatus(CallStatus.NOT_CONNECTED);
        }

        // ------------------------------------
        // SAVE & RETURN
        // ------------------------------------
        return leadRepository.save(lead);
    }


}
