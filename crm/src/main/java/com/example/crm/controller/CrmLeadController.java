//package com.example.crm.controller;
//
//import com.example.crm.dto.CrmLeadDTO;
//import com.example.crm.entity.Lead;
//import com.example.crm.enumClass.CallStatus;
//import com.example.crm.enumClass.LeadStage;
//import com.example.crm.repository.LeadRepository;
//import com.example.crm.service.CrmSyncService;
//import com.example.crm.service.LeadService;
//import jakarta.servlet.http.HttpServletResponse;
//import lombok.RequiredArgsConstructor;
//import org.apache.poi.ss.usermodel.*;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.client.RestTemplate;
//
//import java.io.IOException;
//import java.time.LocalDateTime;
//import java.util.Arrays;
//import java.util.List;
//
//@Controller
//@RequestMapping("/crm")
//@RequiredArgsConstructor
//public class CrmLeadController {
//    private final RestTemplate restTemplate;
//
//    private final LeadService leadService;
//    private final LeadRepository leadRepository;
//    private  final CrmSyncService crmSyncService;
////
////    @GetMapping("/leads")
////    public String viewLeads(Model model) {
////        model.addAttribute("leads", leadRepository.findAll());
////        return "crm";
////    }
////
////    @GetMapping("/leads")
////    public String viewLeads(Model model) {
////        List<Lead> leads = leadRepository.findAll();
////        model.addAttribute("leads", leads);
////        return "crm"; // Thymeleaf template: crm.html
////    }
//
//
////    @GetMapping("/leads")
////    public String viewLeads(Model model) {
////
////        CrmLeadDTO[] leads =
////                restTemplate.getForObject(
////                        "http://localhost:8080/api/admin/crm/leads",
////                        CrmLeadDTO[].class
////                );
////
////        model.addAttribute("leads", Arrays.asList(leads));
////        return "crm";
////    }
//
//
//
////    @PostMapping("/lead/update")
////    public String updateLead(
////            @RequestParam("id") Long id,
////
////            @RequestParam CallStatus callStatus,
////            @RequestParam Boolean leadGenerated,
////            @RequestParam LeadStage stage
////    ) {
////        Lead lead = leadRepository.findById(id).orElseThrow();
////
////        lead.setCallStatus(callStatus);
////        lead.setLeadGenerated(leadGenerated);
////        lead.setStage(stage);
////
////        if (callStatus == CallStatus.CONNECTED && leadGenerated) {
////            lead.setHotLead(true);
////            lead.setWelcomeMessageSent(true);
////            lead.setFollowUpDate(LocalDateTime.now().plusHours(24));
////        }
////
////        leadService.saveOrUpdateLead(lead);
////
////        return "redirect:/crm/leads";
////    }
////
//
//
//
//
////    @PostMapping("/lead/update")
////    public String updateLead(
////            @RequestParam(value = "id", required = false) Long id,
////            @RequestParam("callStatus") CallStatus callStatus,
////            @RequestParam("leadGenerated") Boolean leadGenerated,
////            @RequestParam("stage") LeadStage stage
////    ) {
////        Lead lead = leadRepository.findById(id)
////                .orElseThrow(() -> new RuntimeException("Lead not found"));
////
////        lead.setCallStatus(callStatus);
////        lead.setLeadGenerated(leadGenerated);
////        lead.setStage(stage);
////
////        // Hot lead logic
////        if (callStatus == CallStatus.CONNECTED && Boolean.TRUE.equals(leadGenerated)) {
////            lead.setHotLead(true);
////            lead.setWelcomeMessageSent(true);
////            lead.setFollowUpDate(LocalDateTime.now().plusHours(24));
////        }
////
////        leadService.saveOrUpdateLead(lead);
////
////        return "redirect:/crm/leads";
////    }
//
//
//    @GetMapping("/leads/export")
//    public void exportLeadsToExcel(HttpServletResponse response) throws IOException {
//
//        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
//        response.setHeader("Content-Disposition", "attachment; filename=Paisabada_CRM_Leads.xlsx");
//
//        List<Lead> leads = leadRepository.findAllByOrderByFollowUpDateAsc();
//
//        Workbook workbook = new XSSFWorkbook();
//        Sheet sheet = workbook.createSheet("CRM Leads");
//
//        CellStyle headerStyle = workbook.createCellStyle();
//        Font headerFont = workbook.createFont();
//        headerFont.setBold(true);
//        headerFont.setColor(IndexedColors.WHITE.getIndex());
//        headerStyle.setFont(headerFont);
//        headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
//        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
//        headerStyle.setAlignment(HorizontalAlignment.CENTER);
//        headerStyle.setBorderBottom(BorderStyle.THIN);
//
//        CellStyle normalStyle = workbook.createCellStyle();
//        normalStyle.setBorderBottom(BorderStyle.THIN);
//
//        CellStyle dateStyle = workbook.createCellStyle();
//        CreationHelper helper = workbook.getCreationHelper();
//        dateStyle.setDataFormat(helper.createDataFormat().getFormat("dd-MM-yyyy HH:mm"));
//
//        CellStyle greenStyle = workbook.createCellStyle();
//        greenStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
//        greenStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
//
//        CellStyle redStyle = workbook.createCellStyle();
//        redStyle.setFillForegroundColor(IndexedColors.ROSE.getIndex());
//        redStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
//
//        String[] headers = {
//                "Name", "Phone", "Email", "Call Status",
//                "Lead Generated", "Stage", "Follow-up Date","Remark","Email Status"
//        };
//
//        Row headerRow = sheet.createRow(0);
//        for (int i = 0; i < headers.length; i++) {
//            Cell cell = headerRow.createCell(i);
//            cell.setCellValue(headers[i]);
//            cell.setCellStyle(headerStyle);
//        }
//
//        int rowNum = 1;
//        for (Lead lead : leads) {
//            Row row = sheet.createRow(rowNum++);
//
//            row.createCell(0).setCellValue(lead.getName());
//            row.createCell(1).setCellValue(lead.getPhone());
//            row.createCell(2).setCellValue(lead.getEmail());
//            row.createCell(3).setCellValue(
//                    lead.getCallStatus() != null ? lead.getCallStatus().name() : "NOT_SET"
//            );
//            row.createCell(4).setCellValue(lead.getLeadGenerated() ? "YES" : "NO");
//            row.createCell(5).setCellValue(lead.getStage().name());
//
//            Cell followUpCell = row.createCell(6);
//            if (lead.getFollowUpDate() != null) {
//                followUpCell.setCellValue(
//                        java.sql.Timestamp.valueOf(lead.getFollowUpDate())
//                );
//                followUpCell.setCellStyle(dateStyle);
//            } else {
//                followUpCell.setCellValue("-");
//            }
//
//            row.createCell(7).setCellValue(lead.getRemarks());
//            Cell emailCell = row.createCell(8);
//            if (lead.getEmailSent()) {
//                emailCell.setCellValue("SENT");
//                emailCell.setCellStyle(greenStyle);
//            } else {
//                emailCell.setCellValue("PENDING");
//                emailCell.setCellStyle(redStyle);
//            }
//        }
//
//        for (int i = 0; i < headers.length; i++) {
//            sheet.autoSizeColumn(i);
//        }
//
//        sheet.createFreezePane(0, 1);
//
//        workbook.write(response.getOutputStream());
//        workbook.close();
//    }
//
//
//
//
//
//    // Show leads fetched from admin API
//    @GetMapping("/leads")
//    public String viewLeads(Model model) {
//        List<CrmLeadDTO> leads = crmSyncService.fetchLeadsFromAdmin();
//        model.addAttribute("leads", leads);
//        return "crm";
//    }
//
//    // Sync leads to DB
//    @GetMapping("/sync")
//    public String syncLeads() {
//        List<CrmLeadDTO> leads = crmSyncService.fetchLeadsFromAdmin();
//        for (CrmLeadDTO dto : leads) {
//            crmSyncService.saveLeadFromDTO(dto);
//        }
//        return "redirect:/crm/leads";
//    }
//
//    // Update lead in DB from form
////    @PostMapping("/lead/update")
////    public String updateLead(
////            @RequestParam(value = "id", required = false) Long id,
////            @RequestParam("phone") String phone,
////            @RequestParam CallStatus callStatus,
////            @RequestParam Boolean leadGenerated,
////            @RequestParam LeadStage stage,
////            @RequestParam(required = false) String remarks
////    ) {
////        Lead lead = null;
////
////        if (id != null) {
////            lead = leadRepository.findById(id)
////                    .orElseThrow(() -> new RuntimeException("Lead not found with ID: " + id));
////        } else {
////            lead = leadRepository.findByPhone(phone)
////                    .orElseThrow(() -> new RuntimeException("Lead not found with phone: " + phone));
////        }
////
////        lead.setCallStatus(callStatus);
////        lead.setLeadGenerated(leadGenerated);
////        lead.setStage(stage);
////        lead.setRemarks(remarks);
////
////        // Follow-up logic
////        if (callStatus == CallStatus.NOT_CONNECTED || callStatus == CallStatus.NOT_RESPONDING) {
////            lead.setFollowUpDate(LocalDateTime.now().plusDays(1));
////            lead.setFollowUpDue(true);
////        } else {
////            lead.setFollowUpDue(false);
////            lead.setFollowUpDate(null);
////        }
////
////        leadRepository.save(lead);
////
////        return "redirect:/crm/leads";
////    }
//
//
//
//    @PostMapping("/lead/update")
//    public String updateLead(
//            @RequestParam(value = "id", required = false) Long id,
//            @RequestParam("phone") String phone,
//            @RequestParam CallStatus callStatus,
//            @RequestParam Boolean leadGenerated,
//            @RequestParam LeadStage stage,
//            @RequestParam(required = false) String remarks
//    ) {
//
//        Lead lead;
//
//        // =========================
//        // CASE 1: Update by ID
//        // =========================
//        if (id != null) {
//            lead = leadRepository.findById(id)
//                    .orElseThrow(() ->
//                            new RuntimeException("Lead not found with ID: " + id));
//        }
//        // =========================
//        // CASE 2: Update / Create by Phone
//        // =========================
//        else {
//            lead = leadRepository.findByPhone(phone)
//                    .orElseGet(() -> {
//                        Lead newLead = new Lead();
//                        newLead.setPhone(phone);
//                        newLead.setStage(LeadStage.NEW);
//                        newLead.setCreatedAt(LocalDateTime.now());
//                        return newLead;
//                    });
//        }
//
//        // =========================
//        // COMMON FIELD UPDATES
//        // =========================
//        lead.setCallStatus(callStatus);
//        lead.setLeadGenerated(leadGenerated);
//        lead.setStage(stage);
//        lead.setRemarks(remarks);
//
//        // =========================
//        // FOLLOW-UP LOGIC
//        // =========================
//        if (callStatus == CallStatus.NOT_CONNECTED
//                || callStatus == CallStatus.NOT_RESPONDING) {
//
//            lead.setFollowUpDate(LocalDateTime.now().plusDays(1));
//            lead.setFollowUpDue(true);
//        } else {
//            lead.setFollowUpDue(false);
//            lead.setFollowUpDate(null);
//        }
//
//        leadRepository.save(lead);
//
//        return "redirect:/crm/leads";
//    }
//
//
////
////    @GetMapping("/sync")
////    public String syncFromAdmin() {
////        crmSyncService.syncLeadsFromAdmin();
////        return "redirect:/crm/leads";
////    }
//
//}












