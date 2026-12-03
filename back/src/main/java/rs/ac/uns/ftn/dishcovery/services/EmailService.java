package rs.ac.uns.ftn.dishcovery.services;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Value("${app.mail.from}")
    private String from;

    @Async
    public void sendVerificationEmail(String to, String rawToken) {
        String link = frontendUrl + "/auth/verify-email?token=" + rawToken;
        send(to, "Confirm your email address",
                "Welcome to Dishcovery!\n\nClick the link below to confirm your account:\n" + link
                        + "\n\nThis link is valid for 24 hours.");
    }

    @Async
    public void sendPasswordResetEmail(String to, String rawToken) {
        String link = frontendUrl + "/auth/reset-password?token=" + rawToken;
        send(to, "Reset your password",
                "Click the link below to choose a new password:\n" + link
                        + "\n\nThis link is valid for 30 minutes. "
                        + "If you didn't request a password reset, you can ignore this email.");
    }

    private void send(String to, String subject, String text) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(from);
        msg.setTo(to);
        msg.setSubject(subject);
        msg.setText(text);
        mailSender.send(msg);
    }
}