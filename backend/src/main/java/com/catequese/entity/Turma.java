package com.catequese.entity;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * Entidade que representa uma Turma de Catequese.
 * 
 * @author Sistema Catequese
 */
@Entity
@Table(name = "turmas", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"centro_id", "sala_id", "horario_id", "ano_letivo_id"})
})
public class Turma extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nome da turma é obrigatório")
    @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres")
    @Column(name = "nome", nullable = false)
    private String nome;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "centro_id", nullable = false)
    @NotNull(message = "Centro é obrigatório")
    private Centro centro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sala_id", nullable = false)
    @NotNull(message = "Sala é obrigatória")
    private Sala sala;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "horario_id", nullable = false)
    @NotNull(message = "Horário é obrigatório")
    private Horario horario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etapa_id", nullable = false)
    @NotNull(message = "Etapa é obrigatória")
    private Etapa etapa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ano_letivo_id", nullable = false)
    @NotNull(message = "Ano letivo é obrigatório")
    private AnoLetivo anoLetivo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "catequista_id")
    private Usuario catequista;

    @Column(name = "capacidade_maxima")
    private Integer capacidadeMaxima;

    @Column(name = "observacoes")
    @Size(max = 500, message = "Observações devem ter no máximo 500 caracteres")
    private String observacoes;

    @Column(name = "ativa", nullable = false)
    private Boolean ativa = true;

    // Relacionamento com matrículas será implementado via consulta quando necessário
    @Transient
    private List<Matricula> matriculas;

    // Constructors
    public Turma() {}

    public Turma(String nome, Centro centro, Sala sala, Horario horario, Etapa etapa, AnoLetivo anoLetivo) {
        this.nome = nome;
        this.centro = centro;
        this.sala = sala;
        this.horario = horario;
        this.etapa = etapa;
        this.anoLetivo = anoLetivo;
        this.capacidadeMaxima = sala != null ? sala.getCapacidade() : null;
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

    public Centro getCentro() {
        return centro;
    }

    public void setCentro(Centro centro) {
        this.centro = centro;
    }

    public Sala getSala() {
        return sala;
    }

    public void setSala(Sala sala) {
        this.sala = sala;
        if (sala != null) {
            this.capacidadeMaxima = sala.getCapacidade();
        }
    }

    public Horario getHorario() {
        return horario;
    }

    public void setHorario(Horario horario) {
        this.horario = horario;
    }

    public Etapa getEtapa() {
        return etapa;
    }

    public void setEtapa(Etapa etapa) {
        this.etapa = etapa;
    }

    public AnoLetivo getAnoLetivo() {
        return anoLetivo;
    }

    public void setAnoLetivo(AnoLetivo anoLetivo) {
        this.anoLetivo = anoLetivo;
    }

    public Usuario getCatequista() {
        return catequista;
    }

    public void setCatequista(Usuario catequista) {
        this.catequista = catequista;
    }

    public Integer getCapacidadeMaxima() {
        return capacidadeMaxima;
    }

    public void setCapacidadeMaxima(Integer capacidadeMaxima) {
        this.capacidadeMaxima = capacidadeMaxima;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public Boolean getAtiva() {
        return ativa;
    }

    public void setAtiva(Boolean ativa) {
        this.ativa = ativa;
    }

    public List<Matricula> getMatriculas() {
        return matriculas;
    }

    public void setMatriculas(List<Matricula> matriculas) {
        this.matriculas = matriculas;
    }

    /**
     * Calcula número atual de catecúmenos matriculados.
     * 
     * @return Número de matrículas ativas
     */
    public int getNumeroMatriculas() {
        if (matriculas == null) {
            return 0;
        }
        return (int) matriculas.stream()
                .filter(m -> m.isAtiva())
                .count();
    }

    /**
     * Verifica se a turma tem vagas disponíveis.
     * 
     * @return true se há vagas
     */
    public boolean temVagasDisponiveis() {
        return capacidadeMaxima == null || getNumeroMatriculas() < capacidadeMaxima;
    }

    /**
     * Calcula percentual de ocupação da turma.
     * 
     * @return Percentual de ocupação (0-100)
     */
    public double getPercentualOcupacao() {
        if (capacidadeMaxima == null || capacidadeMaxima == 0) {
            return 0.0;
        }
        return (getNumeroMatriculas() * 100.0) / capacidadeMaxima;
    }

    @Override
    public String toString() {
        return "Turma{" +
                "id=" + getId() +
                ", nome='" + nome + '\'' +
                ", centro=" + (centro != null ? centro.getNome() : null) +
                ", etapa=" + (etapa != null ? etapa.getNome() : null) +
                ", ativa=" + ativa +
                ", numeroMatriculas=" + getNumeroMatriculas() +
                '}';
    }
}