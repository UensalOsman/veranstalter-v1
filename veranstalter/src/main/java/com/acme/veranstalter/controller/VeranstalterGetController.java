package com.acme.veranstalter.controller;

import com.acme.veranstalter.entity.Veranstalter;
import com.acme.veranstalter.security.JwtService;
import com.acme.veranstalter.security.RolleAdmin;
import com.acme.veranstalter.security.RolleAdminOrUser;
import com.acme.veranstalter.service.VeranstalterReadService;
import com.c4_soft.springaddons.security.oidc.starter.properties.SpringAddonsOidcProperties;
import io.micrometer.observation.annotation.Observed;
import io.swagger.v3.oas.annotations.Operation;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import static com.acme.veranstalter.controller.VeranstalterGetController.API_PATH;
import static org.springframework.http.HttpStatus.NOT_MODIFIED;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.ResponseEntity.ok;
import static org.springframework.http.ResponseEntity.status;

/// Eine _Controller_-Klasse bildet die REST-Schnittstelle, wobei die HTTP-Methoden, Pfade und MIME-Typen auf die
/// Methoden der Klasse abgebildet werden.
/// ![Klassendiagramm](../../../../../asciidoc/VeranstalterGetController.svg)v
// Maven: [Klassendiagramm](../../../../../../generated-docs/VeranstalterGetController.svg)
@RestController
@RequestMapping(API_PATH)
@SuppressWarnings({"ClassFanOutComplexity", "java:S1075"})
class VeranstalterGetController {
    /// Basispfad für die REST-Schnittstelle.
    static final String API_PATH = "api";

    /// Muster für eine UUID.
    static final String ID_PATTERN = "[\\da-f]{8}-[\\da-f]{4}-[\\da-f]{4}-[\\da-f]{4}-[\\da-f]{12}";

    private static final String NAME_PATH = "/name";

    private static final String DEFAULT_PAGE = "0";

    private static final String DEFAULT_PAGE_SIZE = "5";

    private static final Logger LOGGER = LoggerFactory.getLogger(VeranstalterGetController.class);

    private final VeranstalterReadService service;
    private final JwtService jwtService;
    private final SpringAddonsOidcProperties oidcProps;

    /// Konstruktor mit `package private` für _Constructor Injection_ bei _Spring_.
    ///
    /// @param service Injiziertes Objekt von `VeranstalterReadService`.
    VeranstalterGetController(final VeranstalterReadService service, final JwtService jwtService,
                              final SpringAddonsOidcProperties oidcProps) {
        this.service = service;
        this.jwtService = jwtService;
        this.oidcProps = oidcProps;
    }

    /// Unmittelbarer Aufruf nach dem Konstruktor, um die _Issuer-URI_ für _OIDC_ zu protokollieren.
    @EventListener(ApplicationReadyEvent.class)
    void logOidcProperties() {
        LOGGER.info("SpringAddonsOidcProperties: Issuer-URI = {}", oidcProps.getOps().getFirst().getIss());
    }

