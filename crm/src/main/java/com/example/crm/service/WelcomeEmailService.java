package com.example.crm.service;

import com.example.crm.entity.Ticket;
import jakarta.activation.DataSource;
import jakarta.activation.FileDataSource;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
//@EnableAsync
public class WelcomeEmailService {

    private final JavaMailSender mailSender;

@Async
public void sendWelcomeMail(String toEmail, String userName) {
    try {
        System.out.println("📧 Sending welcome email to: " + toEmail);

        MimeMessage message = mailSender.createMimeMessage();

        // true = multipart message
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setFrom("no-reply@paisabada.in");

        helper.setTo(toEmail);
        helper.setSubject("Thank You for Confirming Your Interest in Paisabada 🎉");

        String htmlContent =
                "Dear " + userName + ",<br><br>" +
                        "Thank you for speaking with our Relationship Manager and confirming your interest in <b>Paisabada</b>.<br><br>" +
                        "As discussed, we have successfully recorded your interest, and our team will now assist you in identifying the most suitable policy options based on your requirement and financial goals.<br><br>" +
                        "You may receive a follow-up call from our team within the next 24 hours to guide you through the available plans and answer any questions you may have. <br><br>" +
                        "At Paisabada, we are committed to providing transparent, unbiased, and customer-first assistance to ensure you make a well-informed decision.<br><br>" +
                        "If you need immediate assistance, you may reply to this email or write to support@paisabada.in or contact us directly.<br><br>" +
                        "To learn more about our services, please visit: <a href='http://www.paisabada.in/'>www.paisabada.in</a><br><br>" +
                        "We look forward to assisting you.<br><br>" +
                        "Warm regards,<br>" +
                        "<b>Paisabada Team</b><br>" +
                        "<img src='cid:logoImage' width='150' height='auto' style='margin-top:5px;' alt='Paisabada Logo' />";

        helper.setText(htmlContent, true);  // true = HTML

        // Set the path to your local logo image file here:
        String logoFilePath = "C:\\Users\\adity\\Downloads\\ap\\new\\Shiwani-Java\\CRM-Module-PaisaBada\\crm\\src\\main\\resources\\image\\paisabada-logo.png";

        DataSource logo = new FileDataSource(logoFilePath);

        // "logoImage" must match the cid in the <img src='cid:logoImage'>
        helper.addInline("logoImage", logo);

        mailSender.send(message);

        System.out.println("✅ Email sent successfully to: " + toEmail);

    } catch (Exception e) {
        System.err.println("❌ Failed to send email to " + toEmail);
        e.printStackTrace();
    }
}



    public void sendTicketEmail(Ticket ticket) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("no-reply@paisabada.in");
        message.setTo(ticket.getEmail());
        message.setSubject("Paisabada CRM | Ticket Created : " + ticket.getTicketNo());

        message.setText(
                "Dear " + ticket.getUserName() + ",\n\n" +
                        "Your inquiry has been successfully registered.\n\n" +
                        "📌 Ticket Number: " + ticket.getTicketNo() + "\n" +
                        "📦 Product: " + ticket.getProduct() + "\n" +
                        "📝 Inquiry Type: " + ticket.getInquiryType() + "\n" +
                        "🚦 Priority: " + ticket.getPriority() + "\n\n" +
                        "Our support team will contact you shortly.\n\n" +

                        "To learn more about our services, please visit: http://www.paisabada.in\n\n" +

                        "Regards,\n" +
                        "Paisabada CRM Team"


        );

        mailSender.send(message);
    }


    }
