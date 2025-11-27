package com.acme.veranstalter.graphql;

import com.acme.veranstalter.entity.TeilnehmerType;
import com.acme.veranstalter.entity.TicketType;



/// Vorname, Nachname, tickets und teilnehmertyp für einen Teilnehmer.
///
///
/// @param vorname Der vorname als unveränderliches Pflichtfeld.
/// @param nachname Der Nachname als unveränderliches Pflichtfeld.
/// @param tickets die tickets als unveränderliches Pflichtfeld.
/// @param teilnehmerType den Teilnehmertypen als unveränderliches Pflichtfeld.
record TeilnehmerInput(String vorname, String nachname, TicketType tickets, TeilnehmerType teilnehmerType) {
}
