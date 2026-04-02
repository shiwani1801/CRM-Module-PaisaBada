//package com.example.crm.controller;
//
//import com.example.crm.entity.Lead;
//import com.example.crm.enumClass.CallStatus;
//import com.example.crm.enumClass.LeadStage;
//import com.example.crm.repository.LeadRepository;
//import com.example.crm.service.WelcomeEmailService;
//import jakarta.servlet.http.HttpServletResponse;
//import lombok.RequiredArgsConstructor;
//import org.apache.poi.ss.usermodel.*;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.domain.Sort;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//
//import java.io.IOException;
//import java.sql.Timestamp;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.time.LocalTime;
//import java.util.List;
//
//
//@Controller
//@RequestMapping("/crm")
//@RequiredArgsConstructor
//public class CrmLeadController {
//
//    private final LeadRepository leadRepository;
//    private final WelcomeEmailService emailService;
//
//
//    @PostMapping("/lead/update")
//    public String updateLead(
//
//            @RequestParam(value = "id", required = false) Long id,
//            @RequestParam(value = "phone", required = false) String phone,
//            @RequestParam("callStatus") CallStatus callStatus,
//            @RequestParam("leadGenerated") String leadGeneratedStr,
//            @RequestParam("stage") LeadStage stage,
//            @RequestParam(required = false) String remarks,
//            @RequestParam(required = false) String followUpDate,
//
//            @RequestParam(defaultValue="0") int page,
//            @RequestParam(required=false) String view,
//
//            @RequestParam(required=false) String name,
//            @RequestParam(required=false) String date
//
//    ) {
//
//        Lead lead;
//
//        if (id == null && (phone == null || phone.isBlank())) {
//            throw new IllegalArgumentException("Either ID or Phone must be provided");
//        }
//
//        if (id != null) {
//            lead = leadRepository.findById(id)
//                    .orElseThrow(() -> new RuntimeException("Lead not found with ID: " + id));
//        } else {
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
//        lead.setCallStatus(callStatus);
//        lead.setStage(stage);
//        lead.setRemarks(remarks);
//
//        boolean leadGenerated = "true".equalsIgnoreCase(leadGeneratedStr);
//        lead.setLeadGenerated(leadGenerated);
//
//        if(followUpDate != null && !followUpDate.isEmpty()) {
//            lead.setFollowUpDate(LocalDateTime.parse(followUpDate));
//        }
//
//        Lead savedLead = leadRepository.save(lead);
//
//        if (savedLead.getCallStatus() == CallStatus.CONNECTED
//                && !Boolean.TRUE.equals(savedLead.getEmailSent())) {
//            emailService.sendWelcomeMail(savedLead.getEmail(), savedLead.getName());
//
//            savedLead.setEmailSent(true);
//            savedLead.setHotLead(true);
//            savedLead.setWelcomeMessageSent(true);
//            savedLead.setStage(LeadStage.INTERESTED);
//
//            leadRepository.save(savedLead);
//        }
//
//        return "redirect:/crm/leads?page=" + page +
//                "&view=" + view +
//                (name != null ? "&name=" + name : "") +
//                (phone != null ? "&phone=" + phone : "") +
//                (date != null ? "&date=" + date : "");
//
//    }
//
//    @GetMapping("/leads/export")
//    public void exportLeadsToExcel(
//
//            @RequestParam(required = false) String name,
//            @RequestParam(required = false) String phone,
//            @RequestParam(required = false) String date,
//
//            HttpServletResponse response
//
//    ) throws IOException {
//
//        response.setContentType(
//                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
//
//        response.setHeader(
//                "Content-Disposition",
//                "attachment; filename=Paisabada_CRM_Leads.xlsx");
//
//        LocalDateTime start = null;
//        LocalDateTime end = null;
//
//        if (date != null && !date.isEmpty()) {
//
//            LocalDate localDate = LocalDate.parse(date);
//
//            start = localDate.atStartOfDay();
//            end = localDate.atTime(LocalTime.MAX);
//        }
//
//        List<Lead> leads = leadRepository.searchLeads(
//                name,
//                phone,
//                start,
//                end
//        );
//
//
//        Workbook workbook = new XSSFWorkbook();
//        Sheet sheet = workbook.createSheet("CRM Leads");
//
//        CellStyle headerStyle = workbook.createCellStyle();
//
//        Font headerFont = workbook.createFont();
//        headerFont.setBold(true);
//        headerFont.setColor(IndexedColors.WHITE.getIndex());
//
//        headerStyle.setFont(headerFont);
//        headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
//        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
//        headerStyle.setAlignment(HorizontalAlignment.CENTER);
//
//        CellStyle dateStyle = workbook.createCellStyle();
//
//        CreationHelper helper = workbook.getCreationHelper();
//
//        dateStyle.setDataFormat(
//                helper.createDataFormat().getFormat("dd-MM-yyyy HH:mm")
//        );
//
//
//        CellStyle connectedStyle = workbook.createCellStyle();
//        connectedStyle.setFillForegroundColor(
//                IndexedColors.LIGHT_GREEN.getIndex());
//        connectedStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
//
//
//        CellStyle notConnectedStyle = workbook.createCellStyle();
//        notConnectedStyle.setFillForegroundColor(
//                IndexedColors.ROSE.getIndex());
//        notConnectedStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
//
//
//        CellStyle notRespondingStyle = workbook.createCellStyle();
//        notRespondingStyle.setFillForegroundColor(
//                IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
//        notRespondingStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
//
//        CellStyle leadYesStyle = workbook.createCellStyle();
//        leadYesStyle.setFillForegroundColor(
//                IndexedColors.LIGHT_GREEN.getIndex());
//        leadYesStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
//
//
//        CellStyle leadNoStyle = workbook.createCellStyle();
//        leadNoStyle.setFillForegroundColor(
//                IndexedColors.LIGHT_YELLOW.getIndex());
//        leadNoStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
//
//        CellStyle emailSentStyle = workbook.createCellStyle();
//        emailSentStyle.setFillForegroundColor(
//                IndexedColors.LIGHT_GREEN.getIndex());
//        emailSentStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
//
//        CellStyle emailPendingStyle = workbook.createCellStyle();
//        emailPendingStyle.setFillForegroundColor(
//                IndexedColors.ROSE.getIndex());
//        emailPendingStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
//
//
//        String[] headers = {
//
//                "Name",
//                "Phone",
//                "Email",
//                "Call Status",
//                "Lead Generated",
//                "Stage",
//                "Follow Up Date",
//                "Remarks",
//                "Email Status"
//        };
//
//
//        Row headerRow = sheet.createRow(0);
//
//        for (int i = 0; i < headers.length; i++) {
//
//            Cell cell = headerRow.createCell(i);
//
//            cell.setCellValue(headers[i]);
//
//            cell.setCellStyle(headerStyle);
//        }
//
//        int rowNum = 1;
//
//        for (Lead lead : leads) {
//
//            Row row = sheet.createRow(rowNum++);
//
//            row.createCell(0).setCellValue(lead.getName());
//            row.createCell(1).setCellValue(lead.getPhone());
//            row.createCell(2).setCellValue(lead.getEmail());
//
//
//            // Call Status with color
//            Cell callCell = row.createCell(3);
//
//            if (lead.getCallStatus() != null) {
//
//                callCell.setCellValue(lead.getCallStatus().name());
//
//                switch (lead.getCallStatus()) {
//
//                    case CONNECTED ->
//                            callCell.setCellStyle(connectedStyle);
//
//                    case NOT_CONNECTED ->
//                            callCell.setCellStyle(notConnectedStyle);
//
//                    case NOT_RESPONDING ->
//                            callCell.setCellStyle(notRespondingStyle);
//                }
//
//            } else {
//
//                callCell.setCellValue("-");
//            }
//
//
//            // Lead Generated with color
//            Cell leadGenCell = row.createCell(4);
//
//            if (Boolean.TRUE.equals(lead.getLeadGenerated())) {
//
//                leadGenCell.setCellValue("YES");
//
//                leadGenCell.setCellStyle(leadYesStyle);
//
//            } else {
//
//                leadGenCell.setCellValue("NO");
//
//                leadGenCell.setCellStyle(leadNoStyle);
//            }
//
//
//            // Stage
//            row.createCell(5).setCellValue(
//                    lead.getStage() != null ?
//                            lead.getStage().name() : "-"
//            );
//
//
//            // Followup Date with format
//            Cell dateCell = row.createCell(6);
//
//            if (lead.getFollowUpDate() != null) {
//
//                dateCell.setCellValue(
//                        Timestamp.valueOf(lead.getFollowUpDate())
//                );
//
//                dateCell.setCellStyle(dateStyle);
//
//            } else {
//
//                dateCell.setCellValue("-");
//            }
//
//
//            // Remarks
//            row.createCell(7).setCellValue(
//                    lead.getRemarks() != null ?
//                            lead.getRemarks() : "-"
//            );
//
//
//            // Email status with color
//            Cell emailCell = row.createCell(8);
//
//            if (Boolean.TRUE.equals(lead.getEmailSent())) {
//
//                emailCell.setCellValue("SENT");
//
//                emailCell.setCellStyle(emailSentStyle);
//
//            } else {
//
//                emailCell.setCellValue("PENDING");
//
//                emailCell.setCellStyle(emailPendingStyle);
//            }
//
//        }
//        // Auto size columns
//        for (int i = 0; i < headers.length; i++) {
//
//            sheet.autoSizeColumn(i);
//        }
//        // Freeze header
//        sheet.createFreezePane(0, 1);
//        workbook.write(response.getOutputStream());
//        workbook.close();
//    }
//
//
//    @GetMapping("/leads/export/today")
//    public void exportTodayLeads(HttpServletResponse response)
//            throws IOException {
//
//        response.setContentType(
//                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
//
//        response.setHeader(
//                "Content-Disposition",
//                "attachment; filename=Paisabada_CRM_Today_Leads.xlsx");
//
//
//        //  Get today's start and end time
//        LocalDate today = LocalDate.now();
//
//        LocalDateTime start = today.atStartOfDay();
//        LocalDateTime end = today.atTime(LocalTime.MAX);
//
//
//        //  Fetch today's leads
//        List<Lead> leads =
//                leadRepository.findByCreatedAtBetween(start, end);
//
//
//        //  Create Excel
//        Workbook workbook = new XSSFWorkbook();
//        Sheet sheet = workbook.createSheet("Today's CRM Leads");
//
//
//        // ================= HEADER STYLE =================
//
//        CellStyle headerStyle = workbook.createCellStyle();
//
//        Font headerFont = workbook.createFont();
//        headerFont.setBold(true);
//        headerFont.setColor(IndexedColors.WHITE.getIndex());
//
//        headerStyle.setFont(headerFont);
//        headerStyle.setFillForegroundColor(
//                IndexedColors.DARK_BLUE.getIndex());
//
//        headerStyle.setFillPattern(
//                FillPatternType.SOLID_FOREGROUND);
//
//        headerStyle.setAlignment(HorizontalAlignment.CENTER);
//
//
//        // ================= DATE STYLE =================
//
//        CellStyle dateStyle = workbook.createCellStyle();
//
//        CreationHelper helper =
//                workbook.getCreationHelper();
//
//        dateStyle.setDataFormat(
//                helper.createDataFormat()
//                        .getFormat("dd-MM-yyyy HH:mm"));
//
//
//        // ================= STATUS COLORS =================
//
//        CellStyle connectedStyle = workbook.createCellStyle();
//        connectedStyle.setFillForegroundColor(
//                IndexedColors.LIGHT_GREEN.getIndex());
//        connectedStyle.setFillPattern(
//                FillPatternType.SOLID_FOREGROUND);
//
//
//        CellStyle notConnectedStyle = workbook.createCellStyle();
//        notConnectedStyle.setFillForegroundColor(
//                IndexedColors.ROSE.getIndex());
//        notConnectedStyle.setFillPattern(
//                FillPatternType.SOLID_FOREGROUND);
//
//
//        CellStyle notRespondingStyle = workbook.createCellStyle();
//        notRespondingStyle.setFillForegroundColor(
//                IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
//        notRespondingStyle.setFillPattern(
//                FillPatternType.SOLID_FOREGROUND);
//
//
//        CellStyle leadYesStyle = workbook.createCellStyle();
//        leadYesStyle.setFillForegroundColor(
//                IndexedColors.LIGHT_GREEN.getIndex());
//        leadYesStyle.setFillPattern(
//                FillPatternType.SOLID_FOREGROUND);
//
//
//        CellStyle leadNoStyle = workbook.createCellStyle();
//        leadNoStyle.setFillForegroundColor(
//                IndexedColors.LIGHT_YELLOW.getIndex());
//        leadNoStyle.setFillPattern(
//                FillPatternType.SOLID_FOREGROUND);
//
//
//        CellStyle emailSentStyle = workbook.createCellStyle();
//        emailSentStyle.setFillForegroundColor(
//                IndexedColors.LIGHT_GREEN.getIndex());
//        emailSentStyle.setFillPattern(
//                FillPatternType.SOLID_FOREGROUND);
//
//
//        CellStyle emailPendingStyle = workbook.createCellStyle();
//        emailPendingStyle.setFillForegroundColor(
//                IndexedColors.ROSE.getIndex());
//        emailPendingStyle.setFillPattern(
//                FillPatternType.SOLID_FOREGROUND);
//
//
//        // ================= HEADERS =================
//
//        String[] headers = {
//                "Name",
//                "Phone",
//                "Email",
//                "Call Status",
//                "Lead Generated",
//                "Stage",
//                "Created Date",
//                "Follow Up Date",
//                "Remarks",
//                "Email Status"
//        };
//
//
//        Row headerRow = sheet.createRow(0);
//
//        for (int i = 0; i < headers.length; i++) {
//
//            Cell cell = headerRow.createCell(i);
//
//            cell.setCellValue(headers[i]);
//
//            cell.setCellStyle(headerStyle);
//        }
//
//
//        // ================= DATA =================
//
//        int rowNum = 1;
//
//        for (Lead lead : leads) {
//
//            Row row = sheet.createRow(rowNum++);
//
//
//            row.createCell(0).setCellValue(
//                    lead.getName() != null ? lead.getName() : "-");
//
//
//            row.createCell(1).setCellValue(
//                    lead.getPhone() != null ? lead.getPhone() : "-");
//
//
//            row.createCell(2).setCellValue(
//                    lead.getEmail() != null ? lead.getEmail() : "-");
//
//
//            // Call Status
//            Cell callStatusCell = row.createCell(3);
//
//            if (lead.getCallStatus() != null) {
//
//                callStatusCell.setCellValue(
//                        lead.getCallStatus().name());
//
//                switch (lead.getCallStatus()) {
//
//                    case CONNECTED ->
//                            callStatusCell.setCellStyle(connectedStyle);
//
//                    case NOT_CONNECTED ->
//                            callStatusCell.setCellStyle(notConnectedStyle);
//
//                    case NOT_RESPONDING ->
//                            callStatusCell.setCellStyle(notRespondingStyle);
//                }
//
//            } else {
//
//                callStatusCell.setCellValue("-");
//            }
//
//
//            // Lead Generated
//            Cell leadGenCell = row.createCell(4);
//
//            if (Boolean.TRUE.equals(lead.getLeadGenerated())) {
//
//                leadGenCell.setCellValue("YES");
//
//                leadGenCell.setCellStyle(leadYesStyle);
//
//            } else {
//
//                leadGenCell.setCellValue("NO");
//
//                leadGenCell.setCellStyle(leadNoStyle);
//            }
//
//
//            row.createCell(5).setCellValue(
//                    lead.getStage() != null ?
//                            lead.getStage().name() : "-");
//
//
//            // Created Date
//            Cell createdCell = row.createCell(6);
//
//            if (lead.getCreatedAt() != null) {
//
//                createdCell.setCellValue(
//                        java.sql.Timestamp.valueOf(
//                                lead.getCreatedAt()));
//
//                createdCell.setCellStyle(dateStyle);
//
//            } else {
//
//                createdCell.setCellValue("-");
//            }
//
//
//            // FollowUp Date
//            Cell followCell = row.createCell(7);
//
//            if (lead.getFollowUpDate() != null) {
//
//                followCell.setCellValue(
//                        java.sql.Timestamp.valueOf(
//                                lead.getFollowUpDate()));
//
//                followCell.setCellStyle(dateStyle);
//
//            } else {
//
//                followCell.setCellValue("-");
//            }
//
//
//            row.createCell(8).setCellValue(
//                    lead.getRemarks() != null ?
//                            lead.getRemarks() : "-");
//
//
//            // Email Status
//            Cell emailCell = row.createCell(9);
//
//            if (Boolean.TRUE.equals(lead.getEmailSent())) {
//
//                emailCell.setCellValue("SENT");
//
//                emailCell.setCellStyle(emailSentStyle);
//
//            } else {
//
//                emailCell.setCellValue("PENDING");
//
//                emailCell.setCellStyle(emailPendingStyle);
//            }
//        }
//
//
//        // Auto size columns
//        for (int i = 0; i < headers.length; i++) {
//
//            sheet.autoSizeColumn(i);
//        }
//
//
//        // Freeze header row
//        sheet.createFreezePane(0, 1);
//
//
//        // Write Excel
//        workbook.write(response.getOutputStream());
//
//        workbook.close();
//    }
//
//
////    @GetMapping("/leads")
////    public String getLeads(
////
////            @RequestParam(required = false) String name,
////            @RequestParam(required = false) String phone,
////            @RequestParam(required = false) String date,
////            @RequestParam(defaultValue = "today") String view,
////            @RequestParam(defaultValue = "0") int page,
////
////            Model model
////
////    ) {
////
////        Pageable pageable = PageRequest.of(page, 10, Sort.by("createdAt").descending());
////
////        LocalDateTime start = null;
////        LocalDateTime end = null;
////
////        // DEFAULT = TODAY
////        if ("today".equals(view)) {
////
////            LocalDate today = LocalDate.now();
////
////            start = today.atStartOfDay();
////            end = today.atTime(LocalTime.MAX);
////        }
////
////        // If specific date filter selected
////        if (date != null && !date.isEmpty()) {
////
////            LocalDate filterDate = LocalDate.parse(date);
////
////            start = filterDate.atStartOfDay();
////            end = filterDate.atTime(LocalTime.MAX);
////        }
////
////        Page<Lead> leadPage =
////                leadRepository.searchLeadsWithPagination(
////                        name, phone, start, end, pageable);
////
////        model.addAttribute("leadPage", leadPage);
////        model.addAttribute("currentView", view);
////
////        return "crm";
////    }
//
//
//
//    @GetMapping("/leads")
//    public String getLeads(
//
//            @RequestParam(required = false) String name,
//            @RequestParam(required = false) String phone,
//            @RequestParam(required = false) String date,
//            @RequestParam(defaultValue = "today") String view,
//            @RequestParam(defaultValue = "0") int page,
//
//            Model model
//    ) {
//
//        Pageable pageable = PageRequest.of(page, 10, Sort.by("createdAt").descending());
//
//        LocalDateTime start = null;
//        LocalDateTime end = null;
//
//        //  PRIORITY 1: DATE FILTER (from UI)
//        if (date != null && !date.isEmpty()) {
//
//            LocalDate filterDate = LocalDate.parse(date);
//            start = filterDate.atStartOfDay();
//            end = filterDate.atTime(LocalTime.MAX);
//
//        }
//
//        //  PRIORITY 2: VIEW = TODAY
//        else if ("today".equalsIgnoreCase(view)) {
//
//            LocalDate today = LocalDate.now();
//            start = today.atStartOfDay();
//            end = today.atTime(LocalTime.MAX);
//
//        }
//
//        //  VIEW = ALL → no date filter (start/end = null)
//
//        Page<Lead> leadPage =
//                leadRepository.searchLeadsWithPagination(
//                        name, phone, start, end, pageable);
//
//        model.addAttribute("leadPage", leadPage);
//        model.addAttribute("currentView", view);
//
//        return "crm";
//    }
//
//}
//
//
//






