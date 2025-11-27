package com.acme.veranstalter.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.NamedAttributeNode;
import jakarta.persistence.NamedEntityGraph;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Transient;
import jakarta.persistence.Version;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import static com.acme.veranstalter.entity.Veranstalter.STANDORT_GRAPH;
import static com.acme.veranstalter.entity.Veranstalter.STANDORT_TEILNEHMER_GRAPH;
import static jakarta.persistence.CascadeType.PERSIST;
import static jakarta.persistence.CascadeType.REMOVE;
import static jakarta.persistence.FetchType.LAZY;

@Entity
@NamedEntityGraph(name = STANDORT_GRAPH, attributeNodes = @NamedAttributeNode("standort"))
@NamedEntityGraph(name = STANDORT_TEILNEHMER_GRAPH, attributeNodes = {
    @NamedAttributeNode("standort"), @NamedAttributeNode("teilnehmer")
})
@SuppressWarnings({
    "ClassFanOutComplexity",
    "RequireEmptyLineBeforeBlockTagGroup",
    "DeclarationOrder",
    "JavadocDeclaration",
    "MissingSummary",
    "RedundantSuppression",
    "PMD.UnusedFormalParameter",
    "PMD.UnusedPrivateMethod"
})
/// Entität zur Repräsentation eines Veranstalters
public class Veranstalter {

    /// EntityGraph-Konstante für Standort
    public static final String STANDORT_GRAPH = "Veranstalter.standort";

    /// EntityGraph-Konstante für Standort + Teilnehmer
    public static final String STANDORT_TEILNEHMER_GRAPH = "Veranstalter.standortRechnungen";

    /// Primärschlüssel
    @Id
    @GeneratedValue
    private UUID id;

    /// Optimistische Sperrversion
    @Version
    private int version;

    /// Name des Veranstalters
    private String name;

    /// Geburtsdatum
    private LocalDate geburtsdatum;

    /// Teilnehmerliste als Enum (wird nicht persistiert)
    @Transient
    private List<TeilnehmerType> teilnehmerTypen;

    /// Liste persistenter Teilnehmer-Objekte
    @OneToMany(cascade = {PERSIST, REMOVE}, orphanRemoval = true, fetch = LAZY)
    @JoinColumn(name = "veranstalter_id")
    @JsonIgnore
    private List<Teilnehmer> teilnehmer;

    /// Zugehöriger Standort
    @OneToOne(optional = false, cascade = {PERSIST, REMOVE}, fetch = LAZY, orphanRemoval = true)
    private Standort standort;

    /// E-Mail-Adresse
    private String email;

    /// Telefonnummer
    private String telefon;

    /// Website
    private String website;

    /// Username
    private String username;

    ///  Passwort
    private String password;

    /// Zeitstempel der Erstellung
    @CreationTimestamp
    private LocalDateTime erzeugt;

    /// Zeitstempel der letzten Aktualisierung
    @UpdateTimestamp
    private LocalDateTime aktualisiert;

    /// Standardkonstruktor
    public Veranstalter() {
    }

    /// Vollständiger Konstruktor
    @SuppressWarnings("ParameterNumber")
    public Veranstalter(final UUID id, final int version, final String name, final LocalDate geburtsdatum,
                        final List<Teilnehmer> teilnehmer, final Standort standort,
                        final String email, final String telefon, final String website, final String username,
                        final String password, final LocalDateTime erzeugt, final LocalDateTime aktualisiert) {
        this.id = id;
        this.version = version;
        this.name = name;
        this.geburtsdatum = geburtsdatum;
        this.teilnehmer = teilnehmer;
        this.standort = standort;
        this.email = email;
        this.telefon = telefon;
        this.website = website;
        this.username = username;
        this.password = password;
        this.erzeugt = erzeugt;
        this.aktualisiert = aktualisiert;
    }

