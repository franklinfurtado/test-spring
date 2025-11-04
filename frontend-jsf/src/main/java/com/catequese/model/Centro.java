package com.catequese.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Modelo de dados para Centro de Catequese (frontend).
 * Espelha a entidade do backend para comunicação via REST.
 * 
 * @author Sistema Catequese
 */
public class Centro implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String nome;
    private String morada;
    private Long coordenadorId;
    private Boolean ativo = true;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;

    // Constructors
    public Centro() {}

    public Centro(String nome, String morada, Long coordenadorId) {
        this.nome = nome;
        this.morada = morada;
        this.coordenadorId = coordenadorId;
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

    public String getMorada() {
        return morada;
    }

    public void setMorada(String morada) {
        this.morada = morada;
    }

    public Long getCoordenadorId() {
        return coordenadorId;
    }

    public void setCoordenadorId(Long coordenadorId) {
        this.coordenadorId = coordenadorId;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public LocalDateTime getDataAtualizacao() {
        return dataAtualizacao;
    }

    public void setDataAtualizacao(LocalDateTime dataAtualizacao) {
        this.dataAtualizacao = dataAtualizacao;
    }

    @Override
    public String toString() {
        return "Centro{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", morada='" + morada + '\'' +
                ", coordenadorId=" + coordenadorId +
                ", ativo=" + ativo +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Centro centro = (Centro) o;

        return id != null ? id.equals(centro.id) : centro.id == null;
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}