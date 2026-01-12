package com.example.crm.service;

import com.example.crm.entity.Lead;

import java.util.List;

public interface LeadService {

    Lead createLeadIfNotExists(String name, String phone, String email);

    Lead getLead(Long id);

    List<Lead> getAllLeads();

    Lead updateLead(Lead lead);
}