    /// Veranstalterdaten überschreiben.
    ///
    /// @param veranstalter Neue Veranstalterdaten
    public void set(final Veranstalter veranstalter) {
        name = veranstalter.name;
        geburtsdatum = veranstalter.geburtsdatum;
        email = veranstalter.email;
        telefon = veranstalter.telefon;
        website = veranstalter.website;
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

    /// Version ermitteln.
    ///
    /// @return Die Version.
    public int getVersion() {
        return version;
    }

    /// Version setzen.
    ///
    /// @param version Die Version.
    public void setVersion(final int version) {
        this.version = version;
    }

    /// Name ermitteln.
    ///
    /// @return Der Name.
    public String getName() {
        return name;
    }

    /// Setzt den Namen
    ///
    /// @param name Der Name.
    public void setName(final String name) {
        this.name = name;
    }

    /// Gibt das Geburtsdatum zurück
    ///
    /// @return das Geburtsdatum
    public LocalDate getGeburtsdatum() {
        return geburtsdatum;
    }

    /// Setzt das Geburtsdatum
    ///
    /// @param geburtsdatum das Geburtsdatum
    public void setGeburtsdatum(final LocalDate geburtsdatum) {
        this.geburtsdatum = geburtsdatum;
    }

    /// Gibt die persistente Teilnehmerliste zurück
    ///
    /// @return persistente Teilnehmerliste
    public Collection<Teilnehmer> getTeilnehmer() {
        return teilnehmer;
    }

    /// Setzt die persistente Teilnehmerliste
    ///
    /// @param teilnehmer persistente Teilnehmerliste
    public void setTeilnehmer(final List<Teilnehmer> teilnehmer) {
        this.teilnehmer = teilnehmer;
    }

    /// Gibt die transient TeilnehmerTypen (Enum) zurück
    ///
    /// @return TeilnehmerTypen (Enum)
    public List<TeilnehmerType> getTeilnehmerTypen() {
        return teilnehmerTypen;
    }

    /// Setzt die transient TeilnehmerTypen (Enum)
    ///
    /// @param teilnehmerTypen TeilnehmerTypen (Enum)
    public void setTeilnehmerTypen(final List<TeilnehmerType> teilnehmerTypen) {
        this.teilnehmerTypen = teilnehmerTypen;
    }

    /// Gibt den Standort zurück
    ///
    /// @return Standort
    public Standort getStandort() {
        return standort;
    }

    /// Setzt den Standort
    ///
    /// @param standort Der Standort
    public void setStandort(final Standort standort) {
        this.standort = standort;
    }

    /// Gibt die E-Mail-Adresse zurück
    ///
    /// @return email die E-Mai-Adresse
    public String getEmail() {
        return email;
    }

    /// Setzt die E-Mail-Adresse
    ///
    /// @param email die E-Mail-Adresse
    public void setEmail(final String email) {
        this.email = email;
    }

    /// Gibt die Telefonnummer zurück
    ///
    /// @return telefon die Telefonnummer
    public String getTelefon() {
        return telefon;
    }

    /// Setzt die Telefonnummer
    ///
    /// @param telefon Telefonnummer
    public void setTelefon(final String telefon) {
        this.telefon = telefon;
    }

    /// Gibt die Website zurück
    ///
    /// @return website die Website
    public String getWebsite() {
        return website;
    }

    /// Setzt die Website
    ///
    /// @param website die Website
    public void setWebsite(final String website) {
        this.website = website;
    }

    /// Gibt den Usernamen zurück
    /// @return username
    public String getUsername() {
        return username;
    }

    /// Setzt Username
    /// @param username der Username
    public void setUsername(final String username) {
        this.username = username;
    }

    /// Gibt das Passwort zurück
    /// @return Passwort
    public String getPassword() {
        return password;
    }

    /// Setzt das Passwort
    /// @param password das Passwort
    public void setPassword(final String password) {
        this.password = password;
    }

    /// Gibt den Erstellungszeitpunkt zurück
    ///
    /// @return erzeugt der Erstellungszeitpunkt
    public LocalDateTime getErzeugt() {
        return erzeugt;
    }

    /// Setzt den Erstellungszeitpunkt
    ///
    /// @param erzeugt Erstellungszeitpunkt
    public void setErzeugt(final LocalDateTime erzeugt) {
        this.erzeugt = erzeugt;
    }

    /// Gibt den Zeitpunkt der letzten Aktualisierung zurück
    ///
    /// @return aktualisiert die Aktualisierung
    public LocalDateTime getAktualisiert() {
        return aktualisiert;
    }

    /// Setzt den Zeitpunkt der letzten Aktualisierung
    /// @param aktualisiert Aktualisierung
    public void setAktualisiert(final LocalDateTime aktualisiert) {
        this.aktualisiert = aktualisiert;
    }

    @Override
    public final boolean equals(final Object other) {
        return other instanceof final Veranstalter veranstalter && Objects.equals(id, veranstalter.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Veranstalter{" +
            "id=" + id +
            ", version=" + version +
            ", name='" + name + '\'' +
            ", geburtsdatum=" + geburtsdatum +
            ", email='" + email + '\'' +
            ", telefon='" + telefon + '\'' +
            ", website='" + website + '\'' +
            ", erzeugt=" + erzeugt +
            ", aktualisiert=" + aktualisiert +
            '}';
    }
}
