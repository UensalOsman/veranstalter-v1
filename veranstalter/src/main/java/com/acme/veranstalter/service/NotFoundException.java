package com.acme.veranstalter.service;

import java.io.Serial;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;


/// [RuntimeException], falls kein Veranstalter gefunden wurde.
@ResponseStatus(HttpStatus.NOT_FOUND)
public final class NotFoundException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1101909572340666200L;

    /// Fehlerhafte ID
    @Nullable
    private final UUID id;

    /// Fehlerhafte Suchkriterien
    @Nullable
    private final Map<String, List<String>> suchkriterien;

    /// Standardkonstruktor für den [VeranstalterReadService], wenn alle Veranstalter gesucht werden,
    /// aber keine existieren.
    NotFoundException() {
        super("Keine Veranstalter gefunden.");
        id = null;
        suchkriterien = null;
    }

    /// Konstruktor für den [VeranstalterReadService] bei fehlerhafter ID.
    ///
    /// @param id Die fehlerhafte ID
    NotFoundException(final UUID id) {
        super("Kein Veranstalter mit der ID " + id + " gefunden.");
        this.id = id;
        suchkriterien = null;
    }

    /// Konstruktor für den [VeranstalterReadService] bei fehlerhaften Suchkriterien.
    ///
    /// @param suchkriterien Die fehlerhaften Suchkriterien
    NotFoundException(final Map<String, List<String>> suchkriterien) {
        super("Keine Veranstalter gefunden.");
        id = null;
        this.suchkriterien = suchkriterien;
    }

    /// id ermitteln.
    ///
    /// @return Die fehlerhafte id.
    public @Nullable UUID getId() {
        return id;
    }

    /// Suchkriterien ermitteln.
    ///
    /// @return Die fehlerhaften Suchkriterien.
    public @Nullable Map<String, List<String>> getSuchkriterien() {
        return suchkriterien;
    }
}
