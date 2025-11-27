package com.acme.veranstalter.controller;

import com.acme.veranstalter.entity.TeilnehmerType;
import com.acme.veranstalter.entity.TicketType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;
import java.util.List;
import org.hibernate.validator.constraints.UniqueElements;
import org.jspecify.annotations.Nullable;

/// ValueObject für das Neuanlegen und Ändern eines Veranstalters.
/// Beim Lesen wird die Klasse VeranstalterModel für die Ausgabe verwendet.
/// @param name Gültiger Nachname eines Veranstalters, d.h. mit einem geeigneten Muster.
/// @param telefon Telefonnummer des Veranstalters.
/// @param email E-Mail eines Veranstalters.
/// @param website Die Website eines Veranstalters.
/// @param geburtsdatum Das Geburtsdatum eines Veranstalters.
/// @param username der Username.
/// @param password das Passwort.
/// @param teilnehmerType Der Typ eines Teilnehmers.
/// @param ticketType Die Ticketart.
/// @param standort Der Standort eines Veranstalters.
/// @param teilnehmer Die Teilnehmer als DTOs.
/// @param teilnehmerTypes Liste der TeilnehmerType-Werte.

@SuppressWarnings("RecordComponentNumber")
record VeranstalterDTO(
    @NotNull
    @Pattern(regexp = NAME_PATTERN)
    String name,

    @NotNull
    String telefon,

    @Email
    @NotNull
    String email,

    @NotNull
    String website,

    @Past
    LocalDate geburtsdatum,

    @NotNull
    String username,

    @NotNull
    String password,

    TeilnehmerType teilnehmerType,

    TicketType ticketType,

    @Valid
    @NotNull(groups = OnCreate.class)
    StandortDTO standort,

    @Nullable
    List<TeilnehmerDTO> teilnehmer,

    @UniqueElements
    @Nullable
    List<TeilnehmerType> teilnehmerTypes
) {
    /// Muster für einen gültigen Nachnamen.
    public static final String NAME_PATTERN =
        "(o'|von|von der|von und zu|van)?[A-ZÄÖÜ][a-zäöüß]+(-[A-ZÄÖÜ][a-zäöüß]+)?";

    /// Marker-Interface für _Jakarta Validation_: zusätzliche Validierung beim Neuanlegen.
    interface OnCreate { }
}
