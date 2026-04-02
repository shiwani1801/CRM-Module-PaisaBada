package com.example.crm.service;

import com.example.crm.dto.InquiryRequest;
import com.example.crm.dto.TicketStatusHistory;
import com.example.crm.entity.CrmSession;
import com.example.crm.entity.Ticket;
import com.example.crm.enumClass.TicketPriority;
import com.example.crm.enumClass.TicketStatus;
import com.example.crm.repository.CrmSessionRepository;
import com.example.crm.repository.TicketRepository;
import com.example.crm.repository.TicketStatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketService {
    private final TicketRepository ticketRepository;
    private final CrmSessionRepository crmSessionRepository;
    private final WelcomeEmailService welcomeEmailService;

    @Autowired
    private TicketStatusHistoryRepository historyRepository;


    private TicketPriority decidePriority(String inquiryType) {

        if (inquiryType == null || inquiryType.isBlank()) {
            return TicketPriority.LOW;
        }

        String normalized = inquiryType
                .trim()
                .toUpperCase()
                .replace("_", " ")
                .replace("-", " ");

        switch (normalized) {
            case "ACCIDENT CLAIM":
                return TicketPriority.CRITICAL;

            case "LOAN REJECTION":
                return TicketPriority.HIGH;

            case "EMI ISSUE":
                return TicketPriority.MEDIUM;

            default:
                return TicketPriority.LOW;
        }
    }



public Ticket createAutoTicket(InquiryRequest req) {

    Ticket ticket = new Ticket();

    ticket.setTicketNo(generateTicketNo());
    ticket.setUserName(req.getName());
    ticket.setEmail(req.getEmail());
    ticket.setPhone(req.getPhone());

    ticket.setProduct(req.getProduct());
    ticket.setInquiryType(req.getInquiryType());
    ticket.setDescription(req.getDescription());
    ticket.setStatus(TicketStatus.OPEN);
    ticket.setPriority(decidePriority(req.getInquiryType()));
    ticket.setCreatedAt(LocalDateTime.now());

    Ticket saved = ticketRepository.save(ticket);
    welcomeEmailService.sendTicketEmail(saved);

    // save history
    TicketStatusHistory history = new TicketStatusHistory();

    history.setTicketNo(saved.getTicketNo());
    history.setStatus(TicketStatus.OPEN);
    history.setUpdatedAt(LocalDateTime.now());

    historyRepository.save(history);

    return saved;
}

    public List<Ticket> getHistory() {

        CrmSession session =
                crmSessionRepository
                        .findTopByActiveTrueOrderByLoginTimeDesc()
                        .orElseThrow();

        return ticketRepository
                .findByEmailOrderByCreatedAtDesc(session.getEmail());
    }

    public List<TicketStatusHistory> getTracking(String ticketNo) {

        return historyRepository
                .findByTicketNoOrderByUpdatedAtAsc(ticketNo);
    }

    public List<Ticket> getTicketHistory(String email){
        return ticketRepository
                .findByEmailOrderByCreatedAtDesc(email);
    }

    public Ticket getTicketByTicketNo(String ticketNo){
        return ticketRepository
                .findByTicketNo(ticketNo)
                .orElseThrow();
    }

    private String generateTicketNo() {

        return "PB-TKT-" +
                UUID.randomUUID()
                        .toString()
                        .substring(0,8)
                        .toUpperCase();
    }


    public void updateStatus(Long id, TicketStatus status) {

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        ticket.setStatus(status);

        if (status == TicketStatus.IN_PROGRESS && ticket.getInProgressAt() == null) {
            ticket.setInProgressAt(LocalDateTime.now());
        }

        if (status == TicketStatus.LEAD_GENERATED && ticket.getLeadGeneratedAt() == null) {
            ticket.setLeadGeneratedAt(LocalDateTime.now());
        }

        if (status == TicketStatus.CLOSED && ticket.getClosedAt() == null) {
            ticket.setClosedAt(LocalDateTime.now());
        }

        ticketRepository.save(ticket);
    }

}
