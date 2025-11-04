package com.catequese.specification;

import com.catequese.entity.Catecumeno;
import com.catequese.entity.Matricula;
import com.catequese.entity.Turma;
import org.springframework.data.jpa.domain.Specification;

import javax.persistence.criteria.Join;
import javax.persistence.criteria.JoinType;
import javax.persistence.criteria.Root;
import javax.persistence.criteria.Subquery;
import java.time.LocalDate;

/**
 * Specifications para filtros avançados de Catecúmeno.
 * Utiliza JPA Criteria API para construir queries dinâmicas.
 * 
 * @author Sistema Catequese
 */
public class CatecumenoSpecification {

    /**
     * Filtra apenas catecúmenos ativos.
     * 
     * @return Specification para catecúmenos ativos
     */
    public static Specification<Catecumeno> ativo() {
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.isTrue(root.get("ativo"));
    }

    /**
     * Filtra catecúmenos por centro.
     * 
     * @param centroId ID do centro
     * @return Specification para filtro por centro
     */
    public static Specification<Catecumeno> porCentro(Long centroId) {
        return (root, query, criteriaBuilder) -> {
            if (centroId == null) {
                return criteriaBuilder.conjunction();
            }
            
            Join<Catecumeno, Matricula> matriculaJoin = root.join("matriculas", JoinType.INNER);
            Join<Matricula, Turma> turmaJoin = matriculaJoin.join("turma", JoinType.INNER);
            
            return criteriaBuilder.equal(turmaJoin.get("centro").get("id"), centroId);
        };
    }

    /**
     * Filtra catecúmenos por etapa.
     * 
     * @param etapaId ID da etapa
     * @return Specification para filtro por etapa
     */
    public static Specification<Catecumeno> porEtapa(Long etapaId) {
        return (root, query, criteriaBuilder) -> {
            if (etapaId == null) {
                return criteriaBuilder.conjunction();
            }
            
            Join<Catecumeno, Matricula> matriculaJoin = root.join("matriculas", JoinType.INNER);
            
            return criteriaBuilder.and(
                criteriaBuilder.equal(matriculaJoin.get("etapa").get("id"), etapaId),
                criteriaBuilder.isTrue(matriculaJoin.get("ativo"))
            );
        };
    }

    /**
     * Filtra catecúmenos por idade mínima.
     * 
     * @param idadeMin Idade mínima
     * @return Specification para filtro por idade mínima
     */
    public static Specification<Catecumeno> porIdadeMinima(Integer idadeMin) {
        return (root, query, criteriaBuilder) -> {
            if (idadeMin == null) {
                return criteriaBuilder.conjunction();
            }
            
            LocalDate dataMaxima = LocalDate.now().minusYears(idadeMin);
            return criteriaBuilder.lessThanOrEqualTo(root.get("dataNascimento"), dataMaxima);
        };
    }

    /**
     * Filtra catecúmenos por idade máxima.
     * 
     * @param idadeMax Idade máxima
     * @return Specification para filtro por idade máxima
     */
    public static Specification<Catecumeno> porIdadeMaxima(Integer idadeMax) {
        return (root, query, criteriaBuilder) -> {
            if (idadeMax == null) {
                return criteriaBuilder.conjunction();
            }
            
            LocalDate dataMinima = LocalDate.now().minusYears(idadeMax + 1).plusDays(1);
            return criteriaBuilder.greaterThanOrEqualTo(root.get("dataNascimento"), dataMinima);
        };
    }

    /**
     * Filtra catecúmenos por nome (busca parcial, case insensitive).
     * 
     * @param nome Nome a buscar
     * @return Specification para filtro por nome
     */
    public static Specification<Catecumeno> porNome(String nome) {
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
     * Filtra catecúmenos por ano letivo.
     * 
     * @param anoLetivoId ID do ano letivo
     * @return Specification para filtro por ano letivo
     */
    public static Specification<Catecumeno> porAnoLetivo(Long anoLetivoId) {
        return (root, query, criteriaBuilder) -> {
            if (anoLetivoId == null) {
                return criteriaBuilder.conjunction();
            }
            
            Join<Catecumeno, Matricula> matriculaJoin = root.join("matriculas", JoinType.INNER);
            
            return criteriaBuilder.and(
                criteriaBuilder.equal(matriculaJoin.get("anoLetivo").get("id"), anoLetivoId),
                criteriaBuilder.isTrue(matriculaJoin.get("ativo"))
            );
        };
    }

    /**
     * Filtra catecúmenos por nome do encarregado.
     * 
     * @param nomeEncarregado Nome do encarregado
     * @return Specification para filtro por encarregado
     */
    public static Specification<Catecumeno> porEncarregado(String nomeEncarregado) {
        return (root, query, criteriaBuilder) -> {
            if (nomeEncarregado == null || nomeEncarregado.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            
            String encarregadoPattern = "%" + nomeEncarregado.toLowerCase() + "%";
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("nomeEncarregado")), 
                encarregadoPattern
            );
        };
    }

    /**
     * Filtra catecúmenos sem matrícula ativa.
     * 
     * @param anoLetivoId ID do ano letivo
     * @return Specification para catecúmenos sem matrícula
     */
    public static Specification<Catecumeno> semMatricula(Long anoLetivoId) {
        return (root, query, criteriaBuilder) -> {
            if (anoLetivoId == null) {
                return criteriaBuilder.conjunction();
            }
            
            // Subquery para verificar se não existe matrícula ativa
            Subquery<Long> subquery = query.subquery(Long.class);
            Root<Matricula> matriculaRoot = subquery.from(Matricula.class);
            
            subquery.select(criteriaBuilder.literal(1L))
                   .where(
                       criteriaBuilder.equal(matriculaRoot.get("catecumeno"), root),
                       criteriaBuilder.equal(matriculaRoot.get("anoLetivo").get("id"), anoLetivoId),
                       criteriaBuilder.isTrue(matriculaRoot.get("ativo"))
                   );
            
            return criteriaBuilder.not(criteriaBuilder.exists(subquery));
        };
    }

    /**
     * Filtra catecúmenos com sacramento realizado.
     * 
     * @param sacramentoId ID do sacramento
     * @return Specification para catecúmenos com sacramento
     */
    public static Specification<Catecumeno> comSacramento(Long sacramentoId) {
        return (root, query, criteriaBuilder) -> {
            if (sacramentoId == null) {
                return criteriaBuilder.conjunction();
            }
            
            Join<Object, Object> sacramentosJoin = root.join("sacramentos", JoinType.INNER);
            return criteriaBuilder.equal(sacramentosJoin.get("sacramento").get("id"), sacramentoId);
        };
    }
}