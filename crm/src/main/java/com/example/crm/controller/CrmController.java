package com.example.crm.controller;

import com.example.crm.entity.Lead;
import com.example.crm.service.LeadService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/crm")
public class CrmController {

    private final LeadService leadService;

    @GetMapping
    public String crmPage(Model model) {
        List<Lead> leads = leadService.getAllLeads();
        model.addAttribute("leads", leads);

        Lead selectedLead;
        if (!leads.isEmpty()) {
            selectedLead = leads.get(0);
        } else {
            selectedLead = new Lead();
        }

        model.addAttribute("selectedLead", selectedLead);
        return "crm";
    }

    @GetMapping("/{id}")
    public String selectLead(@PathVariable Long id, Model model) {
        List<Lead> leads = leadService.getAllLeads();
        model.addAttribute("leads", leads);

        Lead selectedLead = leadService.getLead(id);
        if (selectedLead == null) {
            selectedLead = new Lead();
        }

        model.addAttribute("selectedLead", selectedLead);
        return "crm";
    }

    @PostMapping("/save")
    public String saveLead(@ModelAttribute Lead lead) {
        Lead updatedLead = leadService.updateLead(lead);
        return "redirect:/crm/" + updatedLead.getId();
    }
}
