package com.example.crm.controller;

import com.example.crm.dto.InquiryRequest;
import com.example.crm.dto.TicketStatusHistory;
import com.example.crm.entity.Ticket;
import com.example.crm.exception.DuplicateTicketException;
import com.example.crm.repository.CrmSessionRepository;
import com.example.crm.repository.TicketRepository;
import com.example.crm.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


@RestController
    @RequestMapping("/api/ticket")
    @RequiredArgsConstructor
    public class TicketController {

        private final TicketService ticketService;
        private final CrmSessionRepository crmSessionRepository;
        private final TicketRepository ticketRepository;

        @PostMapping("/create")
        public ResponseEntity<?> create(@RequestBody InquiryRequest req) {
            try {
                return ResponseEntity.ok(ticketService.createAutoTicket(req));
            } catch (DuplicateTicketException e) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of(
                                "message", e.getMessage(),
                                "ticketNo", e.getTicketNo()
                        ));
            }
        }

    @GetMapping("/history")
    public List<Ticket> history(){

        return ticketService.getHistory();
    }

    @GetMapping("/{ticketNo}/tracking")
    public List<TicketStatusHistory> tracking(
            @PathVariable String ticketNo){

        return ticketService.getTracking(ticketNo);
    }


}
