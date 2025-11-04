package com.catequese.specification;

import com.catequese.entity.Matricula;
import com.catequese.entity.Turma;
import org.springframework.data.jpa.domain.Specification;

import javax.persistence.criteria.Join;
import javax.persistence.criteria.JoinType;

/**
 * Specifications para filtros avançados de Matrícula.
 * Utiliza JPA Criteria API para construir queries dinâmicas.
 * 
 * @author Sistema Catequese
 */
public class MatriculaSpecification {

    /**
     * Filtra apenas matrículas ativas (não soft deleted).
     * 
     * @return Specification para matrículas ativas
     */
    public static Specification<Matricula> ativa() {
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.isTrue(root.get("ativo"));
    }

    /**
     * Filtra matrículas por centro.
     * 
     * @param centroId ID do centro
     * @return Specification para filtro por centro
     */
    public static Specification<Matricula> porCentro(Long centroId) {
        return (root, query, criteriaBuilder) -> {
            if (centroId == null) {
                return criteriaBuilder.conjunction();
            }
            
            Join<Matricula, Turma> turmaJoin = root.join("turma", JoinType.LEFT);
            
            return criteriaBuilder.equal(turmaJoin.get("centro").get("id"), centroId);
        };
    }

    /**
     * Filtra matrículas por etapa.
     * 
     * @param etapaId ID da etapa
     * @return Specification para filtro por etapa
     */
    public static Specification<Matricula> porEtapa(Long etapaId) {
        return (root, query, criteriaBuilder) -> {
            if (etapaId == null) {
                return criteriaBuilder.conjunction();
            }
            
            return criteriaBuilder.equal(root.get("etapa").get("id"), etapaId);
        };
    }

    /**
     * Filtra matrículas por ano letivo.
     * 
     * @param anoLetivoId ID do ano letivo
     * @return Specification para filtro por ano letivo
     */
    public static Specification<Matricula> porAnoLetivo(Long anoLetivoId) {
        return (root, query, criteriaBuilder) -> {
            if (anoLetivoId == null) {
                return criteriaBuilder.conjunction();
            }
            
            return criteriaBuilder.equal(root.get("anoLetivo").get("id"), anoLetivoId);
        };
    }

    /**
     * Filtra matrículas por estado.
     * 
     * @param estado Estado da matrícula
     * @return Specification para filtro por estado
     */
    public static Specification<Matricula> porEstado(String estado) {
        return (root, query, criteriaBuilder) -> {
            if (estado == null || estado.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            
            return criteriaBuilder.equal(root.get("estado"), estado);
        };
    }

    /**
     * Filtra matrículas por catecúmeno.
     * 
     * @param catecumenoId ID do catecúmeno
     * @return Specification para filtro por catecúmeno
     */
    public static Specification<Matricula> porCatecumeno(Long catecumenoId) {
        return (root, query, criteriaBuilder) -> {
            if (catecumenoId == null) {
                return criteriaBuilder.conjunction();
            }
            
            return criteriaBuilder.equal(root.get("catecumeno").get("id"), catecumenoId);
        };
    }

    /**
     * Filtra matrículas pendentes.
     * 
     * @return Specification para matrículas pendentes
     */
    public static Specification<Matricula> pendentes() {
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.equal(root.get("estado"), "PENDENTE");
    }

    /**
     * Filtra matrículas confirmadas.
     * 
     * @return Specification para matrículas confirmadas
     */
    public static Specification<Matricula> confirmadas() {
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.equal(root.get("estado"), "CONFIRMADA");
    }

    /**
     * Filtra matrículas aprovadas.
     * 
     * @return Specification para matrículas aprovadas
     */
    public static Specification<Matricula> aprovadas() {
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.equal(root.get("estado"), "APROVADA");
    }

    /**
     * Filtra matrículas intensivas.
     * 
     * @return Specification para matrículas intensivas
     */
    public static Specification<Matricula> intensivas() {
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.isTrue(root.get("intensivo"));
    }

    /**
     * Filtra matrículas com taxa de presença abaixo do limite.
     * 
     * @param taxaMinima Taxa mínima de presença
     * @return Specification para filtro por taxa de presença
     */
    public static Specification<Matricula> comTaxaPresencaAbaixo(Double taxaMinima) {
        return (root, query, criteriaBuilder) -> {
            if (taxaMinima == null) {
                return criteriaBuilder.conjunction();
            }
            
            return criteriaBuilder.lessThan(root.get("taxaPresenca"), taxaMinima);
        };
    }

    /**
     * Filtra matrículas sem turma atribuída.
     * 
     * @return Specification para matrículas sem turma
     */
    public static Specification<Matricula> semTurma() {
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.isNull(root.get("turma"));
    }

    /**
     * Filtra matrículas por período de criação.
     * 
     * @param dataInicio Data de início
     * @param dataFim Data de fim
     * @return Specification para filtro por período
     */
    public static Specification<Matricula> porPeriodo(java.time.LocalDate dataInicio, java.time.LocalDate dataFim) {
        return (root, query, criteriaBuilder) -> {
            if (dataInicio == null && dataFim == null) {
                return criteriaBuilder.conjunction();
            }
            
            if (dataInicio != null && dataFim != null) {
                return criteriaBuilder.between(root.get("dataMatricula"), dataInicio, dataFim);
            } else if (dataInicio != null) {
                return criteriaBuilder.greaterThanOrEqualTo(root.get("dataMatricula"), dataInicio);
            } else {
                return criteriaBuilder.lessThanOrEqualTo(root.get("dataMatricula"), dataFim);
            }
        };
    }
}