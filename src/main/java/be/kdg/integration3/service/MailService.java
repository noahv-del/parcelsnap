package be.kdg.integration3.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class MailService {
    private final JavaMailSender mailSender;

    public MailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendEmail(String to, String subject, String body) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();

        System.out.println("email: " + to);
        System.out.println("subject: " + subject);
        System.out.println("body: " + body);

        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        // Set sender, recipient, subject, and body
    helper.setFrom("ParcelSnap - Notifications");
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(body);

        mailSender.send(message);
    }
}
