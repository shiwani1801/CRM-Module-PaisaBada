package com.example.crm.entity;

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

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 15)
    private String phone;

    @Column(nullable = false)
    private String email;

    // CONNECTED, NOT_CONNECTED, NOT_RESPONDING
    private String callStatus;

    // true = Yes, false = No
    private Boolean leadGenerated;

    private Boolean welcomeSent;

    // NEW, CONTACTED, INTERESTED, CONVERTED, LOST
    private String stage;

    private Boolean hotLead;

    private LocalDateTime followUpTime;

    @Column(length = 500)
    private String remarks;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        stage = "NEW";
        callStatus = "NOT_CONNECTED";
        leadGenerated = false;
        welcomeSent = false;
        hotLead = false;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

