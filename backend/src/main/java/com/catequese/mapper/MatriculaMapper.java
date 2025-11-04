package com.catequese.mapper;

import com.catequese.dto.MatriculaDTO;
import com.catequese.entity.Matricula;
import org.mapstruct.*;

/**
 * Mapper para conversão entre Matricula entity e DTO.
 * Utiliza MapStruct para geração automática de código.
 * 
 * @author Sistema Catequese
 */
@Mapper(componentModel = "spring", 
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MatriculaMapper {

    /**
     * Converte entidade para DTO.
     * 
     * @param matricula Entidade
     * @return DTO
     */
    @Mapping(target = "catecumenoId", source = "catecumeno.id")
    @Mapping(target = "catecumenoNome", source = "catecumeno.nome")
    @Mapping(target = "etapaId", source = "etapa.id")
    @Mapping(target = "etapaNome", source = "etapa.nome")
    @Mapping(target = "anoLetivoId", source = "anoLetivo.id")
    @Mapping(target = "anoLetivoDescricao", expression = "java(formatarAnoLetivo(matricula.getAnoLetivo()))")
    MatriculaDTO toDto(Matricula matricula);

    /**
     * Converte DTO para entidade.
     * 
     * @param matriculaDTO DTO
     * @return Entidade
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "catecumeno", ignore = true)
    @Mapping(target = "etapa", ignore = true)
    @Mapping(target = "anoLetivo", ignore = true)
    @Mapping(target = "centro", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    Matricula toEntity(MatriculaDTO matriculaDTO);

    /**
     * Atualiza entidade existente com dados do DTO.
     * 
     * @param matriculaDTO DTO com dados atualizados
     * @param matricula Entidade existente
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "catecumeno", ignore = true)
    @Mapping(target = "etapa", ignore = true)
    @Mapping(target = "anoLetivo", ignore = true)
    @Mapping(target = "centro", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    void updateEntityFromDto(MatriculaDTO matriculaDTO, @MappingTarget Matricula matricula);

    /**
     * Formata descrição do ano letivo.
     * 
     * @param anoLetivo Entidade ano letivo
     * @return Descrição formatada
     */
    default String formatarAnoLetivo(com.catequese.entity.AnoLetivo anoLetivo) {
        if (anoLetivo == null) {
            return null;
        }
        return anoLetivo.getAnoInicio() + "/" + anoLetivo.getAnoFim();
    }
}