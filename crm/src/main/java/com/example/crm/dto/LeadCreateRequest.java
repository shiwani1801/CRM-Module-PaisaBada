package com.example.crm.dto;

import lombok.Data;

@Data
public class LeadCreateRequest {

    private String name;
    private String email;
    private String phone;
}