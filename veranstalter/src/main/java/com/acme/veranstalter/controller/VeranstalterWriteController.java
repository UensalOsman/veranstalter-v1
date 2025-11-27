package com.acme.veranstalter.controller;

import com.acme.veranstalter.controller.VeranstalterDTO.OnCreate;
import com.acme.veranstalter.security.RolleAdmin;
import com.acme.veranstalter.service.EmailExistsException;
import com.acme.veranstalter.service.VeranstalterWriteService;
import com.acme.veranstalter.service.VersionOutdatedException;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.groups.Default;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import static com.acme.veranstalter.controller.VeranstalterGetController.API_PATH;
import static com.acme.veranstalter.controller.VeranstalterGetController.ID_PATTERN;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NO_CONTENT;
import static org.springframework.http.HttpStatus.PRECONDITION_FAILED;
import static org.springframework.http.HttpStatus.PRECONDITION_REQUIRED;
import static org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.ResponseEntity.created;
import static org.springframework.http.ResponseEntity.noContent;

/// Eine Controller-Klasse bildet die REST-Schnittstelle, wobei die HTTP-Methoden, Pfade und MIME-Typen auf die
/// Methoden der Klasse abgebildet werden.

@Controller
@RequestMapping(API_PATH)
@Validated
@SuppressWarnings({"ClassFanOutComplexity", "MethodCount", "java:S1075"})
class VeranstalterWriteController {
    static final String PROBLEM_PATH = "/problem/";

    private static final String VERSIONSNUMMER_FEHLT = "Versionsnummer fehlt";
    private static final Logger LOGGER = LoggerFactory.getLogger(VeranstalterWriteController.class);

    private final VeranstalterWriteService service;
    private final VeranstalterMapper mapper;
    private final UriHelper uriHelper;

    /// Konstruktor mit `package private` für _Constructor Injection_ bei _Spring_.
    ///
    /// @param service Injiziertes Objekt von `VeranstalterWriteService`.
    /// @param mapper Injiziertes Objekt für _MapStruct_.
    /// @param uriHelper Injiziertes Helper-Objekt, um URIs zu bauen.
    VeranstalterWriteController(final VeranstalterWriteService service,
                                final VeranstalterMapper mapper,
                                final UriHelper uriHelper) {
        this.service = service;
        this.mapper = mapper;
        this.uriHelper = uriHelper;
    }

    /// Einen neuen Veranstalter-Datensatz anlegen.
    ///
    /// @param veranstalterDTO Das Veranstalterobjekt mit den Benutzerdaten aus dem eingegangenen Request-Body.
    /// @param request Das Request-Objekt, um Location im Response-Header zu erstellen.
    /// @return Response mit Statuscode 201 einschließlich Location-Header oder Statuscode 422, falls Constraints
    ///      verletzt sind oder die E-Mail-Adresse bereits existiert oder Statuscode 400, falls syntaktische Fehler im
    ///      Request-Body vorliegen.
    /// @throws URISyntaxException falls die URI im Request-Objekt nicht korrekt wäre
    @PostMapping(consumes = APPLICATION_JSON_VALUE)
    @Operation(summary = "Einen neuen Veranstalter anlegen", tags = "Neuanlegen")
    ResponseEntity<Void> post(
        @RequestBody @Validated({Default.class, OnCreate.class}) final VeranstalterDTO veranstalterDTO,
        final HttpServletRequest request
    ) throws URISyntaxException {
        LOGGER.debug("post: veranstalterDTO={}", veranstalterDTO);

        final var veranstalterInput = mapper.toVeranstalter(veranstalterDTO);
        final var veranstalter = service.create(veranstalterInput);
        final var baseUri = uriHelper.getBaseUri(request);
        final var location = new URI(baseUri.toString() + '/' + veranstalter.getId());

        return created(location).build();
    }

    /// Einen vorhandenen Veranstalter-Datensatz überschreiben.
    ///
    /// @param id ID des zu aktualisierenden Veranstalters.
    /// @param veranstalterDTO Das Veranstalterobjekt aus dem eingegangenen Request-Body.
    /// @param ifMatch Versionsnummer aus dem Header If-Match
    /// @param request Das Request-Objekt, um ggf. die URL für ProblemDetail zu ermitteln
    /// @return Response mit Statuscode 204 oder Statuscode 400, falls der JSON-Datensatz syntaktisch nicht korrekt ist
    ///      oder 422 falls, Constraints verletzt sind oder die E-Mail-Adresse bereits existiert
    ///      oder 412 falls, die Versionsnummer nicht ok ist oder 428, falls die Versionsnummer fehlt.
    @PutMapping(path = "{id:" + ID_PATTERN + "}", consumes = APPLICATION_JSON_VALUE)
    @RolleAdmin
    @Operation(summary = "Einen Veranstalter mit neuen Werten aktualisieren", tags = "Aktualisieren")
    ResponseEntity<Void> put(
        @PathVariable final UUID id,
        @RequestBody @Validated final VeranstalterDTO veranstalterDTO,
        @RequestHeader("If-Match") @Nullable final String ifMatch,
        final HttpServletRequest request
    ) {
        LOGGER.debug("put: id={}, veranstalterDTO={}, ifMatch={}", id, veranstalterDTO, ifMatch);

        final int version = getVersion(ifMatch, request);
        final var veranstalterInput = mapper.toVeranstalter(veranstalterDTO);
        final var veranstalter = service.update(veranstalterInput, id, version);
        LOGGER.debug("put: {}", veranstalter);

        return noContent().eTag("\"" + veranstalter.getVersion() + '"').build();
    }

