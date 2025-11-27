package com.acme.veranstalter.service;

import com.acme.veranstalter.entity.Veranstalter;
import com.acme.veranstalter.repository.SpecificationBuilder;
import com.acme.veranstalter.repository.VeranstalterRepository;
import com.acme.veranstalter.security.RolleType;
import io.micrometer.observation.annotation.Observed;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static com.acme.veranstalter.security.RolleType.ADMIN;

/// Anwendungslogik für Veranstalter.
/// ![Klassendiagramm](../../../../../asciidoc/VeranstalterReadService.svg)
/// Schreiboperationen werden mit Transaktionen durchgeführt und Lese-Operationen mit Readonly-Transaktionen:
/// [siehe Dokumentation](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/#transactions)
// Maven: ![Klassendiagramm](../../../../../../generated-docs/VeranstalterReadService.svg)
// https://docs.spring.io/spring-data/jpa/docs/current/reference/html/#transactions
@Service
@Transactional(readOnly = true)
public class VeranstalterReadService {
    private static final String EMAIL_SUCHFELD = "email";
    private static final String NACHNAME_SUCHFELD = "nachname";
    private static final Logger LOGGER = LoggerFactory.getLogger(VeranstalterReadService.class);

    private final VeranstalterRepository repo;
    private final SpecificationBuilder specificationBuilder;

    /// Konstruktor mit `package private` für _Constructor Injection_ bei _Spring_.
    ///
    /// @param repo Injiziertes Repository für _Spring Data_.
    /// @param specificationBuilder Builder-Pattern für _Specification_s bei _Spring Data_.
    VeranstalterReadService(final VeranstalterRepository repo, final SpecificationBuilder specificationBuilder) {
        this.repo = repo;
        this.specificationBuilder = specificationBuilder;
    }

    /// Einen Veranstalter anhand seiner ID suchen.
    ///
    /// @param id Die Id des gesuchten Veranstalters
    /// @param fetchTeilnehmer true, falls die Teilnehmer mitgeladen werden sollen (analog zu Rechnungen)
    /// @return Der gefundene Veranstalter
    /// @throws NotFoundException Falls kein Veranstalter gefunden wurde
    @Observed(name = "find-by-id")
    public @NonNull Veranstalter findById(
        final UUID id,
        final String username,
        final Collection<RolleType> rollen,
        final boolean fetchTeilnehmer) {

        LOGGER.debug("findById: id={}", id);

        final var veranstalter = fetchTeilnehmer ? repo.findByIdFetchTeilnehmer(id) : repo.findById(id).orElse(null);
        LOGGER.trace("findById: veranstalter={}", veranstalter);

        // beide obigen find()-Methoden liefern ein Optional
        if (veranstalter != null && veranstalter.getUsername().contentEquals(username)) {
            // eigene Veranstalterdaten
            return veranstalter;
        }

        if (!rollen.contains(ADMIN)) {
            // nicht admin, aber keine eigenen (oder keine) Kundendaten
            throw new AuthorizationDeniedException(rollen.toString());
        }


        if (veranstalter == null) {
            throw new NotFoundException(id);
        }
        LOGGER.debug("findById: veranstalter={}, teilnehmer={}", veranstalter,
            fetchTeilnehmer ? veranstalter.getTeilnehmer() : "N/A");
        return veranstalter;
    }

    /// Veranstalter anhand von Suchkriterien als Collection suchen.
    ///
    /// @param suchkriterien Die Suchkriterien.
    /// @param pageable Seitennummerierung mit Spring Data.
    /// @return Die gefundenen Veranstalter oder eine leere Liste.
    /// @throws NotFoundException Falls keine Veranstalter gefunden wurden.
    @SuppressWarnings({"ReturnCount", "PMD.AvoidLiteralsInIfCondition", "PMD.CyclomaticComplexity"})
    public  @NonNull Page<Veranstalter> find(
        @NonNull final Map<String, List<String>> suchkriterien,
        final Pageable pageable) {
        LOGGER.debug("find: suchkriterien={}, pageable={}", suchkriterien, pageable);

        if (suchkriterien.isEmpty()) {
            return repo.findAll(pageable);
        }

        // vordefinierte Queries für "E-Mail" und "name"
        if (suchkriterien.size() == 1) {
            final var emails = suchkriterien.get("EMAIL_SUCHFELD");
            if (emails != null && emails.size() == 1) {
                return findByEmail(emails.getFirst(), suchkriterien);
            }

            final var namen = suchkriterien.get("NAME_SUCHFELD");
            if (namen != null && namen.size() == 1) {
                return findByName(namen.getFirst(), suchkriterien, pageable);
            }
        }

        final var specification = specificationBuilder.build(suchkriterien);
        if (specification == null) {
            throw new NotFoundException(suchkriterien);
        }
        final var veranstalterPage = repo.findAll(specification, pageable);
        if (veranstalterPage.isEmpty()) {
            throw new NotFoundException(suchkriterien);
        }
        LOGGER.debug("find: {}, {}", veranstalterPage, veranstalterPage.getContent());
        return veranstalterPage;
    }

    private Page<Veranstalter> findByEmail(final String email, final Map<String, List<String>> suchkriterien) {
        LOGGER.trace("findByEmail: {}", email);
        final var veranstalter = repo.findByEmail(email);
        if (veranstalter == null) {
            throw new NotFoundException(suchkriterien);
        }
        LOGGER.trace("findByEmail: {}", veranstalter);
        return new PageImpl<>(List.of(veranstalter));
    }

    private Page<Veranstalter> findByName(
        final CharSequence name,
        final Map<String, List<String>> suchkriterien,
        final Pageable pageable
    ) {
        LOGGER.trace("findByName: {}", name);
        final var veranstalterPage = repo.findByName(name, pageable);
        if (veranstalterPage.isEmpty()) {
            throw new NotFoundException(suchkriterien);
        }
        LOGGER.trace("findByName: {}, {}", veranstalterPage, veranstalterPage.getContent());
        return veranstalterPage;
    }

    /// Abfrage, welche Namen es zu einem Präfix gibt.
    ///
    /// @param prefix Name-Präfix.
    /// @param pageable Seitennummerierung mit Spring Data.
    /// @return Die passenden Namen in alphabetischer Reihenfolge.
    /// @throws NotFoundException Falls keine Namen gefunden wurden.
    public @NonNull Page<String> findNamenByPrefix(final String prefix, final Pageable pageable) {
        LOGGER.debug("findNamenByPrefix: {}", prefix);
        final var namePage = repo.findNameByPrefix(prefix, pageable);
        if (namePage.isEmpty()) {
            throw new NotFoundException();
        }
        LOGGER.debug("findNamenByPrefix: {}, {}", namePage, namePage.getContent());
        return namePage;
    }
}
