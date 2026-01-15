package com.example.crm.controller;

import com.example.crm.dto.LeadCreateRequest;
import com.example.crm.entity.Lead;
import com.example.crm.service.LeadService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

//@RestController
//@RequestMapping("/api/leads")
//@RequiredArgsConstructor
//public class LeadApiController {
//
//    private final LeadService leadService;
//
//    @Value("${crm.api-key}")
//    private String apiKey;
//
//
//    @PostMapping("/from-login")
//    public ResponseEntity<?> createLead(
//            @RequestHeader("X-API-KEY") String requestKey,
//            @RequestBody LeadCreateRequest request) {
//
//        if (!apiKey.equals(requestKey)) {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid API Key");
//        }
//
//        Lead lead = leadService.createLeadFromLogin(request);
//
//        if (lead == null) {
//            return ResponseEntity.ok("Lead already exists");
//        }
//
//        return ResponseEntity.ok(lead);
//    }
//}






@RestController
@RequestMapping("/api/leads")
@RequiredArgsConstructor
public class LeadApiController {

    private final LeadService leadService;

    @Value("${crm.api-key}")
    private String apiKey;

    @PostMapping("/from-login")
    public ResponseEntity<?> createLead(
            @RequestHeader("X-API-KEY") String requestKey,
            @RequestBody LeadCreateRequest request) {

        if (!apiKey.equals(requestKey)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid API Key");
        }

        Lead lead = leadService.createLeadFromLogin(request);

        if (lead == null) {
            return ResponseEntity.ok("Lead already exists");
        }

        leadService.saveOrUpdateLead(lead);

        return ResponseEntity.ok(lead);
    }
}