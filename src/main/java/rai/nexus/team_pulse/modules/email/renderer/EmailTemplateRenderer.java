package rai.nexus.team_pulse.modules.email.renderer;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Locale;
import java.util.Map;

@RequiredArgsConstructor
@Component
public class EmailTemplateRenderer {

    private final TemplateEngine templateEngine;

    public String renderEmailTemplate( String emailTemplate, Map<String, Object> variables ) {
        Context context = new Context(Locale.ENGLISH, variables);
        return templateEngine.process(emailTemplate, context);
    }
}
