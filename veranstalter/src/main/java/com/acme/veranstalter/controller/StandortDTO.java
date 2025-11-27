
package com.acme.veranstalter.controller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.UUID;

/// ValueObject für das Neuanlegen und Ändern einem neuen Veranstalter.
///
/// @param plz Postleitzahl
/// @param ort Ort
/// @param id Id
/// @param beschreibung Beschreibung
/// @param strasse Strasse
///
record StandortDTO(
    @NotNull
    @Pattern(regexp = PLZ_PATTERN)
    String plz,
    UUID id,
    String beschreibung,
    String strasse,
    @NotBlank
    String ort
) {
    /// Konstante für den regulären Ausdruck einer Postleitzahl als 5-stellige Zahl mit führender Null.
    public static final String PLZ_PATTERN = "^\\d{5}$";
}
