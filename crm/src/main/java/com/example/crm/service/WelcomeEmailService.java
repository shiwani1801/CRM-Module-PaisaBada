package com.example.crm.service;

import com.example.crm.entity.Lead;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

//@Service
//@RequiredArgsConstructor
//public class WelcomeEmailService  {
//
//
//    private final JavaMailSender mailSender;
//
//    public void sendWelcomeMail(String toEmail, String userName) {
//
//        SimpleMailMessage message = new SimpleMailMessage();
//        message.setTo(toEmail);
//        message.setSubject("Welcome to Paisabada 🎉");
//        message.setText(
//                "Hi " + userName + ",\n\n" +
//                        "Welcome to Paisabada!\n" +
//                        "Our team will contact you shortly.\n\n" +
//                        "Regards,\nPaisabada Team"
//        );
//
//        mailSender.send(message);
//    }
//
//}






@Service
@RequiredArgsConstructor
public class WelcomeEmailService {

    private final JavaMailSender mailSender;

    public void sendWelcomeMail(String toEmail, String userName) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Thank You for Confirming Your Interest in Paisabada 🎉");

        message.setText(
                "Hi " + userName + ",\n\n" +
                        "Thank you for speaking with our team and confirming your interest in Paisabada.\n\n" +
                        "As discussed during the call, your interest in our product has been successfully recorded. " +
                        "Our telecalling expert has guided you through the details, and we’re excited to move forward with you.\n\n" +
                        "Our team will now proceed with the next steps and will stay in touch to ensure a smooth and hassle-free experience. " +
                        "Please be assured that we’re committed to providing the best solutions tailored to your financial needs.\n\n" +
                        "If you have any further questions or need assistance at any point, feel free to reach out—we’re always here to help.\n\n" +
                        "Warm regards,\n" +
                        "Paisabada Team\n" +
                        "Your trusted partner in smart financial decisions"
        );



        mailSender.send(message);
    }

//    after ineraction

//    free text
    //product dropdown
//    xl download button
    //no conacted top
    //followup
}


