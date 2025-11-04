package com.catequese.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * DTO para Centro de Catequese.
 * 
 * @author Sistema Catequese
 */
@Schema(description = "Centro de Catequese")
public class CentroDTO {

    @Schema(description = "ID do centro", example = "1")
    private Long id;

    @NotBlank(message = "Nome do centro é obrigatório")
    @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres")
    @Schema(description = "Nome do centro", example = "Centro São João Baptista", required = true)
    private String nome;

    @Size(max = 255, message = "Morada deve ter no máximo 255 caracteres")
    @Schema(description = "Morada do centro", example = "Rua da Igreja, 123, 1000-001 Lisboa")
    private String morada;

    @Size(max = 20, message = "Telefone deve ter no máximo 20 caracteres")
    @Schema(description = "Telefone do centro", example = "213456789")
    private String telefone;

    @Email(message = "Email deve ter formato válido")
    @Size(max = 255, message = "Email deve ter no máximo 255 caracteres")
    @Schema(description = "Email do centro", example = "saojoao@paroquia.pt")
    private String email;

    @Schema(description = "ID do coordenador", example = "1")
    private Long coordenadorId;

    @Schema(description = "Nome do coordenador", example = "Padre António Silva")
    private String coordenadorNome;

    @Schema(description = "Se o centro está ativo", example = "true")
    private Boolean ativo;

    @Schema(description = "Data de criação", example = "2024-01-15T10:30:00")
    private LocalDateTime createdAt;

    @Schema(description = "Data de atualização", example = "2024-02-01T14:20:00")
    private LocalDateTime updatedAt;

    @Schema(description = "Total de salas", example = "4")
    private Integer totalSalas;

    @Schema(description = "Total de turmas", example = "6")
    private Integer totalTurmas;

    @Schema(description = "Total de catecúmenos", example = "85")
    private Integer totalCatecumenos;

    // Constructors
    public CentroDTO() {}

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

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getCoordenadorId() {
        return coordenadorId;
    }

    public void setCoordenadorId(Long coordenadorId) {
        this.coordenadorId = coordenadorId;
    }

    public String getCoordenadorNome() {
        return coordenadorNome;
    }

    public void setCoordenadorNome(String coordenadorNome) {
        this.coordenadorNome = coordenadorNome;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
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

    public Integer getTotalSalas() {
        return totalSalas;
    }

    public void setTotalSalas(Integer totalSalas) {
        this.totalSalas = totalSalas;
    }

    public Integer getTotalTurmas() {
        return totalTurmas;
    }

    public void setTotalTurmas(Integer totalTurmas) {
        this.totalTurmas = totalTurmas;
    }

    public Integer getTotalCatecumenos() {
        return totalCatecumenos;
    }

    public void setTotalCatecumenos(Integer totalCatecumenos) {
        this.totalCatecumenos = totalCatecumenos;
    }
}