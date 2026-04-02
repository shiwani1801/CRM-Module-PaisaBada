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
