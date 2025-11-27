package com.acme.veranstalter.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import java.util.Objects;
import java.util.UUID;

/// Teilnehmer eines Events.
@SuppressWarnings({"JavadocDeclaration", "RequireEmptyLineBeforeBlockTagGroup", "MissingSummary"})

@Entity
public class Teilnehmer {

    /// Die ID.
    @Id
    @GeneratedValue
    private UUID id;

    /// Der Vorname.
    private String vorname;

    /// Der Nachname.
    private String nachname;

    /// Die Ticketart.
    @Enumerated(EnumType.STRING)
    private TicketType tickets;

    /// Der Teilnehmertyp.
    @Enumerated(EnumType.STRING)
    private TeilnehmerType teilnehmerType;

    // Parameterloser Konstruktor (für JPA nötig)
    public Teilnehmer() {
    }

    /// Konstruktor mit allen notwendigen Argumenten.
    ///
    /// @param id Die ID.
    /// @param vorname Der Vorname.
    /// @param nachname Der Nachname.
    /// @param tickets Die Ticketart.
    /// @param teilnehmerType Der Typ (z.B. VIP, regulär).
    public Teilnehmer(final UUID id, final String vorname, final String nachname,
                      final TicketType tickets, final TeilnehmerType teilnehmerType) {
        this.id = id;
        this.vorname = vorname;
        this.nachname = nachname;
        this.tickets = tickets;
        this.teilnehmerType = teilnehmerType;
    }

    @Override
    public final boolean equals(final Object other) {
        return other instanceof final Teilnehmer teilnehmer && Objects.equals(id, teilnehmer.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    /// ID ermitteln.
    ///
    /// @return Die ID.
    public UUID getId() {
        return id;
    }

    /// ID setzen.
    ///
    /// @param id Die ID.
    public void setId(final UUID id) {
        this.id = id;
    }

    /// Vorname ermitteln.
    ///
    /// @return Der Vorname.
    public String getVorname() {
        return vorname;
    }

    /// Vorname setzen.
    ///
    /// @param vorname Der Vorname.
    public void setVorname(final String vorname) {
        this.vorname = vorname;
    }

    /// Nachname ermitteln.
    ///
    /// @return Der Nachname.
    public String getNachname() {
        return nachname;
    }

    /// Nachname setzen.
    ///
    /// @param nachname Der Nachname.
    public void setNachname(final String nachname) {
        this.nachname = nachname;
    }

    /// Ticketart ermitteln.
    ///
    /// @return Die Ticketart.
    public TicketType getTickets() {
        return tickets;
    }

    /// Ticketart setzen.
    ///
    /// @param tickets Die Ticketart.
    public void setTickets(final TicketType tickets) {
        this.tickets = tickets;
    }

    /// Teilnehmertyp ermitteln.
    ///
    /// @return Der Typ (z.B. VIP, regulär).
    public TeilnehmerType getTeilnehmerType() {
        return teilnehmerType;
    }

    /// Teilnehmertyp setzen.
    ///
    /// @param teilnehmerType Der Typ.
    public void setTeilnehmerType(final TeilnehmerType teilnehmerType) {
        this.teilnehmerType = teilnehmerType;
    }

    @Override
    public String toString() {
        return "Teilnehmer{" +
            "id=" + id +
            ", vorname='" + vorname + '\'' +
            ", nachname='" + nachname + '\'' +
            ", tickets=" + tickets +
            ", teilnehmerType=" + teilnehmerType +
            '}';
    }
}
