package com.acme.veranstalter.graphql;

import com.acme.veranstalter.graphql.VeranstalterInput.OnCreate;
import com.acme.veranstalter.service.EmailExistsException;
import com.acme.veranstalter.service.VeranstalterWriteService;
import graphql.GraphQLError;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.groups.Default;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.StreamSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import static org.springframework.graphql.execution.ErrorType.BAD_REQUEST;

/// Eine _Controller_-Klasse für das Schreiben mit der _GraphQL_-Schnittstelle und den Typen aus dem GraphQL-Schema.
@Controller
@Validated
class VeranstalterMutationController {
    private static final Logger LOGGER = LoggerFactory.getLogger(VeranstalterMutationController.class);

    private final VeranstalterWriteService service;
    private final VeranstalterInputMapper mapper;

    /// Konstruktor mit `package private` für _Constructor Injection_ bei _Spring_.
    ///
    /// @param service Injiziertes Objekt für `VeranstalterWriteService`.
    /// @param mapper Injiziertes Objekt für `VeranstalterInputMapper`.
    VeranstalterMutationController(final VeranstalterWriteService service, final VeranstalterInputMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    /// Einen neuen Veranstalter anlegen.
    ///
    /// @param input Die Eingabedaten für einen neuen Veranstalter
    /// @return Die generierte ID für den neuen Veranstalter als Payload
    @MutationMapping
    CreatePayload create(
        @Argument
        @Validated({Default.class, OnCreate.class})
        final VeranstalterInput input
    ) {
        LOGGER.debug("create: input={}", input);
        final var veranstalterNew = mapper.toVeranstalter(input);
        final var id = service.create(veranstalterNew).getId();
        LOGGER.debug("create: id={}", id);
        return new CreatePayload(id);
    }

    /// _ExceptionHandler_, falls bei einer _Mutation_ eine neue Emailadresse verwendet wird,
    /// die es bereits gibt.
    ///
    /// @param ex EmailExistsException
    /// @return Objekt von `GraphQLError` aus _GraphQL Java_.
    @GraphQlExceptionHandler
    GraphQLError onEmailExists(final EmailExistsException ex) {
        return GraphQLError.newError()
            .errorType(BAD_REQUEST)
            .message("Die Emailadresse " + ex.getEmail() + " existiert bereits.")
            .path(List.of("input", "email")) // NOSONAR
            .build();
    }

    /// _ExceptionHandler_, falls bei einer _Mutation_ der String für das (Geburts-) Datum
    /// nicht korrekt ist.
    ///
    /// @param ex DateTimeParseException
    /// @return Objekt von `GraphQLError` aus _GraphQL Java_.
    @GraphQlExceptionHandler
    GraphQLError onDateTimeParseException(final DateTimeParseException ex) {
        final List<Object> path = List.of("input", "geburtsdatum");
        return GraphQLError.newError()
            .errorType(BAD_REQUEST)
            .message("Das Datum " + ex.getParsedString() + " ist nicht korrekt.")
            .path(path)
            .build();
    }

    /// _ExceptionHandler_, falls bei einer _Mutation_ Constraints gemäß _Jakarta Validation_
    /// verletzt werden.
    ///
    /// @param ex `ConstraintViolationException` gemäß _Jakarta Validation_
    /// @return Collection mit Objekten von `GraphQLError` aus _GraphQL Java_.
    @GraphQlExceptionHandler
    Collection<GraphQLError> onConstraintViolations(final ConstraintViolationException ex) {
        return ex.getConstraintViolations()
            .stream()
            .map(this::violationToGraphQLError)
            .toList();
    }

    private GraphQLError violationToGraphQLError(final ConstraintViolation<?> violation) {
        // String oder Integer als Listenelement
        final List<Object> path = new ArrayList<>(List.of("input"));

        final var propertyPath = violation.getPropertyPath();
        StreamSupport.stream(propertyPath.spliterator(), false)
            .filter(node -> !node.getName().equals("create") && !node.getName().equals("veranstalter"))
            .forEach(node -> path.add(node.toString()));

        return GraphQLError.newError()
            .errorType(BAD_REQUEST)
            .message(violation.getMessage())
            .path(path)
            .build();
    }
}
