package com.catequese.controller;

import com.catequese.dto.HorarioDTO;
import com.catequese.service.HorarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;
import java.util.List;

/**
 * Controller REST para gestão de Horários.
 * Implementa cache Redis para otimização de performance.
 * 
 * @author Sistema Catequese
 */
@RestController
@RequestMapping("/api/horarios")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Horários", description = "Gestão de horários para turmas")
public class HorarioController {

    private final HorarioService horarioService;

    @Autowired
    public HorarioController(HorarioService horarioService) {
        this.horarioService = horarioService;
    }

    /**
     * Lista todos os horários ativos (com cache).
     * 
     * @return Lista de horários
     */
    @GetMapping
    @Operation(summary = "Listar horários", 
               description = "Lista todos os horários ativos ordenados por dia e hora")
    public ResponseEntity<List<HorarioDTO>> listarHorarios() {
        List<HorarioDTO> horarios = horarioService.listarHorariosAtivos();
        return ResponseEntity.ok(horarios);
    }

    /**
     * Lista horários com paginação e filtros.
     * 
     * @param diaSemana Dia da semana
     * @param horaInicio Hora de início (formato HH:mm)
     * @param horaFim Hora de fim (formato HH:mm)
     * @param pageable Configuração de paginação
     * @return Página de horários
     */
    @GetMapping("/paginado")
    @Operation(summary = "Listar horários paginado", 
               description = "Lista horários com paginação e filtros")
    public ResponseEntity<Page<HorarioDTO>> listarHorariosPaginado(
            @Parameter(description = "Dia da semana") @RequestParam(name = "dia_semana", required = false) String diaSemana,
            @Parameter(description = "Hora de início") @RequestParam(name = "hora_inicio", required = false) String horaInicio,
            @Parameter(description = "Hora de fim") @RequestParam(name = "hora_fim", required = false) String horaFim,
            @PageableDefault(size = 20, sort = {"diaSemana", "horaInicio"}) Pageable pageable) {
        
        Page<HorarioDTO> horarios = horarioService.listarComFiltros(diaSemana, horaInicio, horaFim, pageable);
        return ResponseEntity.ok(horarios);
    }

    /**
     * Busca horário por ID.
     * 
     * @param id ID do horário
     * @return Horário encontrado
     */
    @GetMapping("/{id}")
    @Operation(summary = "Buscar horário por ID")
    public ResponseEntity<HorarioDTO> buscarPorId(@PathVariable Long id) {
        HorarioDTO horario = horarioService.buscarPorId(id);
        return ResponseEntity.ok(horario);
    }

    /**
     * Cria novo horário.
     * 
     * @param horarioDTO Dados do horário
     * @return Horário criado
     */
    @PostMapping
    @Operation(summary = "Criar horário")
    public ResponseEntity<HorarioDTO> criarHorario(@Valid @RequestBody HorarioDTO horarioDTO) {
        HorarioDTO horarioCriado = horarioService.criar(horarioDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(horarioCriado);
    }

    /**
     * Atualiza horário existente.
     * 
     * @param id ID do horário
     * @param horarioDTO Dados atualizados
     * @return Horário atualizado
     */
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar horário")
    public ResponseEntity<HorarioDTO> atualizarHorario(
            @PathVariable Long id, 
            @Valid @RequestBody HorarioDTO horarioDTO) {
        HorarioDTO horarioAtualizado = horarioService.atualizar(id, horarioDTO);
        return ResponseEntity.ok(horarioAtualizado);
    }

    /**
     * Desativa horário (soft delete).
     * 
     * @param id ID do horário
     * @return Resposta sem conteúdo
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Desativar horário")
    public ResponseEntity<Void> desativarHorario(@PathVariable Long id) {
        horarioService.desativar(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Lista horários por dia da semana.
     * 
     * @param diaSemana Dia da semana
     * @return Lista de horários do dia
     */
    @GetMapping("/dia/{diaSemana}")
    @Operation(summary = "Horários por dia", 
               description = "Lista horários de um dia específico da semana")
    public ResponseEntity<List<HorarioDTO>> buscarHorariosPorDia(@PathVariable String diaSemana) {
        List<HorarioDTO> horarios = horarioService.buscarPorDiaSemana(diaSemana);
        return ResponseEntity.ok(horarios);
    }

    /**
     * Verifica conflitos de horário.
     * 
     * @param diaSemana Dia da semana
     * @param horaInicio Hora de início
     * @param horaFim Hora de fim
     * @param excluirId ID do horário a excluir da verificação (para updates)
     * @return Resultado da verificação
     */
    @GetMapping("/verificar-conflito")
    @Operation(summary = "Verificar conflito de horário", 
               description = "Verifica se existe conflito com horários existentes")
    public ResponseEntity<?> verificarConflito(
            @Parameter(description = "Dia da semana") @RequestParam String diaSemana,
            @Parameter(description = "Hora de início") @RequestParam String horaInicio,
            @Parameter(description = "Hora de fim") @RequestParam String horaFim,
            @Parameter(description = "ID a excluir da verificação") @RequestParam(required = false) Long excluirId) {
        
        Map<String, Object> resultado = horarioService.verificarConflito(diaSemana, horaInicio, horaFim, excluirId);
        return ResponseEntity.ok(resultado);
    }

    /**
     * Lista horários disponíveis (sem turmas alocadas).
     * 
     * @param centroId ID do centro (opcional)
     * @param anoLetivoId ID do ano letivo (opcional)
     * @return Lista de horários disponíveis
     */
    @GetMapping("/disponiveis")
    @Operation(summary = "Horários disponíveis", 
               description = "Lista horários sem turmas alocadas")
    public ResponseEntity<List<HorarioDTO>> listarHorariosDisponiveis(
            @Parameter(description = "ID do centro") @RequestParam(required = false) Long centroId,
            @Parameter(description = "ID do ano letivo") @RequestParam(required = false) Long anoLetivoId) {
        
        List<HorarioDTO> horarios = horarioService.listarHorariosDisponiveis(centroId, anoLetivoId);
        return ResponseEntity.ok(horarios);
    }

    /**
     * Gera horários padrão para a semana.
     * 
     * @return Lista de horários criados
     */
    @PostMapping("/gerar-padrao")
    @Operation(summary = "Gerar horários padrão", 
               description = "Cria horários padrão para sábado e domingo")
    public ResponseEntity<List<HorarioDTO>> gerarHorariosPadrao() {
        List<HorarioDTO> horarios = horarioService.gerarHorariosPadrao();
        return ResponseEntity.ok(horarios);
    }

    /**
     * Limpa cache de horários.
     * 
     * @return Resposta de sucesso
     */
    @PostMapping("/limpar-cache")
    @Operation(summary = "Limpar cache", 
               description = "Limpa cache Redis dos horários")
    public ResponseEntity<?> limparCache() {
        horarioService.limparCache();
        return ResponseEntity.ok().body("Cache de horários limpo com sucesso");
    }
}