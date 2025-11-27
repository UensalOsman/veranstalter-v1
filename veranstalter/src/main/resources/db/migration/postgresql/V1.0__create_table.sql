-- docker compose exec postgres bash
-- psql --dbname=veranstalter --username=veranstalter [--file=/sql/V1.0__create_table.sql]

-- text statt varchar(n):
-- "There is no performance difference among these three types, apart from a few extra CPU cycles
-- to check the length when storing into a length-constrained column"
-- ggf. CHECK(char_length(nachname) <= 255)

-- https://www.postgresql.org/docs/current/sql-createtable.html
-- https://www.postgresql.org/docs/current/datatype.html
CREATE TABLE IF NOT EXISTS standort (
    id           uuid PRIMARY KEY USING INDEX TABLESPACE veranstalterspace,
    beschreibung text,
    ort          text NOT NULL,
    strasse      text NOT NULL,
    plz          text NOT NULL CHECK (plz ~ '^\d{5}$')
    ) TABLESPACE veranstalterspace;

-- https://www.postgresql.org/docs/current/datatype-enum.html
-- @JdbcType(PostgreSQLEnumJdbcType.class) statt @Enumerated(STRING)
CREATE TYPE teilnehmer_type AS ENUM ('VORTRAGSHALTER', 'ZUHOERER', 'PRESSE');
CREATE TYPE ticket_type AS ENUM ('VIP', 'NORMAL');

-- SELECT json_query(k.tickets, '$' returning text)
-- FROM   veranstalter.veranstalter k

CREATE TABLE IF NOT EXISTS veranstalter (
    id            uuid PRIMARY KEY USING INDEX TABLESPACE veranstalterspace,
    version       INTEGER NOT NULL DEFAULT 0,
    name          text NOT NULL,
    geburtsdatum  date CHECK (geburtsdatum < current_date),
    email         text NOT NULL UNIQUE USING INDEX TABLESPACE veranstalterspace,
    telefon       text,
    website       text,
    username      text,
    password      text,
    standort_id   uuid NOT NULL UNIQUE REFERENCES standort,
    erzeugt       timestamp NOT NULL ,
    aktualisiert  timestamp NOT NULL
    ) TABLESPACE veranstalterspace;

CREATE TABLE IF NOT EXISTS teilnehmer (
    id              uuid PRIMARY KEY USING INDEX TABLESPACE veranstalterspace,
    vorname         text NOT NULL,
    nachname        text NOT NULL,
    tickets         ticket_type NOT NULL,
    teilnehmer_type teilnehmer_type NOT NULL,
    veranstalter_id uuid REFERENCES veranstalter
) TABLESPACE veranstalterspace;
