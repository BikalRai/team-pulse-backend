package rai.nexus.team_pulse.modules.email.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.validation.constraints.Email;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import rai.nexus.team_pulse.common.config.exception.EmailDeliveryException;
import rai.nexus.team_pulse.modules.email.dto.EmailMessage;
import rai.nexus.team_pulse.modules.email.properties.MailProperties;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Slf4j
@RequiredArgsConstructor
@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final MailProperties mailProperties;


    @Async("emailExecutor")
    public void sendEmail(EmailMessage message) {
        try {
            MimeMessage mime = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mime, true, StandardCharsets.UTF_8.name());
            helper.setFrom(mailProperties.from(), mailProperties.fromName());
            helper.setTo(message.to());
            helper.setSubject(message.subject());
            helper.setText(message.textBody(), message.htmlBody());
            mailSender.send(mime);

            log.info("Email sent: subject='{}'", message.subject());
            log.debug("Email recipient: {}", message.to());
        } catch (MessagingException | IOException | MailException ex) {
            throw new EmailDeliveryException("Email delivery failed", ex);
        }
    }
}
