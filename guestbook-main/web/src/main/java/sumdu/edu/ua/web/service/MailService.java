package sumdu.edu.ua.web.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import sumdu.edu.ua.core.domain.Book;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
public class MailService {
    private static final Logger log = LoggerFactory.getLogger(MailService.class);
    private final JavaMailSender mailSender;
    private final EmailTemplateProcessor templateProcessor;
    private final String adminEmail;
    private final String fromEmail;
    private final String mailHost;
    private final int mailPort;
    private final String mailUsername;
    private final boolean mailEnabled;

    public MailService(
            JavaMailSender mailSender,
            EmailTemplateProcessor templateProcessor,
            @Value("${app.mail.admin}") String adminEmail,
            @Value("${app.mail.from:noreply@bookapp.local}") String fromEmail,
            @Value("${spring.mail.host}") String mailHost,
            @Value("${spring.mail.port}") int mailPort,
            @Value("${spring.mail.username}") String mailUsername,
            @Value("${app.mail.enabled:true}") boolean mailEnabled
    ) {
        this.mailSender = mailSender;
        this.templateProcessor = templateProcessor;
        this.adminEmail = adminEmail;
        this.fromEmail = fromEmail;
        this.mailHost = mailHost;
        this.mailPort = mailPort;
        this.mailUsername = mailUsername;
        this.mailEnabled = mailEnabled;
    }

    public boolean sendNewBookEmail(Book book) {
        if (!mailEnabled) {
            log.info("Mail disabled (app.mail.enabled=false), skipping email for book id={}", book.getId());
            return false;
        }
        log.info("Preparing email for new book: id={}, title='{}'", book.getId(), book.getTitle());
        log.info("Mail config: host={}, port={}, username={}", mailHost, mailPort, mailUsername);
        LocalDateTime added = LocalDateTime.now();
        String addedFormatted = added.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
        Map<String, Object> model = new HashMap<>();
        model.put("title", book.getTitle());
        model.put("author", book.getAuthor());
        model.put("year", book.getPubYear());
        model.put("added", addedFormatted);
        model.put("id", book.getId());

        String html = templateProcessor.processTemplate("new_book.ftl", model);
        String subject = "New book added: " + book.getTitle();

        MimeMessage message = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(
                    message,
                    MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                    StandardCharsets.UTF_8.name()
            );
            helper.setTo(adminEmail);
            helper.setFrom(fromEmail);
            helper.setSubject(subject);
            helper.setText(html, true);

            mailSender.send(message);
            log.info("New book email sent to {} for book id={}", adminEmail, book.getId());
            return true;
        } catch (MailAuthenticationException e) {
            log.warn("Mail auth failed for user {}: {}", mailUsername, e.getMessage());
        } catch (MessagingException | MailException e) {
            log.warn("Failed to send new book email to {} for book id={}: {}", adminEmail, book.getId(), e.getMessage());
        }
        return false;
    }
}
