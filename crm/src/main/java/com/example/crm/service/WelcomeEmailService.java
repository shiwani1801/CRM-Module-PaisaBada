package com.example.crm.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

//@Service
//@RequiredArgsConstructor
//public class WelcomeEmailService {
//
//    private final JavaMailSender mailSender;
//
//    public void sendWelcomeMail(String toEmail, String userName) {
//        SimpleMailMessage message = new SimpleMailMessage();
//        message.setTo(toEmail);
//        message.setSubject("Thank You for Confirming Your Interest in Paisabada 🎉");
//
//        message.setText(
//                "Hi " + userName + ",\n\n" +
//                        "Thank you for speaking with our team and confirming your interest in Paisabada.\n\n" +
//                        "As discussed during the call, your interest in our product has been successfully recorded. " +
//                        "Our telecalling expert has guided you through the details, and we’re excited to move forward with you.\n\n" +
//                        "Our team will now proceed with the next steps and will stay in touch to ensure a smooth and hassle-free experience. " +
//                        "Please be assured that we’re committed to providing the best solutions tailored to your financial needs.\n\n" +
//                        "If you have any further questions or need assistance at any point, feel free to reach out—we’re always here to help.\n\n" +
//                        "Warm regards,\n" +
//                        "Paisabada Team\n" +
//                        "Your trusted partner in smart financial decisions"
//        );
//
//
//        mailSender.send(message);
//    }
//
//}
//
//




@Service
@RequiredArgsConstructor
@EnableAsync
public class WelcomeEmailService {

    private final JavaMailSender mailSender;

    @Async
    public void sendWelcomeMail(String toEmail, String userName) {
        try {
            System.out.println("📧 Sending welcome email to: " + toEmail);

            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Thank You for Confirming Your Interest in Paisabada 🎉");
            message.setText(
                    "Hi " + userName + ",\n\n" +
                            "Thank you for speaking with our team and confirming your interest in Paisabada.\n\n" +
                            "Your interest has been successfully recorded. Our telecalling expert will guide you through next steps.\n\n" +
                            "Warm regards,\n" +
                            "Paisabada Team"
            );

            mailSender.send(message);
            System.out.println("✅ Email sent successfully to: " + toEmail);

        } catch (Exception e) {
            System.err.println("❌ Failed to send email to " + toEmail);
            e.printStackTrace();
        }
    }
}
