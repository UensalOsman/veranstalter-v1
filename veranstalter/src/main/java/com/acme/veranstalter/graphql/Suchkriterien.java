package com.acme.veranstalter.graphql;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/// Eine Value-Klasse für Eingabedaten passend zu Suchkriterien aus dem GraphQL-Schema.
///
/// @param nachname Nachname
/// @param email Emailadresse
record Suchkriterien(String nachname, String email) {
    /// Konvertierung in eine `MultiValueMap`.
    ///
    /// @return Das konvertierte MultiValueMap-Objekt
    Map<String, List<String>> toMap() {
        final Map<String, List<String>> map = new HashMap<>();
        if (nachname != null) {
            map.put("nachname", List.of(nachname));
        }
        if (email != null) {
            map.put("email", List.of(email));
        }
        return map;
    }
}
