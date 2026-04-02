package com.example.crm.entity;

import com.example.crm.enumClass.TicketPriority;
import com.example.crm.enumClass.TicketStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "crm_tickets")
@Data
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ticket_no", unique = true, nullable = false, updatable = false)
    private  String ticketNo;

    private String userName;
    private  String email;
    private  String phone;

    private  String product;
    private  String inquiryType;
    private  String description;

    @Enumerated(EnumType.STRING)
    private TicketStatus status;

    @Enumerated(EnumType.STRING)
    private TicketPriority priority;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private LocalDateTime inProgressAt;
    private LocalDateTime leadGeneratedAt;
    private LocalDateTime closedAt;

    @Column(columnDefinition = "TEXT")
    private String cause;

    @Column(columnDefinition = "TEXT")
    private String resolution;
    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;
    private String resolvedBy;


    //auto time create
    @PrePersist
    public void onCreate(){
        this.createdAt=LocalDateTime.now();
        this.updatedAt=LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate(){
        this.updatedAt=LocalDateTime.now();
    }


}
