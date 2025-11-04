package com.catequese.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO para resultado de alocação automática de turmas.
 * 
 * @author Sistema Catequese
 */
@Schema(description = "Resultado da alocação automática de turmas")
public class AlocacaoResultadoDTO {

    @Schema(description = "Indica se a alocação foi bem-sucedida", example = "true")
    private Boolean sucesso;

    @Schema(description = "Mensagem descritiva do resultado")
    private String mensagem;

    @Schema(description = "Número total de catecúmenos processados", example = "45")
    private Integer totalCatecumenos;

    @Schema(description = "Número de turmas criadas", example = "3")
    private Integer turmasCriadas;

    @Schema(description = "Número de catecúmenos alocados", example = "42")
    private Integer catecumenosAlocados;

    @Schema(description = "Número de catecúmenos não alocados", example = "3")
    private Integer catecumenosNaoAlocados;

    @Schema(description = "Lista de turmas criadas/modificadas")
    private List<TurmaAlocadaDTO> turmas;

    @Schema(description = "Lista de catecúmenos não alocados")
    private List<CatecumenoNaoAlocadoDTO> catecumenosNaoAlocadosList;

    @Schema(description = "Lista de avisos e observações")
    private List<String> avisos;

    @Schema(description = "Lista de erros encontrados")
    private List<String> erros;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Data e hora da alocação")
    private LocalDateTime dataAlocacao;

    @Schema(description = "Tempo de processamento em milissegundos", example = "1250")
    private Long tempoProcessamento;

    @Schema(description = "Indica se foi apenas simulação", example = "false")
    private Boolean simulacao;

    // Constructors
    public AlocacaoResultadoDTO() {
        this.dataAlocacao = LocalDateTime.now();
    }

    public AlocacaoResultadoDTO(Boolean sucesso, String mensagem) {
        this();
        this.sucesso = sucesso;
        this.mensagem = mensagem;
    }

    // Inner DTOs
    @Schema(description = "Dados de turma alocada")
    public static class TurmaAlocadaDTO {
        @Schema(description = "ID da turma", example = "1")
        private Long id;
        
        @Schema(description = "Nome da turma", example = "Primeira Comunhão A")
        private String nome;
        
        @Schema(description = "Nome da etapa", example = "Primeira Comunhão")
        private String etapa;
        
        @Schema(description = "Nome da sala", example = "Sala São José")
        private String sala;
        
        @Schema(description = "Horário", example = "Sábado 09:00-10:00")
        private String horario;
        
        @Schema(description = "Nome do catequista", example = "Maria Silva")
        private String catequista;
        
        @Schema(description = "Número de catecúmenos", example = "18")
        private Integer numeroCatecumenos;
        
        @Schema(description = "Capacidade da sala", example = "25")
        private Integer capacidadeSala;
        
        @Schema(description = "Indica se é turma nova", example = "true")
        private Boolean nova;

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public String getNome() { return nome; }
        public void setNome(String nome) { this.nome = nome; }
        
        public String getEtapa() { return etapa; }
        public void setEtapa(String etapa) { this.etapa = etapa; }
        
        public String getSala() { return sala; }
        public void setSala(String sala) { this.sala = sala; }
        
        public String getHorario() { return horario; }
        public void setHorario(String horario) { this.horario = horario; }
        
        public String getCatequista() { return catequista; }
        public void setCatequista(String catequista) { this.catequista = catequista; }
        
        public Integer getNumeroCatecumenos() { return numeroCatecumenos; }
        public void setNumeroCatecumenos(Integer numeroCatecumenos) { this.numeroCatecumenos = numeroCatecumenos; }
        
        public Integer getCapacidadeSala() { return capacidadeSala; }
        public void setCapacidadeSala(Integer capacidadeSala) { this.capacidadeSala = capacidadeSala; }
        
        public Boolean getNova() { return nova; }
        public void setNova(Boolean nova) { this.nova = nova; }
    }

