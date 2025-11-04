package com.catequese.entity;

import javax.persistence.*;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entidade que representa uma Matrícula de catecúmeno.
 * 
 * @author Sistema Catequese
 */
@Entity
@Table(name = "matriculas", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"catecumeno_id", "ano_letivo_id"})
})
public class Matricula extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Catecúmeno é obrigatório")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "catecumeno_id", nullable = false)
    private Catecumeno catecumeno;

    @NotNull(message = "Ano letivo é obrigatório")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ano_letivo_id", nullable = false)
    private AnoLetivo anoLetivo;

    @NotNull(message = "Etapa é obrigatória")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etapa_id", nullable = false)
    private Etapa etapa;

    @NotNull(message = "Centro é obrigatório")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "centro_id", nullable = false)
    private Centro centro;

    @NotNull(message = "Data de matrícula é obrigatória")
    @Column(name = "data_matricula", nullable = false)
    private LocalDate dataMatricula = LocalDate.now();

    @NotNull(message = "Estado é obrigatório")
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoMatricula estado = EstadoMatricula.PENDENTE;

    @DecimalMin(value = "0.0", message = "Valor da inscrição deve ser maior ou igual a zero")
    @Column(name = "valor_inscricao", precision = 10, scale = 2)
    private BigDecimal valorInscricao = BigDecimal.ZERO;

    @Column(name = "observacoes", columnDefinition = "TEXT")
    private String observacoes;

    public enum EstadoMatricula {
        PENDENTE, CONFIRMADA, ATIVA, SUSPENSA, CANCELADA, CONCLUIDA
    }

    // Constructors
    public Matricula() {}

    public Matricula(Catecumeno catecumeno, AnoLetivo anoLetivo, Etapa etapa, Centro centro) {
        this.catecumeno = catecumeno;
        this.anoLetivo = anoLetivo;
        this.etapa = etapa;
        this.centro = centro;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Catecumeno getCatecumeno() {
        return catecumeno;
    }

    public void setCatecumeno(Catecumeno catecumeno) {
        this.catecumeno = catecumeno;
    }

    public AnoLetivo getAnoLetivo() {
        return anoLetivo;
    }

    public void setAnoLetivo(AnoLetivo anoLetivo) {
        this.anoLetivo = anoLetivo;
    }

    public Etapa getEtapa() {
        return etapa;
    }

    public void setEtapa(Etapa etapa) {
        this.etapa = etapa;
    }

    public Centro getCentro() {
        return centro;
    }

    public void setCentro(Centro centro) {
        this.centro = centro;
    }

    public LocalDate getDataMatricula() {
        return dataMatricula;
    }

    public void setDataMatricula(LocalDate dataMatricula) {
        this.dataMatricula = dataMatricula;
    }

    public EstadoMatricula getEstado() {
        return estado;
    }

    public void setEstado(EstadoMatricula estado) {
        this.estado = estado;
    }

    public BigDecimal getValorInscricao() {
        return valorInscricao;
    }

    public void setValorInscricao(BigDecimal valorInscricao) {
        this.valorInscricao = valorInscricao;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    /**
     * Verifica se a matrícula está ativa.
     */
    public boolean isAtiva() {
        return estado == EstadoMatricula.ATIVA || estado == EstadoMatricula.CONFIRMADA;
    }

    /**
     * Verifica se a matrícula pode ser alterada.
     */
    public boolean podeSerAlterada() {
        return estado == EstadoMatricula.PENDENTE || estado == EstadoMatricula.CONFIRMADA;
    }

    @Override
    public String toString() {
        return "Matricula{" +
                "id=" + id +
                ", catecumeno=" + (catecumeno != null ? catecumeno.getNome() : null) +
                ", etapa=" + (etapa != null ? etapa.getNome() : null) +
                ", centro=" + (centro != null ? centro.getNome() : null) +
                ", estado=" + estado +
                ", dataMatricula=" + dataMatricula +
                '}';
    }
}