package com.catequese.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * DTO para transferência de dados de Horário.
 * 
 * @author Sistema Catequese
 */
@Schema(description = "Dados do horário")
public class HorarioDTO {

    @Schema(description = "ID do horário", example = "1")
    private Long id;

    @NotBlank(message = "Dia da semana é obrigatório")
    @Schema(description = "Dia da semana", example = "SABADO", 
            allowableValues = {"SEGUNDA", "TERCA", "QUARTA", "QUINTA", "SEXTA", "SABADO", "DOMINGO"})
    private String diaSemana;

    @NotNull(message = "Hora de início é obrigatória")
    @JsonFormat(pattern = "HH:mm")
    @Schema(description = "Hora de início", example = "09:00")
    private LocalTime horaInicio;

    @NotNull(message = "Hora de fim é obrigatória")
    @JsonFormat(pattern = "HH:mm")
    @Schema(description = "Hora de fim", example = "10:00")
    private LocalTime horaFim;

    @Schema(description = "Indica se o horário está ativo", example = "true")
    private Boolean ativo = true;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Data de criação do registo")
    private LocalDateTime dataCriacao;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Data da última atualização")
    private LocalDateTime dataAtualizacao;

    // Constructors
    public HorarioDTO() {}

    public HorarioDTO(String diaSemana, LocalTime horaInicio, LocalTime horaFim) {
        this.diaSemana = diaSemana;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(String diaSemana) {
        this.diaSemana = diaSemana;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalTime getHoraFim() {
        return horaFim;
    }

    public void setHoraFim(LocalTime horaFim) {
        this.horaFim = horaFim;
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
        return "HorarioDTO{" +
                "id=" + id +
                ", diaSemana='" + diaSemana + '\'' +
                ", horaInicio=" + horaInicio +
                ", horaFim=" + horaFim +
                ", ativo=" + ativo +
                '}';
    }
}