//package com.example.crm.entity;
//
//import com.example.crm.enumClass.CallStatus;
//import com.example.crm.enumClass.LeadStage;
//import jakarta.persistence.*;
//import lombok.*;
//
//import java.time.LocalDateTime;
//
//@Entity
//@Table(name = "crm_leads")
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
//public class Lead {
//
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    private String name;
//    @Column(unique = true)
//    private String email;
//    @Column(unique = true)
//    private String phone;
//
//    @Enumerated(EnumType.STRING)
//    private CallStatus callStatus;
//
//    @Enumerated(EnumType.STRING)
//    private LeadStage stage;
//
////    private Boolean leadGenerated;
////    private Boolean hotLead;
////    private Boolean welcomeMessageSent;
//
//    private LocalDateTime followUpDate;
//    private LocalDateTime createdAt;
//    @Column(name = "email_sent")
//    private Boolean emailSent = false;
//
////    private Boolean followUpDue = false;
//    @Column(length = 500)
//    private String remarks;
//    private Boolean leadGenerated = false;
//    private Boolean hotLead = false;
//    private Boolean welcomeMessageSent = false;
////    private Boolean emailSent = false;
//
//    @Column(name = "follow_up_due")
//    private Boolean followUpDue;
//
//
//
//}
//









package com.example.crm.entity;

import com.example.crm.enumClass.CallStatus;
import com.example.crm.enumClass.LeadStage;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "crm_leads")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lead {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true)
    private String phone;

    @Column(unique = true)
    private String email;

    @Enumerated(EnumType.STRING)
    private CallStatus callStatus;

    @Enumerated(EnumType.STRING)
    private LeadStage stage;

    private Boolean leadGenerated = false;
    private Boolean hotLead = false;
    private Boolean welcomeMessageSent = false;

    @Column(name = "email_sent")
    private Boolean emailSent = false;

    private LocalDateTime followUpDate;

    @Column(name = "follow_up_due")
    private Boolean followUpDue = false;

    private LocalDateTime createdAt;

    @Column(length = 500)
    private String remarks;
}

