package com.example.crm.controller;

import com.example.crm.dto.InquiryRequest;
import com.example.crm.entity.Ticket;
import com.example.crm.exception.DuplicateTicketException;
import com.example.crm.repository.CrmSessionRepository;
import com.example.crm.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/inquiry")
@RequiredArgsConstructor
public class InquiryController {

    private  final TicketService ticketService;

    private final CrmSessionRepository crmSessionRepository;


    @GetMapping("/form")
    public String showForm(
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String phone,
            Model model) {

        System.out.println("EMAIL FROM URL: " + email);
        System.out.println("name FROM URL: " + name);
        System.out.println("phone FROM URL: " + phone);

        model.addAttribute("email", email);
        model.addAttribute("userName", name);
        model.addAttribute("phone", phone);

        if(email != null){
            List<Ticket> history = ticketService.getTicketHistory(email);
            model.addAttribute("history", history);
        }

        return "inquiry-form";
    }


//    @PostMapping("/submit")
//    public String submitInquiry(
//            InquiryRequest request,
//            RedirectAttributes redirectAttributes
//    ) {
//
//        try {
//
//            Ticket ticket = ticketService.createAutoTicket(request);
//
//            redirectAttributes.addFlashAttribute(
//                    "success", true);
//
//            redirectAttributes.addFlashAttribute(
//                    "ticketNumber",
//                    ticket.getTicketNo()
//            );
//
//        }
//        catch (DuplicateTicketException ex) {
//
//            redirectAttributes.addFlashAttribute(
//                    "error", true);
//
//            redirectAttributes.addFlashAttribute(
//                    "existingTicket",
//                    ex.getTicketNo()
//            );
//        }
//
//        return "redirect:/inquiry/form?email=" + request.getEmail()
//                + "&name=" + request.getName()
//                + "&phone=" + request.getPhone();
//    }



    @PostMapping("/submit")
    public String submitInquiry(
            InquiryRequest request,
            RedirectAttributes redirectAttributes
    ) {

        try {

            System.out.println("REQUEST: " + request);

            if (request.getEmail() == null || request.getEmail().isEmpty()) {
                throw new RuntimeException("Email is missing");
            }

            Ticket ticket = ticketService.createAutoTicket(request);

            redirectAttributes.addFlashAttribute("success", true);
            redirectAttributes.addFlashAttribute("ticketNumber", ticket.getTicketNo());

        }
        catch (DuplicateTicketException ex) {

            redirectAttributes.addFlashAttribute("error", true);
            redirectAttributes.addFlashAttribute("existingTicket", ex.getTicketNo());
        }
        catch (Exception ex) {

            ex.printStackTrace();

            redirectAttributes.addFlashAttribute("error", true);
        }

        return "redirect:/inquiry/form?email=" + request.getEmail()
                + "&name=" + request.getName()
                + "&phone=" + request.getPhone();
    }

    /**
     * Ticket Tracking Page
     */
    @GetMapping("/track")
    public String trackTicket(
            @RequestParam String ticketNo,
            Model model
    ) {

        Ticket ticket =
                ticketService.getTicketByTicketNo(ticketNo);

        model.addAttribute("ticket", ticket);

        return "ticket-tracking";
    }



}
