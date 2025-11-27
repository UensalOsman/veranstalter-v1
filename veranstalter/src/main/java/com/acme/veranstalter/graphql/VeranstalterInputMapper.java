package com.acme.veranstalter.graphql;

import com.acme.veranstalter.entity.Standort;
import com.acme.veranstalter.entity.Teilnehmer;
import com.acme.veranstalter.entity.Veranstalter;
import org.mapstruct.AnnotateWith;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import static org.mapstruct.NullValueMappingStrategy.RETURN_DEFAULT;

/// Mapper zwischen Entity-Klassen. Siehe
/// `build\generated\sources\annotationProcessor\java\...\VeranstalterInputMapperImpl.java.`
@Mapper(nullValueIterableMappingStrategy = RETURN_DEFAULT, componentModel = "spring")
@AnnotateWith(ExcludeFromJacocoGeneratedReport.class)
interface VeranstalterInputMapper {
    /// Ein KundeInput-Objekt in ein Objekt für Veranstalter konvertieren.
    ///
    /// @param input KundeInput ohne ID, version, erzeugt, aktualisiert, interesseStr
    /// @return Konvertiertes Veranstalter-Objekt mit null als ID
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "erzeugt", ignore = true)
    @Mapping(target = "aktualisiert", ignore = true)
    @Mapping(target = "teilnehmer", source = "teilnehmerTypes")
    Veranstalter toVeranstalter(VeranstalterInput input);

    /// Ein AdresseInput-Objekt in ein Objekt für Adresse konvertieren.
    ///
    /// @param input AdresseInput ohne ID und veranstalter
    /// @return Konvertiertes Adresse-Objekt mit null als ID
    @Mapping(target = "id", ignore = true)
    Standort toStandort(StandortInput input);

    /// Ein RechnungInput-Objekt in ein Objekt für Teilnehmer konvertieren.
    ///
    /// @param input RechnungInput-Objekt ohne ID und veranstalter
    /// @return Konvertiertes Teilnehmer-Objekt mit null als ID
    @Mapping(target = "id", ignore = true)
    Teilnehmer toTeilnehmer(TeilnehmerInput input);
}
