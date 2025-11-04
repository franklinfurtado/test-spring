package com.catequese.specification;

import com.catequese.entity.Etapa;
import org.springframework.data.jpa.domain.Specification;

/**
 * Specifications para filtros avançados de Etapa.
 * Utiliza JPA Criteria API para construir queries dinâmicas.
 * 
 * @author Sistema Catequese
 */
public class EtapaSpecification {

    /**
     * Filtra apenas etapas ativas.
     * 
     * @return Specification para etapas ativas
     */
    public static Specification<Etapa> ativa() {
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.isTrue(root.get("ativo"));
    }

    /**
     * Filtra etapas por nome (busca parcial, case insensitive).
     * 
     * @param nome Nome a buscar
     * @return Specification para filtro por nome
     */
    public static Specification<Etapa> porNome(String nome) {
        return (root, query, criteriaBuilder) -> {
            if (nome == null || nome.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            
            String nomePattern = "%" + nome.toLowerCase() + "%";
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("nome")), 
                nomePattern
            );
        };
    }

    /**
     * Filtra etapas por idade mínima.
     * 
     * @param idadeMin Idade mínima
     * @return Specification para filtro por idade mínima
     */
    public static Specification<Etapa> porIdadeMinima(Integer idadeMin) {
        return (root, query, criteriaBuilder) -> {
            if (idadeMin == null) {
                return criteriaBuilder.conjunction();
            }
            
            return criteriaBuilder.lessThanOrEqualTo(root.get("idadeMinima"), idadeMin);
        };
    }

    /**
     * Filtra etapas por idade máxima.
     * 
     * @param idadeMax Idade máxima
     * @return Specification para filtro por idade máxima
     */
    public static Specification<Etapa> porIdadeMaxima(Integer idadeMax) {
        return (root, query, criteriaBuilder) -> {
            if (idadeMax == null) {
                return criteriaBuilder.conjunction();
            }
            
            return criteriaBuilder.greaterThanOrEqualTo(root.get("idadeMaxima"), idadeMax);
        };
    }

    /**
     * Filtra etapas por faixa etária compatível.
     * 
     * @param idade Idade específica
     * @return Specification para etapas compatíveis com a idade
     */
    public static Specification<Etapa> compativel(Integer idade) {
        return (root, query, criteriaBuilder) -> {
            if (idade == null) {
                return criteriaBuilder.conjunction();
            }
            
            return criteriaBuilder.or(
                // Etapas intensivas (sem restrição de idade)
                criteriaBuilder.isTrue(root.get("intensivo")),
                // Etapas normais dentro da faixa etária
                criteriaBuilder.and(
                    criteriaBuilder.lessThanOrEqualTo(root.get("idadeMinima"), idade),
                    criteriaBuilder.greaterThanOrEqualTo(root.get("idadeMaxima"), idade)
                )
            );
        };
    }

    /**
     * Filtra etapas intensivas.
     * 
     * @param intensivo true para apenas intensivas, false para apenas normais, null para todas
     * @return Specification para filtro por tipo intensivo
     */
    public static Specification<Etapa> intensiva(Boolean intensivo) {
        return (root, query, criteriaBuilder) -> {
            if (intensivo == null) {
                return criteriaBuilder.conjunction();
            }
            
            if (intensivo) {
                return criteriaBuilder.isTrue(root.get("intensivo"));
            } else {
                return criteriaBuilder.isFalse(root.get("intensivo"));
            }
        };
    }

    /**
     * Filtra etapas por ordem sequencial.
     * 
     * @param ordem Ordem sequencial
     * @return Specification para filtro por ordem
     */
    public static Specification<Etapa> porOrdem(Integer ordem) {
        return (root, query, criteriaBuilder) -> {
            if (ordem == null) {
                return criteriaBuilder.conjunction();
            }
            
            return criteriaBuilder.equal(root.get("ordemSequencial"), ordem);
        };
    }

    /**
     * Filtra etapas por faixa de ordem sequencial.
     * 
     * @param ordemMin Ordem mínima
     * @param ordemMax Ordem máxima
     * @return Specification para filtro por faixa de ordem
     */
    public static Specification<Etapa> porFaixaOrdem(Integer ordemMin, Integer ordemMax) {
        return (root, query, criteriaBuilder) -> {
            if (ordemMin == null && ordemMax == null) {
                return criteriaBuilder.conjunction();
            }
            
            if (ordemMin != null && ordemMax != null) {
                return criteriaBuilder.between(root.get("ordemSequencial"), ordemMin, ordemMax);
            } else if (ordemMin != null) {
                return criteriaBuilder.greaterThanOrEqualTo(root.get("ordemSequencial"), ordemMin);
            } else {
                return criteriaBuilder.lessThanOrEqualTo(root.get("ordemSequencial"), ordemMax);
            }
        };
    }

    /**
     * Filtra etapas que requerem sacramento específico.
     * 
     * @param sacramentoId ID do sacramento pré-requisito
     * @return Specification para etapas que requerem o sacramento
     */
    public static Specification<Etapa> comPreRequisitoSacramento(Long sacramentoId) {
        return (root, query, criteriaBuilder) -> {
            if (sacramentoId == null) {
                return criteriaBuilder.conjunction();
            }
            
            // TODO: Implementar quando houver tabela de pré-requisitos
            return criteriaBuilder.conjunction();
        };
    }

    /**
     * Filtra etapas disponíveis para matrícula (ativas e não arquivadas).
     * 
     * @return Specification para etapas disponíveis
     */
    public static Specification<Etapa> disponivelParaMatricula() {
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.and(
                criteriaBuilder.isTrue(root.get("ativo")),
                criteriaBuilder.isFalse(root.get("arquivada"))
            );
    }
}