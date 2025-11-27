--  docker compose exec postgres bash
--  psql --dbname=veranstalter --username=veranstalter [--file=/sql/V1.2__insert.sql]

-- COPY mit CSV-Dateien erfordert den Pfad src/main/resources/...
-- Dieser Pfad existiert aber nicht im Docker-Image
-- https://www.postgresql.org/docs/current/sql-copy.html

INSERT INTO standort (id, beschreibung, ort, strasse, plz)
VALUES
    ('20000000-0000-0000-0000-000000000000', 'Haupthalle', 'Karlsruhe', 'Nebeniusstraße 1', '76137'),
    ('20000000-0000-0000-0000-000000000001', 'Schloss', 'Ettlingen', 'Rheinstraße 1', '76275'),
    ('20000000-0000-0000-0000-000000000002', 'Konzerthaus', 'Karlsruhe', 'Festplatz 9', '76137');

-- VERANSTALTER
INSERT INTO veranstalter (id, name, geburtsdatum, email, telefon, website, username, password, standort_id, erzeugt, aktualisiert)
VALUES
    ('00000000-0000-0000-0000-000000000010', 'Ünsal', '1981-05-29', 'Uensal_VA@h-ka.de', '0721 4433322132', 'www.uensal.de', 'Uensal_Osman', 'Osmanisthier','20000000-0000-0000-0000-000000000000', now(), now()),
    ('00000000-0000-0000-0000-000000000001', 'Fener', '1907-07-19', 'Fener.VA@h-ka.de', '0721 19071907', 'www.fenerim.de', 'Fener.1907', 'Fener1907', '20000000-0000-0000-0000-000000000001', now(), now()),
        ('00000000-0000-0000-0000-000000000020', 'Hart', '1999-09-10', 'Hart.VA@h-ka.de', '0721 76137007', 'www.hart.de', 'Hart.Artikel', 'Hart12345','20000000-0000-0000-0000-000000000002', now(), now());

INSERT INTO teilnehmer (id, vorname, nachname, tickets, teilnehmer_type, veranstalter_id)
VALUES
    ('10000000-0000-0000-0000-000000010000', 'Paolo', 'Maldini', 'VIP', 'ZUHOERER', '00000000-0000-0000-0000-000000000010'),
    ('10000000-0000-0000-0000-000000010001', 'Alex', 'DeSouza', 'NORMAL', 'ZUHOERER', '00000000-0000-0000-0000-000000000001'),
    ('10000000-0000-0000-0000-000000010002', 'Fatih', 'Sultan', 'VIP', 'VORTRAGSHALTER', '00000000-0000-0000-0000-000000000001'),
    ('10000000-0000-0000-0000-000000010003', 'Mario', 'Baumgartner', 'NORMAL', 'PRESSE', '00000000-0000-0000-0000-000000000001'),
    ('10000000-0000-0000-0000-000000010004', 'Mustafa', 'Atatürk', 'VIP', 'VORTRAGSHALTER', '00000000-0000-0000-0000-000000000001'),
    ('10000000-0000-0000-0000-000000010005', 'Metehan', 'Ünsal', 'NORMAL', 'ZUHOERER', '00000000-0000-0000-0000-000000000020');
