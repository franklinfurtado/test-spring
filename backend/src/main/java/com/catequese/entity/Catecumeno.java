package com.catequese.entity;

import javax.persistence.*;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDate;

/**
 * Entidade que representa um Catecúmeno.
 * 
 * @author Sistema Catequese
 */
@Entity
@Table(name = "catecumenos")
public class Catecumeno extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nome é obrigatório")
    @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres")
    @Column(name = "nome", nullable = false)
    private String nome;

    @NotNull(message = "Data de nascimento é obrigatória")
    @Column(name = "data_nascimento", nullable = false)
    private LocalDate dataNascimento;

    @NotNull(message = "Género é obrigatório")
    @Enumerated(EnumType.STRING)
    @Column(name = "genero", nullable = false)
    private Genero genero;

    @Size(max = 255, message = "Morada deve ter no máximo 255 caracteres")
    @Column(name = "morada")
    private String morada;

    @Size(max = 20, message = "Telefone deve ter no máximo 20 caracteres")
    @Column(name = "telefone")
    private String telefone;

    @Email(message = "Email deve ter formato válido")
    @Size(max = 255, message = "Email deve ter no máximo 255 caracteres")
    @Column(name = "email")
    private String email;

    @NotBlank(message = "Nome do encarregado é obrigatório")
    @Size(max = 100, message = "Nome do encarregado deve ter no máximo 100 caracteres")
    @Column(name = "encarregado_nome", nullable = false)
    private String encarregadoNome;

    @NotBlank(message = "Telefone do encarregado é obrigatório")
    @Size(max = 20, message = "Telefone do encarregado deve ter no máximo 20 caracteres")
    @Column(name = "encarregado_telefone", nullable = false)
    private String encarregadoTelefone;

    @Email(message = "Email do encarregado deve ter formato válido")
    @Size(max = 255, message = "Email do encarregado deve ter no máximo 255 caracteres")
    @Column(name = "encarregado_email")
    private String encarregadoEmail;

    @NotNull(message = "Relação do encarregado é obrigatória")
    @Enumerated(EnumType.STRING)
    @Column(name = "encarregado_relacao", nullable = false)
    private RelacaoEncarregado encarregadoRelacao;

    @Column(name = "observacoes", columnDefinition = "TEXT")
    private String observacoes;

    @Size(max = 500, message = "URL da foto deve ter no máximo 500 caracteres")
    @Column(name = "foto_url")
    private String fotoUrl;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    public enum Genero {
        M, F
    }

    public enum RelacaoEncarregado {
        PAI, MAE, AVOS, TUTOR, OUTRO
    }

    // Constructors
    public Catecumeno() {}

    public Catecumeno(String nome, LocalDate dataNascimento, Genero genero, 
                     String encarregadoNome, String encarregadoTelefone, RelacaoEncarregado encarregadoRelacao) {
        this.nome = nome;
        this.dataNascimento = dataNascimento;
        this.genero = genero;
        this.encarregadoNome = encarregadoNome;
        this.encarregadoTelefone = encarregadoTelefone;
        this.encarregadoRelacao = encarregadoRelacao;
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

    public Genero getGenero() {
        return genero;
    }

    public void setGenero(Genero genero) {
        this.genero = genero;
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

    public String getEncarregadoNome() {
        return encarregadoNome;
    }

    public void setEncarregadoNome(String encarregadoNome) {
        this.encarregadoNome = encarregadoNome;
    }

    public String getEncarregadoTelefone() {
        return encarregadoTelefone;
    }

    public void setEncarregadoTelefone(String encarregadoTelefone) {
        this.encarregadoTelefone = encarregadoTelefone;
    }

    public String getEncarregadoEmail() {
        return encarregadoEmail;
    }

    public void setEncarregadoEmail(String encarregadoEmail) {
        this.encarregadoEmail = encarregadoEmail;
    }

    public RelacaoEncarregado getEncarregadoRelacao() {
        return encarregadoRelacao;
    }

    public void setEncarregadoRelacao(RelacaoEncarregado encarregadoRelacao) {
        this.encarregadoRelacao = encarregadoRelacao;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public String getFotoUrl() {
        return fotoUrl;
    }

    public void setFotoUrl(String fotoUrl) {
        this.fotoUrl = fotoUrl;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    /**
     * Calcula a idade atual do catecúmeno.
     */
    public int getIdadeAtual() {
        if (dataNascimento == null) {
            return 0;
        }
        return java.time.Period.between(dataNascimento, LocalDate.now()).getYears();
    }

    @Override
    public String toString() {
        return "Catecumeno{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", dataNascimento=" + dataNascimento +
                ", genero=" + genero +
                ", encarregadoNome='" + encarregadoNome + '\'' +
                ", ativo=" + ativo +
                '}';
    }
}