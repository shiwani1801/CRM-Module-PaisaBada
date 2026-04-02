package com.example.crm.dto;

import lombok.Data;

@Data
public class InquiryRequest {

    private String name;
    private  String email;
    private  String phone;

    private  String product;
    private  String inquiryType;
    private  String description;
}
