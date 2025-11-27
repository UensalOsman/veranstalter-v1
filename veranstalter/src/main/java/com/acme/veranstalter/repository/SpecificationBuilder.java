package com.acme.veranstalter.repository;

import com.acme.veranstalter.entity.Standort_;
import com.acme.veranstalter.entity.Teilnehmer;
import com.acme.veranstalter.entity.TicketType;
import com.acme.veranstalter.entity.Veranstalter;
import com.acme.veranstalter.entity.Veranstalter_;
import jakarta.persistence.criteria.Join;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

/// Singleton-Klasse, um Specifications für Queries in Spring Data JPA zu bauen.
@Component
public class SpecificationBuilder {
    private static final Logger LOGGER = LoggerFactory.getLogger(SpecificationBuilder.class);

    /// Konstruktor mit `package private` Sichtbarkeit für Spring.
    SpecificationBuilder() { }

    /// Spezifikation für eine Query mit Spring Data JPA basierend auf Filterkriterien bauen.
    ///
    /// @param suchkriterien Map mit Schlüssel-Wert-Paaren (z.B. "name" → ["Meier"])
    /// @return Konjunktion aller gefundenen Specifications oder `null`, wenn leer/ungültig
    @Nullable
    public Specification<Veranstalter> build(final Map<String, ? extends List<String>> suchkriterien) {
        LOGGER.debug("build: suchkriterien={}", suchkriterien);

        if (suchkriterien.isEmpty()) {
            return null;
        }

        final var specs = suchkriterien
            .entrySet()
            .stream()
            .map(this::toSpecification)
            .toList();

        if (specs.isEmpty() || specs.contains(null)) {
            return null;
        }

        return Specification.allOf(specs);
    }

    /// Mapping eines einzelnen Filters (Map.Entry) auf eine konkrete Specification.
    ///
    /// @param entry Schlüssel (z. B. "name") und zugehörige Werte
    /// @return passende Specification oder `null`, wenn ungültig
    @Nullable
    @SuppressWarnings({"CyclomaticComplexity", "PMD.CyclomaticComplexity", "PMD.AvoidLiteralsInIfCondition"})
    private Specification<Veranstalter> toSpecification(final Map.Entry<String, ? extends List<String>> entry) {
        LOGGER.trace("toSpec: entry={}", entry);
        final var values = entry.getValue();

        if (values.size() != 1) {
            return null;
        }

        final var key = entry.getKey();
        final var value = values.getFirst();
        return switch (key) {
            case "name" -> name(value);
            case "email" -> email(value);
            case "geburtsdatum" -> geburtsdatum(value);
            case "ticket" -> ticket(value);
            case "telefon" -> telefon(value);
            case "website" -> website(value);
            case "plz" -> plz(value);
            case "ort" -> ort(value);
            default -> null;
        };
    }

    /// LIKE-Suche nach Veranstaltername (case-insensitive)
    private Specification<Veranstalter> name(final String teil) {
        return (root, _, builder) -> builder.like(
            builder.lower(root.get(Veranstalter_.name)),
            builder.lower(builder.literal("%" + teil + '%'))
        );
    }

    /// LIKE-Suche nach E-Mail-Adresse (case-insensitive)
    private Specification<Veranstalter> email(final String teil) {
        return (root, _, builder) -> builder.like(
            builder.lower(root.get(Veranstalter_.email)),
            builder.lower(builder.literal("%" + teil + '%'))
        );
    }

    /// Vergleich mit genauem Geburtsdatum (als String)
    private Specification<Veranstalter> geburtsdatum(final String datum) {
        return (root, _, builder) -> builder.equal(root.get(Veranstalter_.geburtsdatum), datum);
    }

    /// LIKE-Suche nach Telefonnummer (case-insensitive)
    private Specification<Veranstalter> telefon(final String teil) {
        return (root, _, builder) -> builder.like(
            builder.lower(root.get(Veranstalter_.telefon)),
            builder.lower(builder.literal("%" + teil + '%'))
        );
    }

    /// LIKE-Suche nach Website-URL (case-insensitive)
    private Specification<Veranstalter> website(final String teil) {
        return (root, _, builder) -> builder.like(
            builder.lower(root.get(Veranstalter_.website)),
            builder.lower(builder.literal("%" + teil + '%'))
        );
    }

    /// LIKE-Suche nach Postleitzahl (Prefix-Match)
    private Specification<Veranstalter> plz(final String prefix) {
        return (root, _, builder) -> builder.like(
            root.get(Veranstalter_.standort).get(Standort_.plz),
            prefix + '%'
        );
    }

    /// LIKE-Suche nach Ort (Prefix, case-insensitive)
    private Specification<Veranstalter> ort(final String prefix) {
        return (root, _, builder) -> builder.like(
            builder.lower(root.get(Veranstalter_.standort).get(Standort_.ort)),
            builder.lower(builder.literal(prefix + '%'))
        );
    }

    /// Vergleich mit Ticket-Typ (Enum-Mapping)
    private Specification<Veranstalter> ticket(final String ticketType) {
        return (root, _, builder) -> {
            final Join<Veranstalter, Teilnehmer> join = root.join("teilnehmer");
            return builder.equal(join.get("ticket"), TicketType.of(ticketType));
        };
    }

}
