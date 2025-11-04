package com.catequese.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * DTO para Etapa Catequética.
 * 
 * @author Sistema Catequese
 */
@Schema(description = "Etapa Catequética")
public class EtapaDTO {

    @Schema(description = "ID da etapa", example = "1")
    private Long id;

    @NotBlank(message = "Nome da etapa é obrigatório")
    @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres")
    @Schema(description = "Nome da etapa", example = "Primeira Comunhão", required = true)
    private String nome;

    @NotNull(message = "Idade mínima é obrigatória")
    @Min(value = 0, message = "Idade mínima deve ser maior ou igual a 0")
    @Schema(description = "Idade mínima para a etapa", example = "8", required = true)
    private Integer idadeMinima;

    @NotNull(message = "Idade máxima é obrigatória")
    @Min(value = 0, message = "Idade máxima deve ser maior ou igual a 0")
    @Schema(description = "Idade máxima para a etapa", example = "10", required = true)
    private Integer idadeMaxima;

    @NotNull(message = "Ordem sequencial é obrigatória")
    @Schema(description = "Ordem sequencial da etapa", example = "2", required = true)
    private Integer ordemSequencial;

    @Schema(description = "Descrição da etapa", example = "Preparação para receber a Primeira Comunhão")
    private String descricao;

    @Size(max = 7, message = "Cor deve ter no máximo 7 caracteres")
    @Schema(description = "Cor em hexadecimal para UI", example = "#87CEEB")
    private String corHex;

    @Schema(description = "Se a etapa está ativa", example = "true")
    private Boolean ativa;

    @Schema(description = "Data de criação", example = "2024-01-15T10:30:00")
    private LocalDateTime createdAt;

    @Schema(description = "Data de atualização", example = "2024-02-01T14:20:00")
    private LocalDateTime updatedAt;

    @Schema(description = "Total de matrículas nesta etapa", example = "25")
    private Integer totalMatriculas;

    @Schema(description = "Total de turmas nesta etapa", example = "3")
    private Integer totalTurmas;

    // Constructors
    public EtapaDTO() {}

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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Integer getTotalMatriculas() {
        return totalMatriculas;
    }

    public void setTotalMatriculas(Integer totalMatriculas) {
        this.totalMatriculas = totalMatriculas;
    }

    public Integer getTotalTurmas() {
        return totalTurmas;
    }

    public void setTotalTurmas(Integer totalTurmas) {
        this.totalTurmas = totalTurmas;
    }
}