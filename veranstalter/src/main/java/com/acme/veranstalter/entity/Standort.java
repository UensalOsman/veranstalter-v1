package com.acme.veranstalter.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import java.util.Objects;
import java.util.UUID;

/// Standort für eine Veranstaltung.
@Entity
public class Standort {

    /// Die ID.
    @Id
    @GeneratedValue
    private UUID id;

    /// Beschreibung des Standorts.
    private String beschreibung;

    /// Der Ort.
    private String ort;

    /// Die Straße.
    private String strasse;

    /// Die Postleitzahl.
    private String plz;


    /// Standard-Konstruktor für JPA (muss vorhanden sein!)
    protected Standort() {
    }

    /// Konstruktor mit allen notwendigen Argumenten.
    ///
    /// @param id Die ID.
    /// @param beschreibung Beschreibung des Standorts.
    /// @param ort Der Ort.
    /// @param strasse Die Straße.
    /// @param plz Die Postleitzahl.
    public Standort(final UUID id, final String beschreibung, final String ort, final String strasse,
                    final String plz) {
        this.id = id;
        this.beschreibung = beschreibung;
        this.ort = ort;
        this.strasse = strasse;
        this.plz = plz;
    }

    @Override
    public final boolean equals(final Object other) {
        return other instanceof final Standort standort && Objects.equals(id, standort.id);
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
    /// @param id Die neue ID.
    public void setId(final UUID id) {
        this.id = id;
    }

    /// Beschreibung ermitteln.
    ///
    /// @return Die Beschreibung.
    public String getBeschreibung() {
        return beschreibung;
    }

    /// Beschreibung setzen.
    ///
    /// @param beschreibung Die neue Beschreibung.
    public void setBeschreibung(final String beschreibung) {
        this.beschreibung = beschreibung;
    }

    /// Ort ermitteln.
    ///
    /// @return Der Ort.
    public String getOrt() {
        return ort;
    }

    /// Ort setzen.
    ///
    /// @param ort Der neue Ort.
    public void setOrt(final String ort) {
        this.ort = ort;
    }

    /// Straße ermitteln.
    ///
    /// @return Die Straße.
    public String getStrasse() {
        return strasse;
    }

    /// Straße setzen.
    ///
    /// @param strasse Die neue Straße.
    public void setStrasse(final String strasse) {
        this.strasse = strasse;
    }

    /// Postleitzahl ermitteln.
    ///
    /// @return Die Postleitzahl.
    public String getPlz() {
        return plz;
    }

    /// Postleitzahl setzen.
    ///
    /// @param plz Die neue Postleitzahl.
    public void setPlz(final String plz) {
        this.plz = plz;
    }

    @Override
    public String toString() {
        return "Standort{" +
            "id=" + id +
            ", beschreibung='" + beschreibung + '\'' +
            ", ort='" + ort + '\'' +
            ", strasse='" + strasse + '\'' +
            ", plz='" + plz + '\'' +
            '}';
    }
}
