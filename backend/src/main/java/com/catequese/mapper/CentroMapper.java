package com.catequese.mapper;

import com.catequese.dto.CentroDTO;
import com.catequese.entity.Centro;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

/**
 * Mapper para conversão entre Centro e CentroDTO.
 * 
 * @author Sistema Catequese
 */
@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CentroMapper {

    @Mapping(source = "coordenador.nome", target = "coordenadorNome")
    @Mapping(source = "createdAt", target = "createdAt")
    @Mapping(source = "updatedAt", target = "updatedAt")
    CentroDTO toDTO(Centro centro);

    @Mapping(target = "coordenador", ignore = true)
    @Mapping(target = "salas", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "softDelete", ignore = true)
    Centro toEntity(CentroDTO centroDTO);

    List<CentroDTO> toDTOList(List<Centro> centros);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "coordenador", ignore = true)
    @Mapping(target = "salas", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "softDelete", ignore = true)
    void updateEntityFromDTO(CentroDTO centroDTO, @MappingTarget Centro centro);
}