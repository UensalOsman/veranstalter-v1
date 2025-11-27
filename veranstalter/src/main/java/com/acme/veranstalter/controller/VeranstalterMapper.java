package com.acme.veranstalter.controller;

import com.acme.veranstalter.entity.Standort;
import com.acme.veranstalter.entity.Teilnehmer;
import com.acme.veranstalter.entity.Veranstalter;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import static org.mapstruct.NullValueMappingStrategy.RETURN_DEFAULT;

/// Mapper
@Mapper(nullValueIterableMappingStrategy = RETURN_DEFAULT, componentModel = "spring")
interface VeranstalterMapper {
    /// Ein DTO-Objekt von [VeranstalterDTO] in ein Objekt für ein neues [Veranstalter]-Objekt konvertieren.
    ///
    /// @param dto DTO-Objekt für VeranstalterDTO ohne ID, version, erzeugt, aktualisiert, teilnehmerStr, username
    /// @return Konvertiertes Veranstalter-Objekt mit null als ID

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "erzeugt", ignore = true)
    @Mapping(target = "aktualisiert", ignore = true)
    @Mapping(target = "teilnehmer", source = "teilnehmerTypes")
    Veranstalter toVeranstalter(VeranstalterDTO dto);

    /// Ein DTO-Objekt von [StandortDTO] in ein Objekt für [Standort] konvertieren.
    ///
    /// @param dto DTO-Objekt für StandortDTO ohne ID
    /// @return Konvertiertes Standort-Objekt
    @Mapping(target = "id", ignore = true)
    Standort toStandort(StandortDTO dto);

    /// Ein DTO-Objekt von [TeilnehmerDTO] in ein Objekt für [Teilnehmer] konvertieren.
    ///
    /// @param dto DTO-Objekt für TeilnehmerDTO ohne ID und teilnehmerType
    /// @return Konvertiertes Teilnehmer-Objekt
    @Mapping(target = "id", ignore = true)
    Teilnehmer toTeilnehmer(TeilnehmerDTO dto);
}