    /// Suche anhand der Veranstalter-ID als Pfad-Parameter.
    ///
    /// @param id ID des zu suchenden Veranstalters
    /// @param ifNoneMatch Versionsnummer aus dem Header If-None-Match
    /// @return Eine Response mit dem Statuscode 200 und dem gefundenen Veranstalter mit Atom-Links oder Statuscode 404.
    @GetMapping(path = "{id:" + ID_PATTERN + "}", produces = APPLICATION_JSON_VALUE)
    @RolleAdminOrUser
    @Observed(name = "get-by-id")
    @Operation(summary = "Suche mit der Veranstalter-ID", tags = "Suchen")
    @SuppressWarnings("ReturnCount")
    ResponseEntity<Veranstalter> getById(
        @PathVariable final UUID id,
        @RequestHeader("If-None-Match") @Nullable final String ifNoneMatch,
        final Authentication authentication
    ) {

        // NUR ZUR DEMO: Zugriff auf Token
        if (LOGGER.isTraceEnabled() && authentication instanceof final JwtAuthenticationToken authenticationToken) {
            LOGGER.trace("getById: name={}", authenticationToken.getName());
            final var jwt = authenticationToken.getToken();
            LOGGER.trace("getById: tokenValue={}", jwt.getTokenValue());
            LOGGER.trace("getById: headers={}", jwt.getHeaders());
            LOGGER.trace("getById: issuedAt={}", jwt.getIssuedAt());
            LOGGER.trace("getById: expiresAt={}", jwt.getExpiresAt());
            LOGGER.trace("getById: claims={}", jwt.getClaims());
        }

        final var username = jwtService.getUsername(authentication);
        LOGGER.debug("getById: id={}, ifNoneMatch={}, username={}", id, ifNoneMatch, username);
        if (username == null) {
            LOGGER.error("Trotz Spring Security wurde getById() ohne Benutzername im JWT aufgerufen");
            return status(UNAUTHORIZED).build();
        }

        final var rollen = jwtService.getRollen(authentication);
        LOGGER.trace("getById: rollen={}", rollen);

        final var veranstalter = service.findById(id, username, rollen, false);
        LOGGER.trace("getById: {}", veranstalter);

        final var versionStr = "\"" + veranstalter.getVersion() + '"';
        if (versionStr.equals(ifNoneMatch)) {
            return status(NOT_MODIFIED).build();
        }

        LOGGER.debug("getById: veranstalter={}", veranstalter);
        return ok().eTag(versionStr).body(veranstalter);
    }

    /// Suche mit diversen Suchkriterien als Query-Parameter.
    ///
    /// @param suchkriterien Query-Parameter als Map.
    /// @param page Seitennummerierung mit Spring Data.
    /// @param size Anzahl Einträge je Seite.
    /// @return Eine Response mit dem Statuscode 200 und den gefundenen Veranstaltern als Page oder Statuscode 404.
    @GetMapping(produces = APPLICATION_JSON_VALUE)
    @RolleAdmin
    @Operation(summary = "Suche mit Suchkriterien", tags = "Suchen")
    PagedModel<Veranstalter> get(
        @RequestParam final MultiValueMap<String, String> suchkriterien,
        @RequestParam(defaultValue = DEFAULT_PAGE) final int page,
        @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) final int size
    ) {
        LOGGER.debug("get: suchkriterien={}, page={}, size={}", suchkriterien, page, size);
        suchkriterien.remove("page");
        suchkriterien.remove("size");
        LOGGER.trace("get: suchkriterien={}", suchkriterien);
        final var pageRequest = PageRequest.of(page, size);
        final var veranstalterPage = service.find(suchkriterien, pageRequest);
        LOGGER.debug("get: {}, {}", veranstalterPage, veranstalterPage.getContent());
        return new PagedModel<>(veranstalterPage);
    }

    /// Abfrage, welche Namen es zu einem Präfix gibt.
    ///
    /// @param prefix Name-Präfix als Pfadvariable.
    /// @param page Seitennummerierung mit Spring Data.
    /// @param size Anzahl Einträge je Seite.
    /// @return Die passenden Namen oder Statuscode 404, falls es keine gibt.
    @GetMapping(path = NAME_PATH + "/{prefix}", produces = APPLICATION_JSON_VALUE)
    @RolleAdmin
    @Operation(summary = "Suche Nachnamen mit Praefix", tags = "Suchen")
    PagedModel<String> getNamenByPrefix(
        @PathVariable final String prefix,
        @RequestParam(defaultValue = DEFAULT_PAGE) final int page,
        @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) final int size
    ) {
        LOGGER.debug("getNamenByPrefix: {}", prefix);
        final var pageable = PageRequest.of(page, size);
        final var namen = service.findNamenByPrefix(prefix, pageable);
        LOGGER.debug("getNamenByPrefix: {}", namen);
        return new PagedModel<>(namen);
    }
}
