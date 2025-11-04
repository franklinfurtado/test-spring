package com.catequese.entity;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * Entidade que representa um Ano Letivo.
 * 
 * @author Sistema Catequese
 */
@Entity
@Table(name = "anos_letivos")
public class AnoLetivo extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Ano de início é obrigatório")
    @Column(name = "ano_inicio", nullable = false)
    private Integer anoInicio;

    @NotNull(message = "Ano de fim é obrigatório")
    @Column(name = "ano_fim", nullable = false)
    private Integer anoFim;

    @Size(max = 100, message = "Descrição deve ter no máximo 100 caracteres")
    @Column(name = "descricao")
    private String descricao;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo = false; // Apenas um ativo por vez

    // Constructors
    public AnoLetivo() {}

    public AnoLetivo(Integer anoInicio, Integer anoFim) {
        this.anoInicio = anoInicio;
        this.anoFim = anoFim;
        this.descricao = "Ano Letivo " + anoInicio + "/" + anoFim;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getAnoInicio() {
        return anoInicio;
    }

    public void setAnoInicio(Integer anoInicio) {
        this.anoInicio = anoInicio;
    }

    public Integer getAnoFim() {
        return anoFim;
    }

    public void setAnoFim(Integer anoFim) {
        this.anoFim = anoFim;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    @Override
    public String toString() {
        return "AnoLetivo{" +
                "id=" + id +
                ", anoInicio=" + anoInicio +
                ", anoFim=" + anoFim +
                ", descricao='" + descricao + '\'' +
                ", ativo=" + ativo +
                '}';
    }
}