    @SuppressWarnings({"MagicNumber", "RedundantSuppression"})
    private int getVersion(@Nullable final String versionStr, final HttpServletRequest request) {
        LOGGER.trace("getVersion: {}", versionStr);
        if (versionStr == null) {
            throw new VersionInvalidException(
                PRECONDITION_REQUIRED,
                VERSIONSNUMMER_FEHLT,
                URI.create(request.getRequestURL().toString())
            );
        }
        if (versionStr.length() < 3 ||
            versionStr.charAt(0) != '"' ||
            versionStr.charAt(versionStr.length() - 1) != '"') {
            throw new VersionInvalidException(
                PRECONDITION_FAILED,
                "Ungültiges ETag " + versionStr,
                URI.create(request.getRequestURL().toString())
            );
        }

        final int version;
        try {
            version = Integer.parseInt(versionStr.substring(1, versionStr.length() - 1));
        } catch (final NumberFormatException ex) {
            throw new VersionInvalidException(
                PRECONDITION_FAILED,
                "Ungültiges ETag " + versionStr,
                URI.create(request.getRequestURL().toString()),
                ex
            );
        }

        LOGGER.trace("getVersion: version={}", version);
        return version;
    }

    /// Einen vorhandenen Veranstalter anhand seiner ID löschen.
    ///
    /// @param id ID des zu löschenden Veranstalter.
    @DeleteMapping(path = "{id:" + ID_PATTERN + "}")
    @RolleAdmin
    @ResponseStatus(NO_CONTENT)
    @Operation(summary = "Einen Veranstalter anhand der ID loeschen", tags = "Loeschen")
    @ApiResponse(responseCode = "204", description = "Gelöscht")
    void deleteById(@PathVariable final UUID id)  {
        LOGGER.debug("deleteById: id={}", id);
        service.deleteById(id);
    }

    /// _Exception Handler_ für _Spring WebMvc_ falls Constraints bei _POST_- oder _PUT_-Requests verletzt sind.
    ///
    /// @param ex Exception vom Typ `MethodArgumentNotValidException`.
    /// @param request Das injizierte Request-Objekt gemäß _Jakarta Servlets_.
    /// @return ErrorResponse mit `ProblemDetail` gemäß _RFC 9457_.
    @ExceptionHandler
    @SuppressFBWarnings("NP_NULL_ON_SOME_PATH_FROM_RETURN_VALUE")
    ErrorResponse onConstraintViolations(
        final MethodArgumentNotValidException ex,
        final HttpServletRequest request
    ) {
        LOGGER.debug("onConstraintViolations: {}", ex.getMessage());

        final var detailMessages = ex.getDetailMessageArguments();
        final var detail = detailMessages.length == 0 || detailMessages[1] == null
            ? "Constraint Violation"
            : ((String) detailMessages[1]).replace(", and ", ", ");
        return ErrorResponse
            .builder(ex, UNPROCESSABLE_ENTITY, detail)
            .type(URI.create(PROBLEM_PATH + ProblemType.CONSTRAINTS.getValue()))
            .instance(URI.create(request.getRequestURL().toString()))
            .build();
    }

    /// _ExceptionHandler_, falls bei einem _POST_- oder _PUT_-Request eine neue E-Mail bereits existiert.
    ///
    /// @param ex Exception vom Typ `MethodArgumentNotValidException`.
    /// @param request  Das injizierte Request-Objekt gemäß _Jakarta Servlets_.
    /// @return ErrorResponse mit `ProblemDetail` gemäß _RFC 9457_.
    @ExceptionHandler
    ErrorResponse onEmailExists(final EmailExistsException ex, final HttpServletRequest request) {
        LOGGER.debug("onEmailExists: {}", ex.getMessage());
        return ErrorResponse
            .builder(ex, UNPROCESSABLE_ENTITY, ex.getMessage())
            .type(URI.create(PROBLEM_PATH + ProblemType.CONSTRAINTS.getValue()))
            .instance(URI.create(request.getRequestURL().toString()))
            .build();
    }

    /// _ExceptionHandler_, falls bei einem _PUT_-Request die Version nicht aktuell existiert.
    ///
    /// @param ex Exception vom Typ `VersionOutdatedException`.
    /// @param request  Das injizierte Request-Objekt gemäß _Jakarta Servlets_.
    /// @return ErrorResponse mit `ProblemDetail` gemäß _RFC 9457_.
    @ExceptionHandler
    ErrorResponse onVersionOutdated(
        final VersionOutdatedException ex,
        final HttpServletRequest request
    ) {
        LOGGER.debug("onVersionOutdated: {}", ex.getMessage());
        return ErrorResponse
            .builder(ex, PRECONDITION_FAILED, ex.getMessage())
            .type(URI.create(PROBLEM_PATH + ProblemType.PRECONDITION.getValue()))
            .instance(URI.create(request.getRequestURL().toString()))
            .build();
    }

    /// _ExceptionHandler_, falls bei einem _POST_- oder _PUT_-Request der Request-Body syntaktisch falsch ist.
    ///
    /// @param ex Exception vom Typ `HttpMessageNotReadableException`.
    /// @param request  Das injizierte Request-Objekt gemäß _Jakarta Servlets_.
    /// @return ErrorResponse mit `ProblemDetail` gemäß _RFC 9457_.
    @ExceptionHandler
    ErrorResponse onMessageNotReadable(
        final HttpMessageNotReadableException ex,
        final HttpServletRequest request
    ) {
        LOGGER.debug("onMessageNotReadable: {}", ex.getMessage());
        return ErrorResponse
            .builder(ex, BAD_REQUEST, ex.getMessage())
            .type(URI.create(PROBLEM_PATH + ProblemType.BAD_REQUEST.getValue()))
            .instance(URI.create(request.getRequestURL().toString()))
            .build();
    }
}