package com.example.crm.controller;

import com.example.crm.entity.Lead;
import com.example.crm.enumClass.CallStatus;
import com.example.crm.enumClass.LeadStage;
import com.example.crm.repository.LeadRepository;
import com.example.crm.service.CrmSyncService;
import com.example.crm.service.WelcomeEmailService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/crm")
@RequiredArgsConstructor
public class CrmLeadController {

    private final LeadRepository leadRepository;
    private final CrmSyncService crmSyncService;
    private final WelcomeEmailService emailService;

    // ---------------------------
    // SHOW LEADS FROM DB
    // ---------------------------
    @GetMapping("/leads")
    public String viewLeads(Model model) {
        List<Lead> leads = leadRepository.findAllByOrderByFollowUpDateAsc();
        model.addAttribute("leads", leads);
        return "crm";
    }

    // ---------------------------
    // SYNC FROM ADMIN
    // ---------------------------
    @GetMapping("/sync")
    public String syncLeads() {
        crmSyncService.syncLeadsFromAdmin();
        return "redirect:/crm/leads";
    }

    // ---------------------------
    // UPDATE LEAD FROM UI
    // ---------------------------
//    @PostMapping("/lead/update")
//    public String updateLead(
//            @RequestParam(required = false) Long id,
//            @RequestParam String phone,
//            @RequestParam CallStatus callStatus,
//            @RequestParam Boolean leadGenerated,
//            @RequestParam LeadStage stage,
//            @RequestParam(required = false) String remarks
//    ) {
//
//        Lead lead = (id != null)
//                ? leadRepository.findById(id).orElseThrow()
//                : leadRepository.findByPhone(phone).orElseThrow();
//
//        lead.setCallStatus(callStatus);
//        lead.setLeadGenerated(leadGenerated);
//        lead.setStage(stage);
//        lead.setRemarks(remarks);
//
//        if (callStatus == CallStatus.NOT_CONNECTED
//                || callStatus == CallStatus.NOT_RESPONDING) {
//
//            lead.setFollowUpDate(LocalDateTime.now().plusDays(1));
//            lead.setFollowUpDue(true);
//        } else {
//            lead.setFollowUpDue(false);
//            lead.setFollowUpDate(null);
//        }
//
//        leadRepository.save(lead);
//        return "redirect:/crm/leads";
//    }




