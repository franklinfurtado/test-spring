package com.catequese.entity;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * Entidade que representa uma Permissão do sistema.
 * 
 * @author Sistema Catequese
 */
@Entity
@Table(name = "permissions")
public class Permission extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nome da permissão é obrigatório")
    @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres")
    @Column(name = "nome", nullable = false, unique = true)
    private String nome;

    @Size(max = 255, message = "Descrição deve ter no máximo 255 caracteres")
    @Column(name = "descricao")
    private String descricao;

    @NotBlank(message = "Recurso é obrigatório")
    @Size(max = 50, message = "Recurso deve ter no máximo 50 caracteres")
    @Column(name = "recurso", nullable = false)
    private String recurso;

    @NotBlank(message = "Ação é obrigatória")
    @Size(max = 50, message = "Ação deve ter no máximo 50 caracteres")
    @Column(name = "acao", nullable = false)
    private String acao;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    // Constructors
    public Permission() {}

    public Permission(String nome, String descricao, String recurso, String acao) {
        this.nome = nome;
        this.descricao = descricao;
        this.recurso = recurso;
        this.acao = acao;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getRecurso() {
        return recurso;
    }

    public void setRecurso(String recurso) {
        this.recurso = recurso;
    }

    public String getAcao() {
        return acao;
    }

    public void setAcao(String acao) {
        this.acao = acao;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    @Override
    public String toString() {
        return "Permission{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", recurso='" + recurso + '\'' +
                ", acao='" + acao + '\'' +
                ", ativo=" + ativo +
                '}';
    }
}