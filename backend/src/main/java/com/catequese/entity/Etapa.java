package com.catequese.entity;

import javax.persistence.*;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * Entidade que representa uma Etapa Catequética.
 * 
 * @author Sistema Catequese
 */
@Entity
@Table(name = "etapas")
public class Etapa extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nome da etapa é obrigatório")
    @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres")
    @Column(name = "nome", nullable = false, unique = true)
    private String nome;

    @NotNull(message = "Idade mínima é obrigatória")
    @Min(value = 0, message = "Idade mínima deve ser maior ou igual a 0")
    @Column(name = "idade_minima", nullable = false)
    private Integer idadeMinima;

    @NotNull(message = "Idade máxima é obrigatória")
    @Min(value = 0, message = "Idade máxima deve ser maior ou igual a 0")
    @Column(name = "idade_maxima", nullable = false)
    private Integer idadeMaxima;

    @NotNull(message = "Ordem sequencial é obrigatória")
    @Column(name = "ordem_sequencial", nullable = false, unique = true)
    private Integer ordemSequencial;

    @Column(name = "descricao", columnDefinition = "TEXT")
    private String descricao;

    @Size(max = 7, message = "Cor deve ter no máximo 7 caracteres")
    @Column(name = "cor_hex")
    private String corHex = "#4A5FAD";

    @Column(name = "ativa", nullable = false)
    private Boolean ativa = true;

    // Constructors
    public Etapa() {}

    public Etapa(String nome, Integer idadeMinima, Integer idadeMaxima, Integer ordemSequencial) {
        this.nome = nome;
        this.idadeMinima = idadeMinima;
        this.idadeMaxima = idadeMaxima;
        this.ordemSequencial = ordemSequencial;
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

    public Integer getIdadeMinima() {
        return idadeMinima;
    }

    public void setIdadeMinima(Integer idadeMinima) {
        this.idadeMinima = idadeMinima;
    }

    public Integer getIdadeMaxima() {
        return idadeMaxima;
    }

    public void setIdadeMaxima(Integer idadeMaxima) {
        this.idadeMaxima = idadeMaxima;
    }

    public Integer getOrdemSequencial() {
        return ordemSequencial;
    }

    public void setOrdemSequencial(Integer ordemSequencial) {
        this.ordemSequencial = ordemSequencial;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getCorHex() {
        return corHex;
    }

    public void setCorHex(String corHex) {
        this.corHex = corHex;
    }

    public Boolean getAtiva() {
        return ativa;
    }

    public void setAtiva(Boolean ativa) {
        this.ativa = ativa;
    }

    // Métodos alternativos para compatibilidade
    public void setAtivo(boolean ativo) {
        this.ativa = ativo;
    }

    public Boolean getIntensivo() {
        // TODO: Implementar lógica de etapa intensiva
        return false;
    }

    @Override
    public String toString() {
        return "Etapa{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", idadeMinima=" + idadeMinima +
                ", idadeMaxima=" + idadeMaxima +
                ", ordemSequencial=" + ordemSequencial +
                ", ativa=" + ativa +
                '}';
    }
}