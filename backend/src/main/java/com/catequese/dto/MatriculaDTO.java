package com.catequese.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO para transferência de dados de Matrícula.
 * 
 * @author Sistema Catequese
 */
@Schema(description = "Dados da matrícula")
public class MatriculaDTO {

    @Schema(description = "ID da matrícula", example = "1")
    private Long id;

    @NotNull(message = "Catecúmeno é obrigatório")
    @Schema(description = "ID do catecúmeno", example = "1")
    private Long catecumenoId;

    @Schema(description = "Nome do catecúmeno", example = "João Silva")
    private String catecumenoNome;

    @NotNull(message = "Etapa é obrigatória")
    @Schema(description = "ID da etapa", example = "2")
    private Long etapaId;

    @Schema(description = "Nome da etapa", example = "Primeira Comunhão")
    private String etapaNome;

    @NotNull(message = "Ano letivo é obrigatório")
    @Schema(description = "ID do ano letivo", example = "1")
    private Long anoLetivoId;

    @Schema(description = "Descrição do ano letivo", example = "2024/2025")
    private String anoLetivoDescricao;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "Data da matrícula", example = "2024-09-01")
    private LocalDate dataMatricula;

    @Schema(description = "Estado da matrícula", example = "CONFIRMADA", 
            allowableValues = {"PENDENTE", "CONFIRMADA", "CANCELADA", "APROVADA", "REPROVADA"})
    private String estado = "PENDENTE";

    @Schema(description = "Observações sobre a matrícula")
    private String observacoes;

    @Schema(description = "Indica se é matrícula intensiva", example = "false")
    private Boolean intensivo = false;

    @Schema(description = "Taxa de presença (%)", example = "85.5")
    private Double taxaPresenca;

    @Schema(description = "Número total de presenças", example = "25")
    private Integer totalPresencas;

    @Schema(description = "Número total de faltas", example = "5")
    private Integer totalFaltas;

    @Schema(description = "Indica se a matrícula está ativa", example = "true")
    private Boolean ativo = true;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Data de criação do registo")
    private LocalDateTime dataCriacao;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Data da última atualização")
    private LocalDateTime dataAtualizacao;

    // Constructors
    public MatriculaDTO() {}

    public MatriculaDTO(Long catecumenoId, Long etapaId, Long anoLetivoId) {
        this.catecumenoId = catecumenoId;
        this.etapaId = etapaId;
        this.anoLetivoId = anoLetivoId;
        this.dataMatricula = LocalDate.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCatecumenoId() {
        return catecumenoId;
    }

    public void setCatecumenoId(Long catecumenoId) {
        this.catecumenoId = catecumenoId;
    }

    public String getCatecumenoNome() {
        return catecumenoNome;
    }

    public void setCatecumenoNome(String catecumenoNome) {
        this.catecumenoNome = catecumenoNome;
    }

    public Long getEtapaId() {
        return etapaId;
    }

    public void setEtapaId(Long etapaId) {
        this.etapaId = etapaId;
    }

    public String getEtapaNome() {
        return etapaNome;
    }

    public void setEtapaNome(String etapaNome) {
        this.etapaNome = etapaNome;
    }

    public Long getAnoLetivoId() {
        return anoLetivoId;
    }

    public void setAnoLetivoId(Long anoLetivoId) {
        this.anoLetivoId = anoLetivoId;
    }

    public String getAnoLetivoDescricao() {
        return anoLetivoDescricao;
    }

    public void setAnoLetivoDescricao(String anoLetivoDescricao) {
        this.anoLetivoDescricao = anoLetivoDescricao;
    }

    public LocalDate getDataMatricula() {
        return dataMatricula;
    }

    public void setDataMatricula(LocalDate dataMatricula) {
        this.dataMatricula = dataMatricula;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public Boolean getIntensivo() {
        return intensivo;
    }

    public void setIntensivo(Boolean intensivo) {
        this.intensivo = intensivo;
    }

    public Double getTaxaPresenca() {
        return taxaPresenca;
    }

    public void setTaxaPresenca(Double taxaPresenca) {
        this.taxaPresenca = taxaPresenca;
    }

    public Integer getTotalPresencas() {
        return totalPresencas;
    }

    public void setTotalPresencas(Integer totalPresencas) {
        this.totalPresencas = totalPresencas;
    }

    public Integer getTotalFaltas() {
        return totalFaltas;
    }

    public void setTotalFaltas(Integer totalFaltas) {
        this.totalFaltas = totalFaltas;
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
        return "MatriculaDTO{" +
                "id=" + id +
                ", catecumenoNome='" + catecumenoNome + '\'' +
                ", etapaNome='" + etapaNome + '\'' +
                ", anoLetivoDescricao='" + anoLetivoDescricao + '\'' +
                ", estado='" + estado + '\'' +
                ", intensivo=" + intensivo +
                ", taxaPresenca=" + taxaPresenca +
                '}';
    }
}