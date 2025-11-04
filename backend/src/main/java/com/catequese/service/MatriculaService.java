package com.catequese.service;

import com.catequese.entity.Catecumeno;
import com.catequese.entity.Etapa;
import com.catequese.entity.Matricula;
import com.catequese.repository.MatriculaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.time.LocalDate;
import java.time.Period;
import java.util.HashMap;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.catequese.dto.MatriculaDTO;
import com.catequese.mapper.MatriculaMapper;

/**
 * Serviço para gestão de Matrículas com validações de negócio.
 * 
 * @author Sistema Catequese
 */
@Service
@Transactional
public class MatriculaService {

    private final MatriculaRepository matriculaRepository;
    private final AuditService auditService;
    private final MatriculaMapper matriculaMapper;

    @Autowired
    public MatriculaService(MatriculaRepository matriculaRepository, AuditService auditService, MatriculaMapper matriculaMapper) {
        this.matriculaRepository = matriculaRepository;
        this.auditService = auditService;
        this.matriculaMapper = matriculaMapper;
    }

    /**
     * Cria uma nova matrícula com validações de negócio.
     * 
     * @param matricula Matrícula a ser criada
     * @return Matrícula criada
     * @throws IllegalArgumentException se validações falharem
     */
    public Matricula criarMatricula(Matricula matricula) {
        // Validar idade por etapa
        validarIdadePorEtapa(matricula.getCatecumeno(), matricula.getEtapa());
        
        // Validar se já existe matrícula para o mesmo ano letivo
        validarMatriculaDuplicada(matricula.getCatecumeno(), matricula.getAnoLetivo());
        
        // Validar pré-requisitos de etapa (se não for intensivo)
        if (!isEtapaIntensivo(matricula.getEtapa())) {
            validarPreRequisitosEtapa(matricula.getCatecumeno(), matricula.getEtapa());
        }
        
        matricula.setEstado(Matricula.EstadoMatricula.PENDENTE);
        matricula.setSoftDelete(false);
        
        Matricula matriculaSalva = matriculaRepository.save(matricula);
        
        // Auditoria
        auditService.logCreate("Matricula", matriculaSalva.getId(), matriculaSalva);
        
        return matriculaSalva;
    }

    /**
     * Confirma uma matrícula pendente.
     * 
     * @param id ID da matrícula
     * @return Matrícula confirmada
     * @throws EntityNotFoundException se matrícula não encontrada
     * @throws IllegalArgumentException se matrícula não pode ser confirmada
     */
    public Matricula confirmarMatricula(Long id) {
        Matricula matricula = matriculaRepository.findById(id)
                .filter(m -> !m.getSoftDelete())
                .orElseThrow(() -> new EntityNotFoundException("Matrícula não encontrada com ID: " + id));
        
        if (matricula.getEstado() != Matricula.EstadoMatricula.PENDENTE) {
            throw new IllegalArgumentException("Apenas matrículas pendentes podem ser confirmadas");
        }
        
        Matricula estadoAnterior = new Matricula();
        estadoAnterior.setEstado(matricula.getEstado());
        
        matricula.setEstado(Matricula.EstadoMatricula.CONFIRMADA);
        Matricula matriculaAtualizada = matriculaRepository.save(matricula);
        
        // Auditoria
        auditService.logUpdate("Matricula", matriculaAtualizada.getId(), estadoAnterior, matriculaAtualizada);
        
        return matriculaAtualizada;
    }

    /**
     * Ativa uma matrícula confirmada (início do ano letivo).
     * 
     * @param id ID da matrícula
     * @return Matrícula ativada
     */
    public Matricula ativarMatricula(Long id) {
        Matricula matricula = matriculaRepository.findById(id)
                .filter(m -> !m.getSoftDelete())
                .orElseThrow(() -> new EntityNotFoundException("Matrícula não encontrada com ID: " + id));
        
        if (matricula.getEstado() != Matricula.EstadoMatricula.CONFIRMADA) {
            throw new IllegalArgumentException("Apenas matrículas confirmadas podem ser ativadas");
        }
        
        Matricula estadoAnterior = new Matricula();
        estadoAnterior.setEstado(matricula.getEstado());
        
        matricula.setEstado(Matricula.EstadoMatricula.ATIVA);
        Matricula matriculaAtualizada = matriculaRepository.save(matricula);
        
        // Auditoria
        auditService.logUpdate("Matricula", matriculaAtualizada.getId(), estadoAnterior, matriculaAtualizada);
        
        return matriculaAtualizada;
    }

