package com.acme.veranstalter.controller;

import com.acme.veranstalter.entity.TeilnehmerType;
import com.acme.veranstalter.entity.TicketType;
import java.util.UUID;

/// ValueObject für das Neuanlegen und Ändern einer neuen Teilnehmer.
/// @param vorname Vornahme
/// @param nachname Nachname
/// @param tickets ticket
/// @param id Id
/// @param teilnehmerType teilnehmer

record TeilnehmerDTO(
    UUID id,
    String vorname,
    String nachname,
    TicketType tickets,
    TeilnehmerType teilnehmerType
) {
}
