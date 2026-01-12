package com.example.crm.service;

import com.example.crm.entity.Lead;
import org.springframework.stereotype.Service;

@Service
public class WelcomeMessageServiceImpl implements WelcomeMessageService {

    public void sendWelcomeMessage(Lead lead) {

        // EMAIL (basic example)
        System.out.println("Sending Welcome Email to: " + lead.getEmail());

        // WHATSAPP (example message)
        String message = "Hi " + lead.getName() +
                ", based on your profile, these 3 term plans fit you best. " +
                "Our advisor will contact you shortly. - Paisabada";

        System.out.println("WhatsApp Message: " + message);


    }
}
