package com.example.crm.repository;

import com.example.crm.dto.TicketStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketStatusHistoryRepository
        extends JpaRepository<TicketStatusHistory, Long> {

    List<TicketStatusHistory> findByTicketNoOrderByUpdatedAtAsc(String ticketNo);

}
