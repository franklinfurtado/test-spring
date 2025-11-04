package com.catequese.service;

import com.catequese.dto.HorarioDTO;
import com.catequese.entity.Horario;
import com.catequese.mapper.HorarioMapper;
import com.catequese.repository.HorarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Serviço para gestão de Horários.
 * Implementa cache Redis e validações de conflito.
 * 
 * @author Sistema Catequese
 */
@Service
@Transactional
public class HorarioService {

    private final HorarioRepository horarioRepository;
    private final HorarioMapper horarioMapper;
    private final AuditService auditService;

    @Autowired
    public HorarioService(HorarioRepository horarioRepository, 
                         HorarioMapper horarioMapper,
                         AuditService auditService) {
        this.horarioRepository = horarioRepository;
        this.horarioMapper = horarioMapper;
        this.auditService = auditService;
    }

    /**
     * Lista todos os horários ativos (com cache).
     */
    @Cacheable(value = "horarios", key = "'todos-ativos'")
    @Transactional(readOnly = true)
    public List<HorarioDTO> listarHorariosAtivos() {
        List<Horario> horarios = horarioRepository.findByAtivoTrueOrderByDiaSemanaAscHoraInicioAsc();
        return horarios.stream()
                      .map(horarioMapper::toDto)
                      .collect(Collectors.toList());
    }

    /**
     * Lista horários com filtros e paginação.
     */
    @Transactional(readOnly = true)
    public Page<HorarioDTO> listarComFiltros(String diaSemana, String horaInicio, String horaFim, Pageable pageable) {
        // TODO: Implementar com Specification
        Page<Horario> horarios = horarioRepository.findAll(pageable);
        return horarios.map(horarioMapper::toDto);
    }

    /**
     * Busca horário por ID (com cache).
     */
    @Cacheable(value = "horarios", key = "#id")
    @Transactional(readOnly = true)
    public HorarioDTO buscarPorId(Long id) {
        Horario horario = horarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Horário não encontrado com ID: " + id));
        return horarioMapper.toDto(horario);
    }

    /**
     * Cria novo horário.
     */
    @CacheEvict(value = "horarios", allEntries = true)
    public HorarioDTO criar(HorarioDTO horarioDTO) {
        validarHorario(horarioDTO);
        
        Horario horario = horarioMapper.toEntity(horarioDTO);
        horario = horarioRepository.save(horario);
        
        auditService.registrarOperacao("CRIAR_HORARIO", 
            "Horário criado: " + horario.getDiaSemana() + " " + horario.getHoraInicio());
        
        return horarioMapper.toDto(horario);
    }

    /**
     * Atualiza horário existente.
     */
    @CacheEvict(value = "horarios", allEntries = true)
    public HorarioDTO atualizar(Long id, HorarioDTO horarioDTO) {
        Horario horarioExistente = horarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Horário não encontrado com ID: " + id));

        validarHorario(horarioDTO);
        
        String dadosAnteriores = horarioExistente.toString();
        
        horarioMapper.updateEntityFromDto(horarioDTO, horarioExistente);
        horarioExistente = horarioRepository.save(horarioExistente);
        
        auditService.registrarOperacao("ATUALIZAR_HORARIO", 
            "Horário atualizado: " + horarioExistente.getDiaSemana(), 
            dadosAnteriores, horarioExistente.toString());
        
        return horarioMapper.toDto(horarioExistente);
    }

    /**
     * Desativa horário (soft delete).
     */
    @CacheEvict(value = "horarios", allEntries = true)
    public void desativar(Long id) {
        Horario horario = horarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Horário não encontrado com ID: " + id));

        horario.setAtivo(false);
        horarioRepository.save(horario);
        
        auditService.registrarOperacao("DESATIVAR_HORARIO", 
            "Horário desativado: " + horario.getDiaSemana() + " " + horario.getHoraInicio());
    }

    /**
     * Busca horários por dia da semana.
     */
    @Transactional(readOnly = true)
    public List<HorarioDTO> buscarPorDiaSemana(String diaSemana) {
        Horario.DiaSemana diaSemanaEnum = Horario.DiaSemana.valueOf(diaSemana.toUpperCase());
        List<Horario> horarios = horarioRepository.findByDiaSemanaAndAtivoTrueOrderByHoraInicio(diaSemanaEnum);
        return horarios.stream()
                      .map(horarioMapper::toDto)
                      .collect(Collectors.toList());
    }

    /**
     * Verifica conflitos de horário.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> verificarConflito(String diaSemana, String horaInicio, String horaFim, Long excluirId) {
        LocalTime inicio = LocalTime.parse(horaInicio);
        LocalTime fim = LocalTime.parse(horaFim);
        
        Horario.DiaSemana diaSemanaEnum = Horario.DiaSemana.valueOf(diaSemana.toUpperCase());
        List<Horario> horariosConflitantes = horarioRepository.findConflitos(diaSemanaEnum, inicio, fim, excluirId);
        
        Map<String, Object> resultado = new HashMap<>();
        resultado.put("temConflito", !horariosConflitantes.isEmpty());
        resultado.put("conflitos", horariosConflitantes.stream()
                                                      .map(horarioMapper::toDto)
                                                      .collect(Collectors.toList()));
        
        return resultado;
    }

    /**
     * Lista horários disponíveis (sem turmas).
     */
    @Transactional(readOnly = true)
    public List<HorarioDTO> listarHorariosDisponiveis(Long centroId, Long anoLetivoId) {
        // TODO: Implementar query para horários sem turmas
        return listarHorariosAtivos();
    }

    /**
     * Gera horários padrão.
     */
    @CacheEvict(value = "horarios", allEntries = true)
    public List<HorarioDTO> gerarHorariosPadrao() {
        List<HorarioDTO> horariosPadrao = Arrays.asList(
            new HorarioDTO("SABADO", LocalTime.of(9, 0), LocalTime.of(10, 0)),
            new HorarioDTO("SABADO", LocalTime.of(10, 15), LocalTime.of(11, 15)),
            new HorarioDTO("SABADO", LocalTime.of(11, 30), LocalTime.of(12, 30)),
            new HorarioDTO("DOMINGO", LocalTime.of(9, 0), LocalTime.of(10, 0)),
            new HorarioDTO("DOMINGO", LocalTime.of(10, 15), LocalTime.of(11, 15)),
            new HorarioDTO("DOMINGO", LocalTime.of(16, 0), LocalTime.of(17, 0)),
            new HorarioDTO("DOMINGO", LocalTime.of(17, 15), LocalTime.of(18, 15))
        );
        
        return horariosPadrao.stream()
                           .map(this::criar)
                           .collect(Collectors.toList());
    }

    /**
     * Limpa cache de horários.
     */
    @CacheEvict(value = "horarios", allEntries = true)
    public void limparCache() {
        auditService.registrarOperacao("LIMPAR_CACHE_HORARIOS", "Cache de horários limpo manualmente");
    }

    /**
     * Valida dados do horário.
     */
    private void validarHorario(HorarioDTO horarioDTO) {
        if (horarioDTO.getHoraInicio() != null && horarioDTO.getHoraFim() != null) {
            if (!horarioDTO.getHoraInicio().isBefore(horarioDTO.getHoraFim())) {
                throw new IllegalArgumentException("Hora de início deve ser anterior à hora de fim");
            }
        }
    }
}