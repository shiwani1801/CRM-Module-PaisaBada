//package com.example.crm.dto;
//
//
//import com.example.crm.enumClass.LeadStage;
//import lombok.Data;
//
//import java.time.LocalDateTime;
//
//@Data
//public class CrmLeadDTO {
//
//    private Long id;
//    private String name;
//    private String phone;
//    private String email;
//    private LeadStage stage;
//    private String callStatus;
//    private LocalDateTime followUpDate;
//    private Boolean followUpDue;   // ✅ ADD THIS
//
//    private Boolean leadGenerated;   // ✅ ADD THIS
//    private Boolean emailSent;
//    private String remarks;
//
//}







package com.example.crm.dto;

import com.example.crm.enumClass.LeadStage;
import lombok.Data;

@Data
public class CrmLeadDTO {
    private String name;
    private String phone;
    private String email;
    private LeadStage stage;
}
