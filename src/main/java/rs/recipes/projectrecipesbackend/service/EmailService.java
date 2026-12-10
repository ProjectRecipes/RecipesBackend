package rs.recipes.projectrecipesbackend.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Value("${spring.mail.username:}")
    private String from;

    @Async
    public void sendActivationEmail(String to, String username, String token) {
        String link = frontendUrl + "/activate?token=" + token;
        String text = "Hi " + username + ",\n\n"
                + "Thank you for registering. Click the link below to activate your account:\n"
                + link + "\n\n"
                + "The link is valid for 24 hours.\n";
        send(to, "Activate your Recipes account", text, link);
    }

    @Async
    public void sendPasswordResetEmail(String to, String username, String token) {
        String link = frontendUrl + "/reset-password?token=" + token;
        String text = "Hi " + username + ",\n\n"
                + "We received a request to reset your password. Click the link below to choose a new one:\n"
                + link + "\n\n"
                + "The link is valid for 1 hour. If you did not request this, you can ignore this email.\n";
        send(to, "Reset your Recipes password", text, link);
    }

    private void send(String to, String subject, String text, String link) {
        SimpleMailMessage message = new SimpleMailMessage();
        if (!from.isBlank()) {
            message.setFrom(from);
        }
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);

        try {
            mailSender.send(message);
            log.info("Email '{}' sent to {}", subject, to);
        } catch (MailException e) {
            log.error("Could not send email '{}' to {}. Link: {}", subject, to, link, e);
        }
    }
}