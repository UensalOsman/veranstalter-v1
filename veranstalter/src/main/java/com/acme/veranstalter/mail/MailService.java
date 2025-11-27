package com.acme.veranstalter.mail;

import com.acme.veranstalter.entity.Veranstalter;
import jakarta.mail.internet.InternetAddress;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import static jakarta.mail.Message.RecipientType.TO;
import static org.springframework.http.HttpHeaders.CONTENT_TYPE;
import static org.springframework.http.MediaType.TEXT_HTML_VALUE;

/// Mail-Client.

@Service
@SuppressWarnings("ClassNamePrefixedWithPackageName")
public class MailService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MailService.class);

    /// Objekt für _Jakarta Mail_, um E-Mails zu verschicken
    private final JavaMailSender mailSender;

    /// Injizierte Properties für _Spring Mail_.
    private final MailProps mailProps;

    /// Mailserver
    @Value("${spring.mail.host}")
    @SuppressWarnings("NullAway.Init")
    private String mailhost;

    /// Konstruktor mit `package private` für _Constructor Injection_ bei _Spring_.
    ///
    /// @param mailSender Injiziertes Objekt für _Spring Mail_.
    /// @param mailProps Injiziertes Property-Objekt für _Spring Mail_.
    MailService(final JavaMailSender mailSender, final MailProps mailProps) {
        this.mailSender = mailSender;
        this.mailProps = mailProps;
    }

    /// E-Mail senden, dass es einen neuen Veranstalter gibt.
    ///
    /// @param neuerVeranstalter Das Objekt des neuen Veranstalters.
    @Async
    public void send(final Veranstalter neuerVeranstalter) {
        @SuppressWarnings("LambdaBodyLength")
        final MimeMessagePreparator preparator = mimeMessage -> {
            final var from = new InternetAddress(mailProps.from());
            mimeMessage.setFrom(from);
            final var to = new InternetAddress(mailProps.sales());
            mimeMessage.setRecipient(TO, to);
            mimeMessage.setSubject("Neuer Veranstalter " + neuerVeranstalter.getId());
            final var body = "<strong>Neuer Veranstalter:</strong> <em>" + neuerVeranstalter.getName() + "</em>";
            mimeMessage.setText(body);
            mimeMessage.setHeader(CONTENT_TYPE, TEXT_HTML_VALUE);

            LOGGER.trace("send: Thread-ID={}, mailhost={}, from={}, to={}, body={}", Thread.currentThread().threadId(),
                mailhost, from, to, body);
        };

        try {
            mailSender.send(preparator);
        } catch (MailSendException | MailAuthenticationException _) {
            // TODO Wiederholung, um die Email zu senden
            LOGGER.warn("Email nicht gesendet: Ist der Mailserver {} erreichbar?", mailhost);
        }
    }
}
