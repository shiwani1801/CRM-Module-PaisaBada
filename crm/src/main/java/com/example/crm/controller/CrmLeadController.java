package com.example.crm.controller;

import com.example.crm.entity.Lead;
import com.example.crm.enumClass.CallStatus;
import com.example.crm.enumClass.LeadStage;
import com.example.crm.repository.LeadRepository;
import com.example.crm.service.LeadService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/crm")
@RequiredArgsConstructor
public class CrmLeadController {

    private final LeadService leadService;
    private final LeadRepository leadRepository;

    @GetMapping("/leads")
    public String viewLeads(Model model) {
        model.addAttribute("leads", leadRepository.findAll());
        return "crm";
    }

    @PostMapping("/lead/update")
    public String updateLead(
            @RequestParam Long id,
            @RequestParam CallStatus callStatus,
            @RequestParam Boolean leadGenerated,
            @RequestParam LeadStage stage
    ) {
        Lead lead = leadRepository.findById(id).orElseThrow();

        lead.setCallStatus(callStatus);
        lead.setLeadGenerated(leadGenerated);
        lead.setStage(stage);

        if (callStatus == CallStatus.CONNECTED && leadGenerated) {
            lead.setHotLead(true);
            lead.setWelcomeMessageSent(true);
            lead.setFollowUpDate(LocalDateTime.now().plusHours(24));
        }

        leadService.saveOrUpdateLead(lead);

        return "redirect:/crm/leads";
    }


    @GetMapping("/leads/export")
    public void exportLeadsToExcel(HttpServletResponse response) throws IOException {

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=Paisabada_CRM_Leads.xlsx");

        List<Lead> leads = leadRepository.findAllByOrderByFollowUpDateAsc();

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("CRM Leads");

        /* ================= HEADER STYLE ================= */
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setBorderBottom(BorderStyle.THIN);

        /* ================= NORMAL CELL ================= */
        CellStyle normalStyle = workbook.createCellStyle();
        normalStyle.setBorderBottom(BorderStyle.THIN);

        /* ================= DATE STYLE ================= */
        CellStyle dateStyle = workbook.createCellStyle();
        CreationHelper helper = workbook.getCreationHelper();
        dateStyle.setDataFormat(helper.createDataFormat().getFormat("dd-MM-yyyy HH:mm"));

        /* ================= STATUS STYLES ================= */
        CellStyle greenStyle = workbook.createCellStyle();
        greenStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
        greenStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        CellStyle redStyle = workbook.createCellStyle();
        redStyle.setFillForegroundColor(IndexedColors.ROSE.getIndex());
        redStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        /* ================= HEADER ================= */
        String[] headers = {
                "Name", "Phone", "Email", "Call Status",
                "Lead Generated", "Stage", "Follow-up Date","Remark","Email Status"
        };

        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        /* ================= DATA ================= */
        int rowNum = 1;
        for (Lead lead : leads) {
            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(lead.getName());
            row.createCell(1).setCellValue(lead.getPhone());
            row.createCell(2).setCellValue(lead.getEmail());
            row.createCell(3).setCellValue(
                    lead.getCallStatus() != null ? lead.getCallStatus().name() : "NOT_SET"
            );
            row.createCell(4).setCellValue(lead.getLeadGenerated() ? "YES" : "NO");
            row.createCell(5).setCellValue(lead.getStage().name());

            // Follow-up date
            Cell followUpCell = row.createCell(6);
            if (lead.getFollowUpDate() != null) {
                followUpCell.setCellValue(
                        java.sql.Timestamp.valueOf(lead.getFollowUpDate())
                );
                followUpCell.setCellStyle(dateStyle);
            } else {
                followUpCell.setCellValue("-");
            }

            row.createCell(7).setCellValue(lead.getRemarks());
            // Email Status with color
            Cell emailCell = row.createCell(8);
            if (lead.getEmailSent()) {
                emailCell.setCellValue("SENT");
                emailCell.setCellStyle(greenStyle);
            } else {
                emailCell.setCellValue("PENDING");
                emailCell.setCellStyle(redStyle);
            }
        }

        /* ================= FINAL TOUCH ================= */
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        sheet.createFreezePane(0, 1); // freeze header row

        workbook.write(response.getOutputStream());
        workbook.close();
    }
}
