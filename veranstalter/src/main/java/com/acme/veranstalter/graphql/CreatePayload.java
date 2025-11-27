package com.acme.veranstalter.graphql;

import java.util.UUID;

/// Value-Klasse für das Resultat, wenn an der GraphQL-Schnittstelle ein neuer Veranstalter angelegt wurde.
///
/// @param id ID des neu angelegten Veranstalter
record CreatePayload(UUID id) {
}