    @PostMapping("/lead/update")
    public String updateLead(
            @RequestParam(value = "id", required = false) Long id,
            @RequestParam("phone") String phone,
            @RequestParam("callStatus") CallStatus callStatus,
            @RequestParam("leadGenerated") String leadGeneratedStr,
            @RequestParam("stage") LeadStage stage,
            @RequestParam(required = false) String remarks
    ) {

        Lead lead;

        // CASE 1: Update by ID
        if (id != null) {
            lead = leadRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Lead not found with ID: " + id));
        }
        // CASE 2: Update/Create by Phone
        else {
            lead = leadRepository.findByPhone(phone)
                    .orElseGet(() -> {
                        Lead newLead = new Lead();
                        newLead.setPhone(phone);
                        newLead.setStage(LeadStage.NEW);
                        newLead.setCreatedAt(LocalDateTime.now());
                        return newLead;
                    });
        }

        // ----------------------------
        // FIELD UPDATES
        // ----------------------------
        lead.setCallStatus(callStatus);
        lead.setStage(stage);
        lead.setRemarks(remarks);

        // Convert leadGenerated from String -> Boolean
        boolean leadGenerated = "true".equalsIgnoreCase(leadGeneratedStr);
        lead.setLeadGenerated(leadGenerated);

        // ----------------------------
        // FOLLOW-UP LOGIC
        // ----------------------------
        if (callStatus == CallStatus.NOT_CONNECTED || callStatus == CallStatus.NOT_RESPONDING) {
            lead.setFollowUpDate(LocalDateTime.now().plusDays(1));
            lead.setFollowUpDue(true);
        } else {
            lead.setFollowUpDate(null);
            lead.setFollowUpDue(false);
        }

        // ----------------------------
        // SAVE & EMAIL LOGIC
        // ----------------------------
        Lead savedLead = leadRepository.save(lead);

        // Send welcome email if lead generated & not already sent
        if (savedLead.getLeadGenerated() && !Boolean.TRUE.equals(savedLead.getEmailSent())) {
            emailService.sendWelcomeMail(savedLead.getEmail(), savedLead.getName());

            // Update DB flags
            savedLead.setEmailSent(true);
            savedLead.setHotLead(true);
            savedLead.setWelcomeMessageSent(true);
            savedLead.setStage(LeadStage.INTERESTED);

            leadRepository.save(savedLead); // Save updated email flags
        }

        return "redirect:/crm/leads";
    }


