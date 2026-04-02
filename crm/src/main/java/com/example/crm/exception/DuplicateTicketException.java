package com.example.crm.exception;

public class DuplicateTicketException extends RuntimeException{

private String ticketNo;

    public DuplicateTicketException(String message, String ticketNo) {
        super(message);
        this.ticketNo = ticketNo;
    }

    public String getTicketNo() {
        return ticketNo;
    }
}