    /**
     * Promove ou reprova catecúmeno baseado na taxa de presença.
     * 
     * @param id ID da matrícula
     * @param taxaPresenca Taxa de presença (0-100)
     * @param observacoes Observações sobre a decisão
     * @return Matrícula atualizada
     */
    public Matricula processarPromocaoReprovacao(Long id, double taxaPresenca, String observacoes) {
        Matricula matricula = matriculaRepository.findById(id)
                .filter(m -> !m.getSoftDelete())
                .orElseThrow(() -> new EntityNotFoundException("Matrícula não encontrada com ID: " + id));
        
        if (matricula.getEstado() != Matricula.EstadoMatricula.ATIVA) {
            throw new IllegalArgumentException("Apenas matrículas ativas podem ser processadas para promoção/reprovação");
        }
        
        Matricula estadoAnterior = new Matricula();
        estadoAnterior.setEstado(matricula.getEstado());
        estadoAnterior.setObservacoes(matricula.getObservacoes());
        
        // Regra de negócio: 75% de presença mínima para aprovação
        if (taxaPresenca >= 75.0) {
            matricula.setEstado(Matricula.EstadoMatricula.CONCLUIDA);
            matricula.setObservacoes("Aprovado com " + taxaPresenca + "% de presença. " + 
                                   (observacoes != null ? observacoes : ""));
        } else {
            matricula.setEstado(Matricula.EstadoMatricula.CANCELADA);
            matricula.setObservacoes("Reprovado com " + taxaPresenca + "% de presença (mínimo 75%). " + 
                                   (observacoes != null ? observacoes : ""));
        }
        
        Matricula matriculaAtualizada = matriculaRepository.save(matricula);
        
        // Auditoria
        auditService.logUpdate("Matricula", matriculaAtualizada.getId(), estadoAnterior, matriculaAtualizada);
        
        return matriculaAtualizada;
    }

    /**
     * Valida se a idade do catecúmeno é compatível com a etapa.
     * 
     * @param catecumeno Catecúmeno
     * @param etapa Etapa
     * @throws IllegalArgumentException se idade incompatível
     */
    private void validarIdadePorEtapa(Catecumeno catecumeno, Etapa etapa) {
        int idade = Period.between(catecumeno.getDataNascimento(), LocalDate.now()).getYears();
        
        if (idade < etapa.getIdadeMinima() || idade > etapa.getIdadeMaxima()) {
            throw new IllegalArgumentException(
                String.format("Idade do catecúmeno (%d anos) não é compatível com a etapa '%s' (idade %d-%d anos)",
                            idade, etapa.getNome(), etapa.getIdadeMinima(), etapa.getIdadeMaxima()));
        }
    }

    /**
     * Valida se já existe matrícula para o mesmo catecúmeno no ano letivo.
     * 
     * @param catecumeno Catecúmeno
     * @param anoLetivo Ano letivo
     * @throws IllegalArgumentException se já existe matrícula
     */
    private void validarMatriculaDuplicada(Catecumeno catecumeno, com.catequese.entity.AnoLetivo anoLetivo) {
        boolean existeMatricula = matriculaRepository.existsByCatecumenoAndAnoLetivoAndSoftDeleteFalse(catecumeno, anoLetivo);
        
        if (existeMatricula) {
            throw new IllegalArgumentException(
                String.format("Catecúmeno '%s' já possui matrícula para o ano letivo %d/%d",
                            catecumeno.getNome(), anoLetivo.getAnoInicio(), anoLetivo.getAnoFim()));
        }
    }