    // ---------------------------
    // EXPORT EXCEL
    // ---------------------------
    @GetMapping("/leads/export")
    public void exportLeads(HttpServletResponse response) throws IOException {

        response.setContentType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=Paisabada_CRM_Leads.xlsx");

        List<Lead> leads = leadRepository.findAllByOrderByFollowUpDateAsc();

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("CRM Leads");

        String[] headers = {
                "Name","Phone","Email","Call Status",
                "Lead Generated","Stage","Follow-up","Remarks","Email Status"
        };

        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }

        int rowNum = 1;
        for (Lead lead : leads) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(lead.getName());
            row.createCell(1).setCellValue(lead.getPhone());
            row.createCell(2).setCellValue(lead.getEmail());
            row.createCell(3).setCellValue(lead.getCallStatus().name());
            row.createCell(4).setCellValue(lead.getLeadGenerated() ? "YES" : "NO");
            row.createCell(5).setCellValue(lead.getStage().name());
            row.createCell(6).setCellValue(
                    lead.getFollowUpDate() != null
                            ? lead.getFollowUpDate().toString()
                            : "-"
            );
            row.createCell(7).setCellValue(lead.getRemarks());
            row.createCell(8).setCellValue(
                    lead.getEmailSent() ? "SENT" : "PENDING"
            );
        }

        workbook.write(response.getOutputStream());
        workbook.close();
    }
}
