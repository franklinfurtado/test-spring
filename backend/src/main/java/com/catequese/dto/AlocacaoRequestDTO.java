package com.catequese.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * DTO para parâmetros de alocação automática de turmas.
 * 
 * @author Sistema Catequese
 */
@Schema(description = "Parâmetros para alocação automática de turmas")
public class AlocacaoRequestDTO {

    @NotNull(message = "Centro é obrigatório")
    @Schema(description = "ID do centro", example = "1")
    private Long centroId;

    @NotNull(message = "Ano letivo é obrigatório")
    @Schema(description = "ID do ano letivo", example = "1")
    private Long anoLetivoId;

    @Schema(description = "IDs das etapas a alocar (vazio = todas)", example = "[1, 2, 3]")
    private List<Long> etapasIds;

    @Schema(description = "Capacidade máxima por turma", example = "25")
    private Integer capacidadeMaxima = 25;

    @Schema(description = "Capacidade mínima por turma", example = "8")
    private Integer capacidadeMinima = 8;

    @Schema(description = "Priorizar catequistas com etapa preferida", example = "true")
    private Boolean priorizarEtapaPreferida = true;

    @Schema(description = "Permitir turmas mistas (idades diferentes)", example = "false")
    private Boolean permitirTurmasMistas = false;

    @Schema(description = "Diferença máxima de idade em turmas mistas", example = "2")
    private Integer diferencaMaximaIdade = 2;

    @Schema(description = "Forçar realocação de turmas existentes", example = "false")
    private Boolean forcarRealocacao = false;

    @Schema(description = "Observações sobre a alocação")
    private String observacoes;

    // Constructors
    public AlocacaoRequestDTO() {}

    public AlocacaoRequestDTO(Long centroId, Long anoLetivoId) {
        this.centroId = centroId;
        this.anoLetivoId = anoLetivoId;
    }

    // Getters and Setters
    public Long getCentroId() {
        return centroId;
    }

    public void setCentroId(Long centroId) {
        this.centroId = centroId;
    }

    public Long getAnoLetivoId() {
        return anoLetivoId;
    }

    public void setAnoLetivoId(Long anoLetivoId) {
        this.anoLetivoId = anoLetivoId;
    }

    public List<Long> getEtapasIds() {
        return etapasIds;
    }

    public void setEtapasIds(List<Long> etapasIds) {
        this.etapasIds = etapasIds;
    }

    public Integer getCapacidadeMaxima() {
        return capacidadeMaxima;
    }

    public void setCapacidadeMaxima(Integer capacidadeMaxima) {
        this.capacidadeMaxima = capacidadeMaxima;
    }

    public Integer getCapacidadeMinima() {
        return capacidadeMinima;
    }

    public void setCapacidadeMinima(Integer capacidadeMinima) {
        this.capacidadeMinima = capacidadeMinima;
    }

    public Boolean getPriorizarEtapaPreferida() {
        return priorizarEtapaPreferida;
    }

    public void setPriorizarEtapaPreferida(Boolean priorizarEtapaPreferida) {
        this.priorizarEtapaPreferida = priorizarEtapaPreferida;
    }

    public Boolean getPermitirTurmasMistas() {
        return permitirTurmasMistas;
    }

    public void setPermitirTurmasMistas(Boolean permitirTurmasMistas) {
        this.permitirTurmasMistas = permitirTurmasMistas;
    }

    public Integer getDiferencaMaximaIdade() {
        return diferencaMaximaIdade;
    }

    public void setDiferencaMaximaIdade(Integer diferencaMaximaIdade) {
        this.diferencaMaximaIdade = diferencaMaximaIdade;
    }

    public Boolean getForcarRealocacao() {
        return forcarRealocacao;
    }

    public void setForcarRealocacao(Boolean forcarRealocacao) {
        this.forcarRealocacao = forcarRealocacao;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    @Override
    public String toString() {
        return "AlocacaoRequestDTO{" +
                "centroId=" + centroId +
                ", anoLetivoId=" + anoLetivoId +
                ", etapasIds=" + etapasIds +
                ", capacidadeMaxima=" + capacidadeMaxima +
                ", capacidadeMinima=" + capacidadeMinima +
                ", priorizarEtapaPreferida=" + priorizarEtapaPreferida +
                '}';
    }
}