package com.acme.veranstalter.service;
import com.acme.veranstalter.entity.Veranstalter;
import com.acme.veranstalter.mail.MailService;
import com.acme.veranstalter.repository.VeranstalterRepository;
import java.util.Objects;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/// Anwendungslogik für Veranstalter auch mit Bean Validation.
/// [Klassendiagramm](../../../../../asciidoc/VeranstalterWriteService.svg)
// Maven: ![Klassendiagramm](../../../../../../generated-docs/VeranstalterWriteService.svg)
@Service
@Transactional(readOnly = true)
public class VeranstalterWriteService {
    private static final Logger LOGGER = LoggerFactory.getLogger(VeranstalterWriteService.class);

    private final VeranstalterRepository repo;
    private final MailService mailService;

    /// Konstruktor mit `package private` für _Constructor Injection_ bei _Spring_.
    ///
    /// @param repo Injiziertes Repository für _Spring Data_.
    /// @param mailService Injiziertes Objekt für Mailing.
    VeranstalterWriteService(final VeranstalterRepository repo, final MailService mailService) {
        this.repo = repo;
        this.mailService = mailService;
    }

    /// Einen neuen Veranstalter anlegen.
    ///
    /// @param veranstalter Das Objekt des neu anzulegenden Veranstalters.
    /// @return Der neu angelegte Veranstalter mit generierter ID
    /// @throws EmailExistsException Es gibt bereits einen Veranstalter mit der E-Mail-Adresse.
    // https://docs.spring.io/spring-data/jpa/docs/current/reference/html/#transactions
    @Transactional
    @SuppressWarnings("TrailingComment")
    public Veranstalter create(final Veranstalter veranstalter) {
        LOGGER.debug("create: veranstalter={}", veranstalter);
        LOGGER.debug("create: standort={}", veranstalter.getStandort());
        LOGGER.debug("create: teilnehmer={}", veranstalter.getTeilnehmer());

        if (repo.existsByEmail(veranstalter.getEmail())) {
            throw new EmailExistsException(veranstalter.getEmail());
        }


        final var veranstalterDB = repo.save(veranstalter);

        LOGGER.trace("create: Thread-ID={}", Thread.currentThread().threadId());
        mailService.send(veranstalterDB);

        LOGGER.debug("create: veranstalterDB={}", veranstalterDB);
        return veranstalterDB;
    }

    /// Einen vorhandenen Veranstalter aktualisieren.
    ///
    /// @param veranstalter Das Objekt mit den neuen Daten (ohne ID)
    /// @param id ID des zu aktualisierenden Veranstalters
    /// @param version Die erforderliche Version
    /// @return Aktualisierter Veranstalter mit erhöhter Versionsnummer
    /// @throws NotFoundException Kein Veranstalter zur ID vorhanden.
    /// @throws VersionOutdatedException Die Versionsnummer ist veraltet und nicht aktuell.
    /// @throws EmailExistsException Es gibt bereits einen Veranstalter mit der E-Mail-Adresse.
    @Transactional
    public Veranstalter update(final Veranstalter veranstalter, final UUID id, final int version) {
        LOGGER.debug("update: veranstalter={}", veranstalter);
        LOGGER.debug("update: id={}, version={}", id, version);

        var veranstalterDb = repo
            .findById(id)
            .orElseThrow(() -> new NotFoundException(id));
        LOGGER.trace("update: version={}, veranstalterDb={}", version, veranstalterDb);
        if (version != veranstalterDb.getVersion()) {
            throw new VersionOutdatedException(version);
        }

        final var email = veranstalter.getEmail();
        // Ist die neue E-Mail bei einem///ANDEREN* Veranstalter vorhanden?
        if (!Objects.equals(email, veranstalterDb.getEmail()) && repo.existsByEmail(email)) {
            LOGGER.debug("update: email {} existiert", email);
            throw new EmailExistsException(email);
        }
        LOGGER.trace("update: Kein Konflikt mit der E-Mail-Adresse");

        // Zu überschreibende Werte übernehmen
        veranstalterDb.set(veranstalter);
        veranstalterDb = repo.save(veranstalterDb);

        LOGGER.debug("update: {}", veranstalterDb);
        return veranstalterDb;
    }

    /// Einen Veranstalter löschen.
    ///
    /// @param id Die ID des zu löschenden Veranstalters.
    @Transactional
    public void deleteById(final UUID id) {
        LOGGER.debug("deleteById: id={}", id);
        final var veranstalter = repo.findById(id).orElse(null);
        if (veranstalter == null) {
            LOGGER.debug("deleteById: id={} nicht vorhanden", id);
            return;
        }
        repo.delete(veranstalter);
    }
}
