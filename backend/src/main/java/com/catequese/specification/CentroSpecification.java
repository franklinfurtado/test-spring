package com.catequese.specification;

import com.catequese.entity.Centro;
import org.springframework.data.jpa.domain.Specification;

/**
 * Especificações para filtros avançados de Centro.
 * 
 * @author Sistema Catequese
 */
public class CentroSpecification {

    /**
     * Filtro para registos não soft deleted.
     */
    public static Specification<Centro> notSoftDeleted() {
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.equal(root.get("softDelete"), false);
    }

    /**
     * Filtro por nome contendo texto (case insensitive).
     */
    public static Specification<Centro> nomeContains(String nome) {
        return (root, query, criteriaBuilder) -> {
            if (nome == null || nome.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("nome")), 
                "%" + nome.toLowerCase() + "%"
            );
        };
    }

    /**
     * Filtro por coordenador.
     */
    public static Specification<Centro> coordenadorEquals(Long coordenadorId) {
        return (root, query, criteriaBuilder) -> {
            if (coordenadorId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("coordenadorId"), coordenadorId);
        };
    }

    /**
     * Filtro por status ativo.
     */
    public static Specification<Centro> ativoEquals(Boolean ativo) {
        return (root, query, criteriaBuilder) -> {
            if (ativo == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("ativo"), ativo);
        };
    }

    /**
     * Filtro por morada contendo texto.
     */
    public static Specification<Centro> moradaContains(String morada) {
        return (root, query, criteriaBuilder) -> {
            if (morada == null || morada.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("morada")), 
                "%" + morada.toLowerCase() + "%"
            );
        };
    }

    /**
     * Filtro por email contendo texto.
     */
    public static Specification<Centro> emailContains(String email) {
        return (root, query, criteriaBuilder) -> {
            if (email == null || email.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("email")), 
                "%" + email.toLowerCase() + "%"
            );
        };
    }

    /**
     * Filtro por telefone contendo texto.
     */
    public static Specification<Centro> telefoneContains(String telefone) {
        return (root, query, criteriaBuilder) -> {
            if (telefone == null || telefone.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(root.get("telefone"), "%" + telefone + "%");
        };
    }
}