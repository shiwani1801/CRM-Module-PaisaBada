package com.example.crm.controller;

import com.example.crm.entity.Ticket;
import com.example.crm.enumClass.TicketStatus;
import com.example.crm.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/crm/tickets")
@RequiredArgsConstructor
public class CrmTicketController {

    private final TicketRepository ticketRepository;

@PostMapping("/update")
@ResponseBody
public Map<String, Object> updateTicket(
        @RequestParam Long id,
        @RequestParam String status,
        @RequestParam(required = false) String cause,
        @RequestParam(required = false) String resolution,
        @RequestParam(required = false) String resolvedAt,
        @RequestParam(required = false) String resolvedBy) {

    Map<String, Object> response = new HashMap<>();

    try {

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        TicketStatus newStatus = TicketStatus.valueOf(status);

        // Prevent closing without resolution
        if (newStatus == TicketStatus.CLOSED &&
                (resolution == null || resolution.trim().isEmpty())) {

            response.put("success", false);
            response.put("message", "Resolution required before closing.");
            return response;
        }

        ticket.setStatus(newStatus);
        ticket.setCause(cause);
        ticket.setResolution(resolution);
        ticket.setResolvedBy(resolvedBy);

        LocalDateTime now = LocalDateTime.now();

//        // Update timeline timestamps
//        if (newStatus == TicketStatus.IN_PROGRESS && ticket.getInProgressAt() == null) {
//            ticket.setInProgressAt(now);
//        }
//
//        if (newStatus == TicketStatus.LEAD_GENERATED && ticket.getLeadGeneratedAt() == null) {
//            ticket.setLeadGeneratedAt(now);
//        }
//
//        if (newStatus == TicketStatus.CLOSED && ticket.getClosedAt() == null) {
//            ticket.setClosedAt(now);
//        }


        if (newStatus == TicketStatus.IN_PROGRESS) {
            ticket.setInProgressAt(now);
        }

        if (newStatus == TicketStatus.LEAD_GENERATED) {
            ticket.setLeadGeneratedAt(now);
        }

        if (newStatus == TicketStatus.CLOSED) {
            ticket.setClosedAt(now);
        }
        // resolvedAt logic
        if (newStatus == TicketStatus.CLOSED) {

            if (resolvedAt != null && !resolvedAt.isEmpty()) {

                DateTimeFormatter formatter =
                        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

                ticket.setResolvedAt(LocalDateTime.parse(resolvedAt, formatter));

            } else if (ticket.getResolvedAt() == null) {

                ticket.setResolvedAt(LocalDateTime.now());
            }
        }

        ticketRepository.save(ticket);

        response.put("success", true);
        response.put("message", "Ticket updated successfully!");

    } catch (Exception e) {

        response.put("success", false);
        response.put("message", "Error: " + e.getMessage());
    }

    return response;
}


    @GetMapping
    public String viewTickets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) String view,
            @RequestParam(required = false) String ticketNo,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String date,
            Model model) {

        int pageSize = 5;
        Pageable pageable = PageRequest.of(page, pageSize,
                Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<Ticket> ticketPage;

        boolean isSearching = false;

        // ================= SEARCH LOGIC =================
        if (ticketNo != null && !ticketNo.isEmpty()) {

            ticketPage = ticketRepository
                    .findByTicketNoContainingIgnoreCase(ticketNo, pageable);
            isSearching = true;

        } else if (userName != null && !userName.isEmpty()) {

            ticketPage = ticketRepository
                    .findByUserNameContainingIgnoreCase(userName, pageable);
            isSearching = true;

        } else if (date != null && !date.isEmpty()) {

            LocalDateTime start =
                    LocalDateTime.parse(date + "T00:00:00");
            LocalDateTime end =
                    LocalDateTime.parse(date + "T23:59:59");

            ticketPage = ticketRepository
                    .findByCreatedAtBetween(start, end, pageable);
            isSearching = true;

        }
        // ================= FILTER VIEW =================
        else if ("resolved".equals(view)) {

            ticketPage = ticketRepository
                    .findByStatus(TicketStatus.CLOSED, pageable);

        } else if ("pending".equals(view)) {

            ticketPage = ticketRepository
                    .findByStatus(TicketStatus.OPEN, pageable);

        } else {

            ticketPage = ticketRepository.findAll(pageable);
        }

        model.addAttribute("tickets", ticketPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", ticketPage.getTotalPages());
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("view", view);

        model.addAttribute("isSearching", isSearching);

        model.addAttribute("allCount", ticketRepository.count());
        model.addAttribute("pendingCount",
                ticketRepository.countByStatus(TicketStatus.OPEN));
        model.addAttribute("resolvedCount",
                ticketRepository.countByStatus(TicketStatus.CLOSED));

        return "crm-tickets";
    }
}