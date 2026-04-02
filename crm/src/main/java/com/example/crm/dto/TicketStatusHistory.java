package com.example.crm.dto;

import com.example.crm.enumClass.TicketStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "ticket_status_history")
@Data
public class TicketStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ticketNo;

    @Enumerated(EnumType.STRING)
    private TicketStatus status;

    private LocalDateTime updatedAt;
}
