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

    private Boolean applicationSubmitted = false;



}

