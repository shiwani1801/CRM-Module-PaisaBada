package com.example.crm.repository;

import com.example.crm.entity.Ticket;
import com.example.crm.enumClass.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket,Long> {

    List<Ticket> findByEmailOrderByCreatedAtDesc(String email);

    Optional<Ticket> findByTicketNo(String ticketNo);

     long countByStatus(TicketStatus ticketStatus);
    Page<Ticket> findByStatus(TicketStatus status, Pageable pageable);

    Page<Ticket> findByTicketNoContainingIgnoreCase(String ticketNo, Pageable pageable);

    Page<Ticket> findByUserNameContainingIgnoreCase(String userName, Pageable pageable);

    Page<Ticket> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);
}
