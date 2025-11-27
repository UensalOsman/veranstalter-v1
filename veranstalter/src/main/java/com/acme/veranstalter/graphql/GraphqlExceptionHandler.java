package com.acme.veranstalter.graphql;

import com.acme.veranstalter.service.NotFoundException;
import graphql.GraphQLError;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.web.bind.annotation.ControllerAdvice;
import static org.springframework.graphql.execution.ErrorType.NOT_FOUND;

/// Abbildung von Exceptions auf [GraphQLError].
@ControllerAdvice
final class GraphqlExceptionHandler {
    /// Konstruktor mit `package private` für _Spring_.
    GraphqlExceptionHandler() {
    }

    /// [GraphQlExceptionHandler], falls bei einer _Query_ oder _Mutation_ ein Veranstalter nicht gefunden wird.
    ///
    /// @param ex Exception vom Typ `NotFoundException`.
    /// @return Transformiertes Fehlerobjekt vom Typ `GraphQLError`.
    @GraphQlExceptionHandler
    GraphQLError onNotFound(final NotFoundException ex) {
        final var id = ex.getId();
        final var message = id == null
            ? "Kein Veranstalter gefunden: suchkriterien=" + ex.getSuchkriterien()
            : "Kein Veranstalter mit der ID " + id + " gefunden";
        return GraphQLError.newError()
            .errorType(NOT_FOUND)
            .message(message)
            .build();
    }
}
