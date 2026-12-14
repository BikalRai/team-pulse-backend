package rai.nexus.team_pulse.modules.email.dto;

import org.springframework.util.Assert;

public record EmailMessage(
        String to,
        String subject,
        String htmlBody,
        String textBody
) {
    public EmailMessage {
        Assert.hasText(to, "Recipient is required");
        Assert.hasText(subject, "Subject is required");
        Assert.hasText(htmlBody, "HTML body is required");
        Assert.hasText(textBody, "Text body is required");
        if(subject.contains("\n") || subject.contains("\r")) {
            throw new IllegalArgumentException("Subject must not contain line breaks");
        }
    }
}
