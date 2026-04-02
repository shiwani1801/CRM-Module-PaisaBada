package com.example.crm.repository;

import com.example.crm.entity.CrmSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CrmSessionRepository extends JpaRepository<CrmSession,Long> {
    Optional<CrmSession> findTopByActiveTrueOrderByLoginTimeDesc();

}
