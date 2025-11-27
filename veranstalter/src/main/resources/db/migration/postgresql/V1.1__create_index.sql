-- Indexe mit pgAdmin auflisten: "Query Tool" verwenden mit
--  SELECT   tablename, indexname, indexdef, tablespace
--  FROM     pg_indexes
--  WHERE    schemaname = 'veranstalter'
--  ORDER BY tablename, indexname;

-- default: btree
-- https://www.postgresql.org/docs/current/sql-createindex.html

CREATE INDEX IF NOT EXISTS standort_plz_idx ON standort(plz) TABLESPACE veranstalterspace;
CREATE INDEX IF NOT EXISTS veranstalter_name_idx ON veranstalter(name) TABLESPACE veranstalterspace;
CREATE INDEX IF NOT EXISTS teilnehmer_veranstalter_id_idx ON teilnehmer(veranstalter_id) TABLESPACE veranstalterspace;