package com.example.crm.controller;

import com.example.crm.entity.Lead;
import com.example.crm.enumClass.CallStatus;
import com.example.crm.enumClass.LeadStage;
import com.example.crm.repository.LeadRepository;
import com.example.crm.service.WelcomeEmailService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;


@Controller
@RequestMapping("/crm")
@RequiredArgsConstructor
public class CrmLeadController {

    private final LeadRepository leadRepository;
    private final WelcomeEmailService emailService;


    @PostMapping("/lead/update")
    public String updateLead(

            @RequestParam(value = "id", required = false) Long id,
            @RequestParam(value = "phone", required = false) String phone,
            @RequestParam("callStatus") CallStatus callStatus,
            @RequestParam("leadGenerated") String leadGeneratedStr,
            @RequestParam("stage") LeadStage stage,
            @RequestParam(required = false) String remarks,
            @RequestParam(required = false) String followUpDate,

            @RequestParam(defaultValue="0") int page,
            @RequestParam(required=false) String view,

            @RequestParam(required=false) String name,
            @RequestParam(required=false) String date

    ) {

        Lead lead;

        if (id == null && (phone == null || phone.isBlank())) {
            throw new IllegalArgumentException("Either ID or Phone must be provided");
        }

        if (id != null) {
            lead = leadRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Lead not found with ID: " + id));
        } else {
            lead = leadRepository.findByPhone(phone)
                    .orElseGet(() -> {
                        Lead newLead = new Lead();
                        newLead.setPhone(phone);
                        newLead.setStage(LeadStage.NEW);
                        newLead.setCreatedAt(LocalDateTime.now());
                        return newLead;
                    });
        }

        lead.setCallStatus(callStatus);
        lead.setStage(stage);
        lead.setRemarks(remarks);

        boolean leadGenerated = "true".equalsIgnoreCase(leadGeneratedStr);
        lead.setLeadGenerated(leadGenerated);

        if(followUpDate != null && !followUpDate.isEmpty()) {
            lead.setFollowUpDate(LocalDateTime.parse(followUpDate));
        }

        Lead savedLead = leadRepository.save(lead);

        if (savedLead.getCallStatus() == CallStatus.CONNECTED
                && !Boolean.TRUE.equals(savedLead.getEmailSent())) {
            emailService.sendWelcomeMail(savedLead.getEmail(),
                    savedLead.getName());

            savedLead.setEmailSent(true);
            savedLead.setHotLead(true);
            savedLead.setWelcomeMessageSent(true);
            savedLead.setStage(LeadStage.INTERESTED);

            leadRepository.save(savedLead);
        }

        return "redirect:/crm/leads?page=" + page +
                "&view=" + view +
                (name != null ? "&name=" + name : "") +
                (phone != null ? "&phone=" + phone : "") +
                (date != null ? "&date=" + date : "");

    }

