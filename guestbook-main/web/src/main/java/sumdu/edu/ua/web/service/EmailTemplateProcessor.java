package sumdu.edu.ua.web.service;

import freemarker.template.Template;
import freemarker.template.TemplateException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Map;

@Component
public class EmailTemplateProcessor {
    private static final Logger log = LoggerFactory.getLogger(EmailTemplateProcessor.class);
    private final freemarker.template.Configuration freemarkerConfiguration;

    public EmailTemplateProcessor(
            @Qualifier("emailFreemarkerConfiguration")
            freemarker.template.Configuration freemarkerConfiguration
    ) {
        this.freemarkerConfiguration = freemarkerConfiguration;
    }

    public String processTemplate(String templateName, Map<String, Object> model) {
        try (StringWriter writer = new StringWriter()) {
            Template template = freemarkerConfiguration.getTemplate(templateName);
            template.process(model, writer);
            return writer.toString();
        } catch (IOException | TemplateException e) {
            log.error("Failed to process email template: {}", templateName, e);
            throw new IllegalStateException("Failed to process email template: " + templateName, e);
        }
    }
}
