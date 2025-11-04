package com.catequese.mapper;

import com.catequese.dto.EtapaDTO;
import com.catequese.entity.Etapa;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

/**
 * Mapper para conversão entre Etapa e EtapaDTO.
 * 
 * @author Sistema Catequese
 */
@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface EtapaMapper {

    @Mapping(source = "createdAt", target = "createdAt")
    @Mapping(source = "updatedAt", target = "updatedAt")
    EtapaDTO toDTO(Etapa etapa);

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "softDelete", ignore = true)
    Etapa toEntity(EtapaDTO etapaDTO);

    List<EtapaDTO> toDTOList(List<Etapa> etapas);

    // Método alternativo para compatibilidade (removido para evitar ambiguidade)

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "softDelete", ignore = true)
    void updateEntityFromDTO(EtapaDTO etapaDTO, @MappingTarget Etapa etapa);

    // Método alternativo para compatibilidade
    default void updateEntityFromDto(EtapaDTO etapaDTO, Etapa etapa) {
        updateEntityFromDTO(etapaDTO, etapa);
    }


}