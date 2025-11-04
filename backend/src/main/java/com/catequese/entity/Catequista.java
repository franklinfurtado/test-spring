package com.catequese.entity;

import javax.persistence.*;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Entidade que representa um Catequista no sistema.
 * 
 * Um catequista é responsável por ministrar aulas de catequese para uma ou mais turmas.
 * Possui informações pessoais, experiência, formação e disponibilidade.
 * 
 * @author Sistema Catequese
 */
@Entity
@Table(name = "catequistas")
public class Catequista extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome", nullable = false, length = 100)
    private String nome;
    
    @Column(name = "data_nascimento")
    private LocalDate dataNascimento;
    
    @Column(name = "cpf", length = 14, unique = true)
    private String cpf;
    
    @Column(name = "rg", length = 20)
    private String rg;
    
    @Column(name = "endereco")
    private String endereco;
    
    @Column(name = "telefone", length = 15)
    private String telefone;
    
    @Column(name = "email", length = 100)
    private String email;
    
    @Column(name = "experiencia")
    private Integer experiencia;
    
    @Column(name = "formacao", length = 500)
    private String formacao;
    
    @Column(name = "observacoes", length = 1000)
    private String observacoes;
    
    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;
    
    @Column(name = "data_inicio")
    private LocalDate dataInicio;
    
    @Column(name = "data_fim")
    private LocalDate dataFim;

    // Relacionamentos (simplificados para compilação)
    @Transient
    private Set<Centro> centros = new HashSet<>();
    
    @Transient
    private Set<Etapa> etapasPreferidas = new HashSet<>();
    
    @Transient
    private Set<Horario> horariosDisponiveis = new HashSet<>();
    
    @Transient
    private Set<Turma> turmas = new HashSet<>();

    // Construtores

    public Catequista() {
        super();
    }

    public Catequista(String nome) {
        this();
        this.nome = nome;
    }

    public Catequista(String nome, String email, Integer experiencia) {
        this(nome);
        this.email = email;
        this.experiencia = experiencia;
    }

    // Getters e Setters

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

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getRg() {
        return rg;
    }

    public void setRg(String rg) {
        this.rg = rg;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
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

    public Integer getExperiencia() {
        return experiencia;
    }

    public void setExperiencia(Integer experiencia) {
        this.experiencia = experiencia;
    }

    public String getFormacao() {
        return formacao;
    }

    public void setFormacao(String formacao) {
        this.formacao = formacao;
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

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDate dataFim) {
        this.dataFim = dataFim;
    }

    public Set<Centro> getCentros() {
        return centros;
    }

    public void setCentros(Set<Centro> centros) {
        this.centros = centros;
    }

    public Set<Etapa> getEtapasPreferidas() {
        return etapasPreferidas;
    }

    public void setEtapasPreferidas(Set<Etapa> etapasPreferidas) {
        this.etapasPreferidas = etapasPreferidas;
    }

    public Set<Horario> getHorariosDisponiveis() {
        return horariosDisponiveis;
    }

    public void setHorariosDisponiveis(Set<Horario> horariosDisponiveis) {
        this.horariosDisponiveis = horariosDisponiveis;
    }

    public Set<Turma> getTurmas() {
        return turmas;
    }

    public void setTurmas(Set<Turma> turmas) {
        this.turmas = turmas;
    }

    // Métodos de conveniência

    /**
     * Adiciona um centro onde o catequista pode atuar.
     */
    public void adicionarCentro(Centro centro) {
        this.centros.add(centro);
    }

    /**
     * Remove um centro da lista de centros do catequista.
     */
    public void removerCentro(Centro centro) {
        this.centros.remove(centro);
    }

    /**
     * Adiciona uma etapa preferida.
     */
    public void adicionarEtapaPreferida(Etapa etapa) {
        this.etapasPreferidas.add(etapa);
    }

    /**
     * Remove uma etapa preferida.
     */
    public void removerEtapaPreferida(Etapa etapa) {
        this.etapasPreferidas.remove(etapa);
    }

    /**
     * Adiciona um horário disponível.
     */
    public void adicionarHorarioDisponivel(Horario horario) {
        this.horariosDisponiveis.add(horario);
    }

    /**
     * Remove um horário disponível.
     */
    public void removerHorarioDisponivel(Horario horario) {
        this.horariosDisponiveis.remove(horario);
    }

    /**
     * Verifica se o catequista está disponível em um horário específico.
     */
    public boolean isDisponivelNoHorario(Horario horario) {
        return this.horariosDisponiveis.contains(horario);
    }

    /**
     * Verifica se o catequista pode atuar em um centro específico.
     */
    public boolean podeAtuarNoCentro(Centro centro) {
        return this.centros.contains(centro);
    }

    /**
     * Verifica se o catequista tem preferência por uma etapa específica.
     */
    public boolean temPreferenciaPorEtapa(Etapa etapa) {
        return this.etapasPreferidas.contains(etapa);
    }

    /**
     * Calcula a idade do catequista.
     */
    public Integer getIdade() {
        if (dataNascimento == null) {
            return null;
        }
        return LocalDate.now().getYear() - dataNascimento.getYear();
    }

    /**
     * Verifica se o catequista está ativo no período especificado.
     */
    public boolean isAtivoNoPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        if (!ativo) {
            return false;
        }
        
        if (this.dataInicio != null && dataFim != null && this.dataInicio.isAfter(dataFim)) {
            return false;
        }
        
        if (this.dataFim != null && dataInicio != null && this.dataFim.isBefore(dataInicio)) {
            return false;
        }
        
        return true;
    }

    // Métodos Object

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Catequista that = (Catequista) obj;
        
        if (getId() != null && that.getId() != null) {
            return getId().equals(that.getId());
        }
        
        return nome != null && nome.equals(that.nome) &&
               cpf != null && cpf.equals(that.cpf);
    }

    @Override
    public int hashCode() {
        if (getId() != null) {
            return getId().hashCode();
        }
        
        int result = nome != null ? nome.hashCode() : 0;
        result = 31 * result + (cpf != null ? cpf.hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "Catequista{" +
                "id=" + getId() +
                ", nome='" + nome + '\'' +
                ", email='" + email + '\'' +
                ", experiencia=" + experiencia +
                ", ativo=" + ativo +
                '}';
    }
}