package com.example.crm.entity;

import com.example.crm.enumClass.CallStatus;
import com.example.crm.enumClass.LeadStage;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "leads")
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
    private String email;
    private String phone;

    @Enumerated(EnumType.STRING)
    private CallStatus callStatus;

    @Enumerated(EnumType.STRING)
    private LeadStage stage;

    private Boolean leadGenerated;
    private Boolean hotLead;
    private Boolean welcomeMessageSent;

    private LocalDateTime followUpDate;
    private LocalDateTime createdAt;

}

