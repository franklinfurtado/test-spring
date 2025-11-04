package com.catequese.mapper;

import com.catequese.dto.CatecumenoDTO;
import com.catequese.entity.Catecumeno;
import org.mapstruct.*;

/**
 * Mapper para conversão entre Catecumeno entity e DTO.
 * Utiliza MapStruct para geração automática de código.
 * 
 * @author Sistema Catequese
 */
@Mapper(componentModel = "spring", 
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CatecumenoMapper {

    /**
     * Converte entidade para DTO.
     * 
     * @param catecumeno Entidade
     * @return DTO
     */
    @Mapping(target = "idade", ignore = true) // Calculado no service
    CatecumenoDTO toDto(Catecumeno catecumeno);

    /**
     * Converte DTO para entidade.
     * 
     * @param catecumenoDTO DTO
     * @return Entidade
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    Catecumeno toEntity(CatecumenoDTO catecumenoDTO);

    /**
     * Atualiza entidade existente com dados do DTO.
     * 
     * @param catecumenoDTO DTO com dados atualizados
     * @param catecumeno Entidade existente
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    void updateEntityFromDto(CatecumenoDTO catecumenoDTO, @MappingTarget Catecumeno catecumeno);
}