    @Schema(description = "Dados de catecúmeno não alocado")
    public static class CatecumenoNaoAlocadoDTO {
        @Schema(description = "ID do catecúmeno", example = "15")
        private Long id;
        
        @Schema(description = "Nome do catecúmeno", example = "Pedro Santos")
        private String nome;
        
        @Schema(description = "Idade", example = "12")
        private Integer idade;
        
        @Schema(description = "Nome da etapa", example = "Perseverança")
        private String etapa;
        
        @Schema(description = "Motivo da não alocação")
        private String motivo;

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public String getNome() { return nome; }
        public void setNome(String nome) { this.nome = nome; }
        
        public Integer getIdade() { return idade; }
        public void setIdade(Integer idade) { this.idade = idade; }
        
        public String getEtapa() { return etapa; }
        public void setEtapa(String etapa) { this.etapa = etapa; }
        
        public String getMotivo() { return motivo; }
        public void setMotivo(String motivo) { this.motivo = motivo; }
    }

    // Getters and Setters
    public Boolean getSucesso() {
        return sucesso;
    }

    public void setSucesso(Boolean sucesso) {
        this.sucesso = sucesso;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }

    public Integer getTotalCatecumenos() {
        return totalCatecumenos;
    }

    public void setTotalCatecumenos(Integer totalCatecumenos) {
        this.totalCatecumenos = totalCatecumenos;
    }

    public Integer getTurmasCriadas() {
        return turmasCriadas;
    }

    public void setTurmasCriadas(Integer turmasCriadas) {
        this.turmasCriadas = turmasCriadas;
    }

    public Integer getCatecumenosAlocados() {
        return catecumenosAlocados;
    }

    public void setCatecumenosAlocados(Integer catecumenosAlocados) {
        this.catecumenosAlocados = catecumenosAlocados;
    }

    public Integer getCatecumenosNaoAlocados() {
        return catecumenosNaoAlocados;
    }

    public void setCatecumenosNaoAlocados(Integer catecumenosNaoAlocados) {
        this.catecumenosNaoAlocados = catecumenosNaoAlocados;
    }

    public List<TurmaAlocadaDTO> getTurmas() {
        return turmas;
    }

    public void setTurmas(List<TurmaAlocadaDTO> turmas) {
        this.turmas = turmas;
    }

    public List<CatecumenoNaoAlocadoDTO> getCatecumenosNaoAlocadosList() {
        return catecumenosNaoAlocadosList;
    }

    public void setCatecumenosNaoAlocadosList(List<CatecumenoNaoAlocadoDTO> catecumenosNaoAlocadosList) {
        this.catecumenosNaoAlocadosList = catecumenosNaoAlocadosList;
    }

    public List<String> getAvisos() {
        return avisos;
    }

    public void setAvisos(List<String> avisos) {
        this.avisos = avisos;
    }

    public List<String> getErros() {
        return erros;
    }

    public void setErros(List<String> erros) {
        this.erros = erros;
    }

    public LocalDateTime getDataAlocacao() {
        return dataAlocacao;
    }

    public void setDataAlocacao(LocalDateTime dataAlocacao) {
        this.dataAlocacao = dataAlocacao;
    }

    public Long getTempoProcessamento() {
        return tempoProcessamento;
    }

    public void setTempoProcessamento(Long tempoProcessamento) {
        this.tempoProcessamento = tempoProcessamento;
    }

    public Boolean getSimulacao() {
        return simulacao;
    }

    public void setSimulacao(Boolean simulacao) {
        this.simulacao = simulacao;
    }

    @Override
    public String toString() {
        return "AlocacaoResultadoDTO{" +
                "sucesso=" + sucesso +
                ", totalCatecumenos=" + totalCatecumenos +
                ", turmasCriadas=" + turmasCriadas +
                ", catecumenosAlocados=" + catecumenosAlocados +
                ", catecumenosNaoAlocados=" + catecumenosNaoAlocados +
                ", simulacao=" + simulacao +
                '}';
    }
}