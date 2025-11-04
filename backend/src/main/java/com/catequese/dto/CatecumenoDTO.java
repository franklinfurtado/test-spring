package com.catequese.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO para transferência de dados de Catecúmeno.
 * 
 * @author Sistema Catequese
 */
@Schema(description = "Dados do catecúmeno")
public class CatecumenoDTO {

    @Schema(description = "ID do catecúmeno", example = "1")
    private Long id;

    @NotBlank(message = "Nome é obrigatório")
    @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres")
    @Schema(description = "Nome completo do catecúmeno", example = "João Silva Santos")
    private String nome;

    @NotNull(message = "Data de nascimento é obrigatória")
    @Past(message = "Data de nascimento deve ser no passado")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "Data de nascimento", example = "2010-05-15")
    private LocalDate dataNascimento;

    @NotBlank(message = "Nome do encarregado é obrigatório")
    @Size(max = 100, message = "Nome do encarregado deve ter no máximo 100 caracteres")
    @Schema(description = "Nome do encarregado de educação", example = "Maria Silva")
    private String nomeEncarregado;

    @Email(message = "Email deve ter formato válido")
    @Size(max = 100, message = "Email deve ter no máximo 100 caracteres")
    @Schema(description = "Email do encarregado", example = "maria.silva@email.com")
    private String emailEncarregado;

    @Pattern(regexp = "^[0-9]{9}$", message = "Telefone deve ter 9 dígitos")
    @Schema(description = "Telefone do encarregado", example = "912345678")
    private String telefoneEncarregado;

    @Size(max = 255, message = "Morada deve ter no máximo 255 caracteres")
    @Schema(description = "Morada do catecúmeno", example = "Rua das Flores, 123, Lisboa")
    private String morada;

    @Size(max = 500, message = "Observações devem ter no máximo 500 caracteres")
    @Schema(description = "Observações sobre o catecúmeno")
    private String observacoes;

    @Schema(description = "Indica se o catecúmeno está ativo", example = "true")
    private Boolean ativo = true;

    @Schema(description = "Idade calculada do catecúmeno", example = "12")
    private Integer idade;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Data de criação do registo")
    private LocalDateTime dataCriacao;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Data da última atualização")
    private LocalDateTime dataAtualizacao;

    // Constructors
    public CatecumenoDTO() {}

    public CatecumenoDTO(String nome, LocalDate dataNascimento, String nomeEncarregado) {
        this.nome = nome;
        this.dataNascimento = dataNascimento;
        this.nomeEncarregado = nomeEncarregado;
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

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getNomeEncarregado() {
        return nomeEncarregado;
    }

    public void setNomeEncarregado(String nomeEncarregado) {
        this.nomeEncarregado = nomeEncarregado;
    }

    public String getEmailEncarregado() {
        return emailEncarregado;
    }

    public void setEmailEncarregado(String emailEncarregado) {
        this.emailEncarregado = emailEncarregado;
    }

    public String getTelefoneEncarregado() {
        return telefoneEncarregado;
    }

    public void setTelefoneEncarregado(String telefoneEncarregado) {
        this.telefoneEncarregado = telefoneEncarregado;
    }

    public String getMorada() {
        return morada;
    }

    public void setMorada(String morada) {
        this.morada = morada;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public Integer getIdade() {
        return idade;
    }

    public void setIdade(Integer idade) {
        this.idade = idade;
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
        return "CatecumenoDTO{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", dataNascimento=" + dataNascimento +
                ", nomeEncarregado='" + nomeEncarregado + '\'' +
                ", idade=" + idade +
                ", ativo=" + ativo +
                '}';
    }
}