    @GetMapping("/leads/export")
    public void exportLeadsToExcel(

            @RequestParam(required = false) String name,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String date,

            HttpServletResponse response

    ) throws IOException {

        response.setContentType(

                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

        response.setHeader(
                "Content-Disposition",
                "attachment; filename=Paisabada_CRM_Leads.xlsx");

        LocalDateTime start = null;
        LocalDateTime end = null;

        if (date != null && !date.isEmpty()) {

            LocalDate localDate = LocalDate.parse(date);

            start = localDate.atStartOfDay();
            end = localDate.atTime(LocalTime.MAX);
        }

        List<Lead> leads = leadRepository.searchLeads(
                name,
                phone,
                start,
                end
        );


        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("CRM Leads");

        CellStyle headerStyle = workbook.createCellStyle();

        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.WHITE.getIndex());

        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);

        CellStyle dateStyle = workbook.createCellStyle();

        CreationHelper helper = workbook.getCreationHelper();

        dateStyle.setDataFormat(
                helper.createDataFormat().getFormat("dd-MM-yyyy HH:mm")
        );


        CellStyle connectedStyle = workbook.createCellStyle();
        connectedStyle.setFillForegroundColor(
                IndexedColors.LIGHT_GREEN.getIndex());
        connectedStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);


        CellStyle notConnectedStyle = workbook.createCellStyle();
        notConnectedStyle.setFillForegroundColor(
                IndexedColors.ROSE.getIndex());
        notConnectedStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);


        CellStyle notRespondingStyle = workbook.createCellStyle();
        notRespondingStyle.setFillForegroundColor(
                IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
        notRespondingStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        CellStyle leadYesStyle = workbook.createCellStyle();
        leadYesStyle.setFillForegroundColor(
                IndexedColors.LIGHT_GREEN.getIndex());
        leadYesStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);


        CellStyle leadNoStyle = workbook.createCellStyle();
        leadNoStyle.setFillForegroundColor(
                IndexedColors.LIGHT_YELLOW.getIndex());
        leadNoStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        CellStyle emailSentStyle = workbook.createCellStyle();
        emailSentStyle.setFillForegroundColor(
                IndexedColors.LIGHT_GREEN.getIndex());
        emailSentStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        CellStyle emailPendingStyle = workbook.createCellStyle();
        emailPendingStyle.setFillForegroundColor(
                IndexedColors.ROSE.getIndex());
        emailPendingStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);


        String[] headers = {

                "Name",
                "Phone",
                "Email",
                "Call Status",
                "Lead Generated",
                "Stage",
                "Follow Up Date",
                "Remarks",
                "Email Status"
        };


        Row headerRow = sheet.createRow(0);

        for (int i = 0; i < headers.length; i++) {

            Cell cell = headerRow.createCell(i);

            cell.setCellValue(headers[i]);

            cell.setCellStyle(headerStyle);
        }

        int rowNum = 1;

        for (Lead lead : leads) {

            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(lead.getName());
            row.createCell(1).setCellValue(lead.getPhone());
            row.createCell(2).setCellValue(lead.getEmail());


            // Call Status with color
            Cell callCell = row.createCell(3);

            if (lead.getCallStatus() != null) {

                callCell.setCellValue(lead.getCallStatus().name());

                switch (lead.getCallStatus()) {

                    case CONNECTED ->
                            callCell.setCellStyle(connectedStyle);

                    case NOT_CONNECTED ->
                            callCell.setCellStyle(notConnectedStyle);

                    case NOT_RESPONDING ->
                            callCell.setCellStyle(notRespondingStyle);
                }

            } else {

                callCell.setCellValue("-");
            }


            // Lead Generated with color
            Cell leadGenCell = row.createCell(4);

            if (Boolean.TRUE.equals(lead.getLeadGenerated())) {

                leadGenCell.setCellValue("YES");

                leadGenCell.setCellStyle(leadYesStyle);

            } else {

                leadGenCell.setCellValue("NO");

                leadGenCell.setCellStyle(leadNoStyle);
            }


            // Stage
            row.createCell(5).setCellValue(
                    lead.getStage() != null ?
                            lead.getStage().name() : "-"
            );


            // Followup Date with format
            Cell dateCell = row.createCell(6);

            if (lead.getFollowUpDate() != null) {

                dateCell.setCellValue(
                        Timestamp.valueOf(lead.getFollowUpDate())
                );

                dateCell.setCellStyle(dateStyle);

            } else {

                dateCell.setCellValue("-");
            }


            // Remarks
            row.createCell(7).setCellValue(
                    lead.getRemarks() != null ?
                            lead.getRemarks() : "-"
            );


            // Email status with color
            Cell emailCell = row.createCell(8);

            if (Boolean.TRUE.equals(lead.getEmailSent())) {

                emailCell.setCellValue("SENT");

                emailCell.setCellStyle(emailSentStyle);

            } else {

                emailCell.setCellValue("PENDING");

                emailCell.setCellStyle(emailPendingStyle);
            }

        }
        // Auto size columns
        for (int i = 0; i < headers.length; i++) {

            sheet.autoSizeColumn(i);
        }
        // Freeze header
        sheet.createFreezePane(0, 1);
        workbook.write(response.getOutputStream());
        workbook.close();
    }


    @GetMapping("/leads/export/today")
    public void exportTodayLeads(HttpServletResponse response)
            throws IOException {

        response.setContentType(

                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

        response.setHeader(
                "Content-Disposition",
                "attachment; filename=Paisabada_CRM_Today_Leads.xlsx");


        //  Get today's start and end time
        LocalDate today = LocalDate.now();

        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.atTime(LocalTime.MAX);


        //  Fetch today's leads
        List<Lead> leads =
                leadRepository.findByCreatedAtBetween(start, end);


        //  Create Excel
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Today's CRM Leads");


        // ================= HEADER STYLE =================

        CellStyle headerStyle = workbook.createCellStyle();

        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.WHITE.getIndex());

        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(
                IndexedColors.DARK_BLUE.getIndex());

        headerStyle.setFillPattern(
                FillPatternType.SOLID_FOREGROUND);

        headerStyle.setAlignment(HorizontalAlignment.CENTER);


        // ================= DATE STYLE =================

        CellStyle dateStyle = workbook.createCellStyle();

        CreationHelper helper =
                workbook.getCreationHelper();

        dateStyle.setDataFormat(
                helper.createDataFormat()
                        .getFormat("dd-MM-yyyy HH:mm"));


        // ================= STATUS COLORS =================

        CellStyle connectedStyle = workbook.createCellStyle();
        connectedStyle.setFillForegroundColor(
                IndexedColors.LIGHT_GREEN.getIndex());
        connectedStyle.setFillPattern(
                FillPatternType.SOLID_FOREGROUND);


        CellStyle notConnectedStyle = workbook.createCellStyle();
        notConnectedStyle.setFillForegroundColor(
                IndexedColors.ROSE.getIndex());
        notConnectedStyle.setFillPattern(
                FillPatternType.SOLID_FOREGROUND);


        CellStyle notRespondingStyle = workbook.createCellStyle();
        notRespondingStyle.setFillForegroundColor(
                IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
        notRespondingStyle.setFillPattern(
                FillPatternType.SOLID_FOREGROUND);


        CellStyle leadYesStyle = workbook.createCellStyle();
        leadYesStyle.setFillForegroundColor(
                IndexedColors.LIGHT_GREEN.getIndex());
        leadYesStyle.setFillPattern(
                FillPatternType.SOLID_FOREGROUND);


        CellStyle leadNoStyle = workbook.createCellStyle();
        leadNoStyle.setFillForegroundColor(
                IndexedColors.LIGHT_YELLOW.getIndex());
        leadNoStyle.setFillPattern(
                FillPatternType.SOLID_FOREGROUND);


        CellStyle emailSentStyle = workbook.createCellStyle();
        emailSentStyle.setFillForegroundColor(
                IndexedColors.LIGHT_GREEN.getIndex());
        emailSentStyle.setFillPattern(
                FillPatternType.SOLID_FOREGROUND);


        CellStyle emailPendingStyle = workbook.createCellStyle();
        emailPendingStyle.setFillForegroundColor(
                IndexedColors.ROSE.getIndex());
        emailPendingStyle.setFillPattern(
                FillPatternType.SOLID_FOREGROUND);


        // ================= HEADERS =================

        String[] headers = {
                "Name",
                "Phone",
                "Email",
                "Call Status",
                "Lead Generated",
                "Stage",
                "Created Date",
                "Follow Up Date",
                "Remarks",
                "Email Status"
        };


        Row headerRow = sheet.createRow(0);

        for (int i = 0; i < headers.length; i++) {

            Cell cell = headerRow.createCell(i);

            cell.setCellValue(headers[i]);

            cell.setCellStyle(headerStyle);
        }


        // ================= DATA =================

        int rowNum = 1;

        for (Lead lead : leads) {

            Row row = sheet.createRow(rowNum++);


            row.createCell(0).setCellValue(
                    lead.getName() != null ? lead.getName() : "-");


            row.createCell(1).setCellValue(
                    lead.getPhone() != null ? lead.getPhone() : "-");


            row.createCell(2).setCellValue(
                    lead.getEmail() != null ? lead.getEmail() : "-");


            // Call Status
            Cell callStatusCell = row.createCell(3);

            if (lead.getCallStatus() != null) {

                callStatusCell.setCellValue(
                        lead.getCallStatus().name());

                switch (lead.getCallStatus()) {

                    case CONNECTED ->
                            callStatusCell.setCellStyle(connectedStyle);

                    case NOT_CONNECTED ->
                            callStatusCell.setCellStyle(notConnectedStyle);

                    case NOT_RESPONDING ->
                            callStatusCell.setCellStyle(notRespondingStyle);
                }

            } else {

                callStatusCell.setCellValue("-");
            }


            // Lead Generated
            Cell leadGenCell = row.createCell(4);

            if (Boolean.TRUE.equals(lead.getLeadGenerated())) {

                leadGenCell.setCellValue("YES");

                leadGenCell.setCellStyle(leadYesStyle);

            } else {

                leadGenCell.setCellValue("NO");

                leadGenCell.setCellStyle(leadNoStyle);
            }


            row.createCell(5).setCellValue(
                    lead.getStage() != null ?
                            lead.getStage().name() : "-");


            // Created Date
            Cell createdCell = row.createCell(6);

            if (lead.getCreatedAt() != null) {

                createdCell.setCellValue(
                        java.sql.Timestamp.valueOf(
                                lead.getCreatedAt()));

                createdCell.setCellStyle(dateStyle);

            } else {

                createdCell.setCellValue("-");
            }


            // FollowUp Date
            Cell followCell = row.createCell(7);

            if (lead.getFollowUpDate() != null) {

                followCell.setCellValue(
                        java.sql.Timestamp.valueOf(
                                lead.getFollowUpDate()));

                followCell.setCellStyle(dateStyle);

            } else {

                followCell.setCellValue("-");
            }


            row.createCell(8).setCellValue(
                    lead.getRemarks() != null ?
                            lead.getRemarks() : "-");


            // Email Status
            Cell emailCell = row.createCell(9);

            if (Boolean.TRUE.equals(lead.getEmailSent())) {

                emailCell.setCellValue("SENT");

                emailCell.setCellStyle(emailSentStyle);

            } else {

                emailCell.setCellValue("PENDING");

                emailCell.setCellStyle(emailPendingStyle);
            }
        }


        // Auto size columns
        for (int i = 0; i < headers.length; i++) {

            sheet.autoSizeColumn(i);
        }


        // Freeze header row
        sheet.createFreezePane(0, 1);


        // Write Excel
        workbook.write(response.getOutputStream());

        workbook.close();
    }


    @GetMapping("/leads")
    public String getLeads(

            @RequestParam(required = false) String name,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String date,
            @RequestParam(defaultValue = "today") String view,
            @RequestParam(defaultValue = "0") int page,

            Model model

    ) {

        Pageable pageable = PageRequest.of(page, 10,
                Sort.by("createdAt").descending());

        LocalDateTime start = null;
        LocalDateTime end = null;

        // DEFAULT = TODAY
        if ("today".equals(view)) {

            LocalDate today = LocalDate.now();

            start = today.atStartOfDay();
            end = today.atTime(LocalTime.MAX);
        }

        // If specific date filter selected
        if (date != null && !date.isEmpty()) {

            LocalDate filterDate = LocalDate.parse(date);

            start = filterDate.atStartOfDay();
            end = filterDate.atTime(LocalTime.MAX);
        }

        Page<Lead> leadPage =
                leadRepository.searchLeadsWithPagination(
                        name, phone, start, end, pageable);

        model.addAttribute("leadPage", leadPage);
        model.addAttribute("currentView", view);

        return "crm";
    }


}



