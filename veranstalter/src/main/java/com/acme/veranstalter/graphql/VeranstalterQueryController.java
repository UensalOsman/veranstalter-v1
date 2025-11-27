package com.acme.veranstalter.graphql;

import com.acme.veranstalter.entity.Teilnehmer;
import com.acme.veranstalter.entity.Veranstalter;
import com.acme.veranstalter.security.JwtService;
import com.acme.veranstalter.security.RolleAdmin;
import com.acme.veranstalter.security.RolleAdminOrUser;
import com.acme.veranstalter.service.VeranstalterReadService;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.lang.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import static java.util.Collections.emptyMap;

/// Eine _Controller_-Klasse für das Lesen mit der _GraphQL_-Schnittstelle und den Typen aus dem GraphQL-Schema.
@Controller
class VeranstalterQueryController {
    private static final Logger LOGGER = LoggerFactory.getLogger(VeranstalterQueryController.class);

    private final VeranstalterReadService service;
    private final JwtService jwtService;

    /// Konstruktor mit `package private` für _Constructor Injection_ bei _Spring_.
    ///
    /// @param service Injiziertes Objekt für `VeranstalterReadService`.
    /// @param jwtService Injiziertes Objekt für `JwtService`.
    VeranstalterQueryController(final VeranstalterReadService service, final JwtService jwtService) {
        this.service = service;
        this.jwtService = jwtService;
    }

    /// Suche anhand der Veranstalter-ID.
    ///
    /// @param id ID des zu suchenden Veranstalter
    /// @param authentication Injiziertes Objekt vom Typ Authentication für Spring Security
    /// @return Der gefundene Veranstalter
    @QueryMapping("veranstalter")
    @RolleAdminOrUser
    Veranstalter findById(@Argument final UUID id, final Authentication authentication) {
        final var username = jwtService.getUsername(authentication);
        LOGGER.debug("findById: id={}, username={}", id, username);
        final var rollen = jwtService.getRollen(authentication);
        LOGGER.trace("findById: rollen={}", rollen);
        final var veranstalter = service.findById(id, username, rollen, true);
        LOGGER.debug("findById: veranstalter={}", veranstalter);
        return veranstalter;
    }

    /// Suche mit diversen Suchkriterien.
    ///
    /// @param input Suchkriterien und ihre Werte, z.B. `nachname` und `Alpha`
    /// @return Die gefundenen Veranstalter als Collection
    @QueryMapping("veranstaltern")
    @RolleAdmin
    Collection<Veranstalter> find(@Argument @Nullable final Suchkriterien input) {
        LOGGER.debug("find: input={}", input);
        final Map<String, List<String>> suchkriterien = input == null ? emptyMap() : input.toMap();
        final var pageRequest = PageRequest.of(0, 100);
        // TODO Mitladen von rechnungen
        final var veranstaltern = service.find(suchkriterien, pageRequest);
        LOGGER.debug("find: veranstaltern={}", veranstaltern);
        return veranstaltern.getContent();
    }

    /// Handler-Methode für das GraphQL-Field `rechnungen` für den GraphQL-Type `Veranstalter`.
    ///
    /// @param veranstalter Injiziertes Objekt vom GraphQL-Type `Veranstalter`, zu dem diese Handler-Methode aufgerufen
    ///  wird.
    /// @param first die ersten Rechnungen in der Liste der Rechnungen zum gefundenen Veranstalter
    /// @return Liste mit Rechnungen, die für das Field `rechnungen` beim gefundenen Veranstalter-Objekt
    /// verwendet werden.
    @SchemaMapping
    Collection<Teilnehmer> teilnehmer(final Veranstalter veranstalter, @Argument @Nullable final Integer first) {
        LOGGER.debug("teilnehmer: veranstalter={}, teilnehmer={}, first={}", veranstalter,
            veranstalter.getTeilnehmer(), first);
        if (first == null) {
            return veranstalter.getTeilnehmer();
        }
        if (first <= 0) {
            return List.of();
        }

        final List<Teilnehmer> teilnehmerList = List.copyOf(veranstalter.getTeilnehmer());
        final int anzahlTeilnehmer = teilnehmerList.size();
        final int end = Math.min(first, anzahlTeilnehmer);
        return teilnehmerList.subList(0, end);

    }
}
