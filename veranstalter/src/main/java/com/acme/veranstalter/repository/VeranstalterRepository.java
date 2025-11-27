package com.acme.veranstalter.repository;

import com.acme.veranstalter.entity.Veranstalter;
import java.util.Optional;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import static com.acme.veranstalter.entity.Veranstalter.STANDORT_GRAPH;
import static com.acme.veranstalter.entity.Veranstalter.STANDORT_TEILNEHMER_GRAPH;

/// Repository für den DB-Zugriff bei Veranstaltern.

public interface VeranstalterRepository extends JpaRepository<Veranstalter, UUID>,
    JpaSpecificationExecutor<Veranstalter> {
    @EntityGraph(STANDORT_GRAPH)
    @Override
    Page<Veranstalter> findAll(Pageable pageable);

    @EntityGraph(STANDORT_GRAPH)
    @Override
    Page<Veranstalter> findAll(@Nullable Specification<Veranstalter> spec, Pageable pageable);

    @EntityGraph(STANDORT_GRAPH)
    @Override
    Optional<Veranstalter> findById(UUID id);

    /// Veranstalter einschließlich Rechnungen anhand der ID suchen.
    ///
    /// @param id Veranstalter ID
    /// @return Gefundener Veranstalter oder null
    @Query("""
        SELECT DISTINCT k
        FROM     #{#entityName} k
        WHERE    k.id = :id
        """)
    @EntityGraph(STANDORT_TEILNEHMER_GRAPH)
    @Nullable
    Veranstalter findByIdFetchTeilnehmer(UUID id);

    /// Veranstalter zu gegebener E-Mail-Adresse aus der DB ermitteln.
    ///
    /// @param email E-Mail-Adresse für die Suche
    /// @return Optional mit dem gefundenen Veranstalter oder leeres Optional
    @Query("""
        SELECT v
        FROM   #{#entityName} v
        WHERE  lower(v.email) LIKE concat(lower(:email), '%')
        """)
    @EntityGraph(STANDORT_GRAPH)
    @Nullable
    Veranstalter findByEmail(String email);

    /// Abfrage, ob es einen Veranstalter mit gegebener E-Mail-Adresse gibt.
    ///
    /// @param email E-Mail-Adresse für die Suche
    /// @return true, falls es einen solchen Veranstalter gibt, sonst false
    @SuppressWarnings("BooleanMethodNameMustStartWithQuestion")
    boolean existsByEmail(String email);

    /// Veranstaltern anhand des Names suchen.
    ///
    /// @param name Der (Teil-) Name der gesuchten Veranstalter
    /// @param pageable Seitennummerierung mit Spring Data.
    /// @return Die gefundenen Veranstalter oder eine leere Collection
    @Query("""
        SELECT   v
        FROM     #{#entityName} v
        WHERE    lower(v.name) LIKE '%' || lower(:name) || '%'
        ORDER BY v.name
        """)
    @EntityGraph(STANDORT_GRAPH)
    Page<Veranstalter> findByName(CharSequence name, Pageable pageable);

    /// Abfrage, welche Name es zu einem Präfix gibt.
    ///
    /// @param prefix Name-Präfix.
    /// @param pageable Seitennummerierung mit Spring Data.
    /// @return Den passenden Namen oder eine leere Collection.
    @Query("""
        SELECT DISTINCT v.name
        FROM     #{#entityName} v
        WHERE    lower(v.name) LIKE concat(lower(:prefix), '%')
        ORDER BY v.name
        """)
    Page<String> findNameByPrefix(String prefix, Pageable pageable);
}
