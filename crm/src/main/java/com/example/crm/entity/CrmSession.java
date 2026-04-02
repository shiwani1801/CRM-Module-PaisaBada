package com.example.crm.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "crm_session")
@Data
public class CrmSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userName;
    private String phone;
    private String email;

    private boolean active;

    private LocalDateTime loginTime;

}
