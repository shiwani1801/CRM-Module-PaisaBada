package com.example.crm.controller;

import com.example.crm.dto.CrmLeadRequest;
import com.example.crm.entity.Lead;
import com.example.crm.repository.LeadRepository;
import com.example.crm.service.LeadService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/crm")
public class CrmLeadController {

    private final LeadService leadService;

    @PostMapping("/lead")
    public String saveLeadFromPaisabada(@RequestBody CrmLeadRequest request) {

        leadService.createLeadIfNotExists(
                request.getName(),
                request.getPhone(),
                request.getEmail()
        );

        return "Lead processed successfully";
    }
}