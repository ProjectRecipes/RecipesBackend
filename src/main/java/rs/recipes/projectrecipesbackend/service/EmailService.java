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

        SimpleMailMessage message = new SimpleMailMessage();
        if (!from.isBlank()) {
            message.setFrom(from);
        }
        message.setTo(to);
        message.setSubject("Activate your Recipes account");
        message.setText("Hi " + username + ",\n\n"
                + "Thank you for registering. Click the link below to activate your account:\n"
                + link + "\n\n"
                + "The link is valid for 24 hours.\n");

        try {
            mailSender.send(message);
            log.info("Activation email sent to {}", to);
        } catch (MailException e) {
            log.error("Could not send activation email to {}. Activation link: {}", to, link, e);
        }
    }
}