    /**
     * Valida pré-requisitos de etapa (sacramentos anteriores).
     * 
     * @param catecumeno Catecúmeno
     * @param etapa Etapa
     * @throws IllegalArgumentException se pré-requisitos não cumpridos
     */
    private void validarPreRequisitosEtapa(Catecumeno catecumeno, Etapa etapa) {
        // Regra de negócio: Para etapas sequenciais, deve ter completado a etapa anterior
        if (etapa.getOrdemSequencial() > 1) {
            // TODO: Implementar verificação de sacramentos/etapas anteriores
            // Por agora, apenas log da validação
            auditService.logSelect("Matricula", 
                "Validação de pré-requisitos para catecúmeno " + catecumeno.getId() + 
                " na etapa " + etapa.getNome());
        }
    }

    /**
     * Verifica se a etapa é do tipo intensivo.
     * Etapas intensivas não requerem pré-requisitos.
     * 
     * @param etapa Etapa
     * @return true se é intensivo
     */
    private boolean isEtapaIntensivo(Etapa etapa) {
        // Regra de negócio: Etapas intensivas sempre disponíveis
        // Por agora, considera intensivo se o nome contém "Intensivo"
        return etapa.getNome().toLowerCase().contains("intensivo");
    }

    // Métodos stubs para compatibilidade com controllers
    public Page<MatriculaDTO> listarComFiltros(Long centroId, Long etapaId, Long anoLetivoId, 
                                              String estado, Long catecumenoId, Pageable pageable) {
        // TODO: Implementar filtros avançados
        return matriculaRepository.findAll(pageable).map(matriculaMapper::toDto);
    }

    public MatriculaDTO buscarPorId(Long id) {
        Matricula matricula = matriculaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Matrícula não encontrada com ID: " + id));
        return matriculaMapper.toDto(matricula);
    }

    public MatriculaDTO criar(MatriculaDTO matriculaDTO) {
        // TODO: Implementar criação completa
        Matricula matricula = matriculaMapper.toEntity(matriculaDTO);
        matricula = matriculaRepository.save(matricula);
        return matriculaMapper.toDto(matricula);
    }

    public MatriculaDTO atualizar(Long id, MatriculaDTO matriculaDTO) {
        // TODO: Implementar atualização completa
        Matricula matricula = matriculaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Matrícula não encontrada com ID: " + id));
        matriculaMapper.updateEntityFromDto(matriculaDTO, matricula);
        matricula = matriculaRepository.save(matricula);
        return matriculaMapper.toDto(matricula);
    }

    public MatriculaDTO confirmar(Long id) {
        // TODO: Implementar confirmação
        Matricula matricula = matriculaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Matrícula não encontrada com ID: " + id));
        matricula.setEstado(Matricula.EstadoMatricula.CONFIRMADA);
        matricula = matriculaRepository.save(matricula);
        return matriculaMapper.toDto(matricula);
    }

    public void cancelar(Long id, String motivo) {
        // TODO: Implementar cancelamento
        Matricula matricula = matriculaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Matrícula não encontrada com ID: " + id));
        matricula.setEstado(Matricula.EstadoMatricula.CANCELADA);
        matricula.setObservacoes(motivo);
        matriculaRepository.save(matricula);
    }

    public Map<String, Object> validarMatricula(Long catecumenoId, Long etapaId) {
        // TODO: Implementar validação completa
        Map<String, Object> resultado = new HashMap<>();
        resultado.put("valida", true);
        resultado.put("mensagem", "Validação não implementada");
        return resultado;
    }

    public Page<MatriculaDTO> listarPendentes(Pageable pageable) {
        // TODO: Implementar busca por pendentes
        return matriculaRepository.findAll(pageable).map(matriculaMapper::toDto);
    }

    public int promoverCatecumenos(Long etapaOrigemId, Long etapaDestinoId) {
        // TODO: Implementar promoção
        return 0;
    }
}