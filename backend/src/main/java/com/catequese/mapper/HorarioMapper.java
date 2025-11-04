package com.catequese.mapper;

import com.catequese.dto.HorarioDTO;
import com.catequese.entity.Horario;
import org.mapstruct.*;

/**
 * Mapper para conversão entre Horario entity e DTO.
 * 
 * @author Sistema Catequese
 */
@Mapper(componentModel = "spring", 
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface HorarioMapper {

    /**
     * Converte entidade para DTO.
     */
    @Mapping(source = "createdAt", target = "dataCriacao")
    @Mapping(source = "updatedAt", target = "dataAtualizacao")
    HorarioDTO toDto(Horario horario);

    /**
     * Converte DTO para entidade.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    Horario toEntity(HorarioDTO horarioDTO);

    /**
     * Atualiza entidade existente com dados do DTO.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    void updateEntityFromDto(HorarioDTO horarioDTO, @MappingTarget Horario horario);
}