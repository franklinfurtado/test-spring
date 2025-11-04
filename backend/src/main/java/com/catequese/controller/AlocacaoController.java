package com.catequese.controller;

import com.catequese.dto.AlocacaoRequestDTO;
import com.catequese.dto.AlocacaoResultadoDTO;
import com.catequese.service.AlocacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * Controller REST para motor de alocação automática de turmas.
 * Implementa simulação e aplicação de alocações.
 * 
 * @author Sistema Catequese
 */
@RestController
@RequestMapping("/api/alocacao")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Alocação", description = "Motor de alocação automática de turmas")
public class AlocacaoController {

    private final AlocacaoService alocacaoService;

    @Autowired
    public AlocacaoController(AlocacaoService alocacaoService) {
        this.alocacaoService = alocacaoService;
    }

    /**
     * Simula alocação automática de turmas.
     * 
     * @param request Parâmetros da alocação
     * @return Resultado da simulação
     */
    @PostMapping("/simular")
    @Operation(summary = "Simular alocação", 
               description = "Simula alocação automática de turmas sem persistir alterações")
    public ResponseEntity<AlocacaoResultadoDTO> simularAlocacao(@Valid @RequestBody AlocacaoRequestDTO request) {
        AlocacaoResultadoDTO resultado = alocacaoService.simularAlocacao(request);
        return ResponseEntity.ok(resultado);
    }

    /**
     * Aplica alocação automática de turmas.
     * 
     * @param request Parâmetros da alocação
     * @return Resultado da alocação aplicada
     */
    @PostMapping("/aplicar")
    @Operation(summary = "Aplicar alocação", 
               description = "Aplica alocação automática de turmas persistindo as alterações")
    public ResponseEntity<AlocacaoResultadoDTO> aplicarAlocacao(@Valid @RequestBody AlocacaoRequestDTO request) {
        AlocacaoResultadoDTO resultado = alocacaoService.aplicarAlocacao(request);
        return ResponseEntity.ok(resultado);
    }

    /**
     * Simula alocação para um centro específico.
     * 
     * @param centroId ID do centro
     * @param anoLetivoId ID do ano letivo
     * @return Resultado da simulação
     */
    @PostMapping("/simular/centro/{centroId}")
    @Operation(summary = "Simular alocação por centro")
    public ResponseEntity<AlocacaoResultadoDTO> simularAlocacaoPorCentro(
            @Parameter(description = "ID do centro") @PathVariable Long centroId,
            @Parameter(description = "ID do ano letivo") @RequestParam Long anoLetivoId) {
        
        AlocacaoResultadoDTO resultado = alocacaoService.simularAlocacaoPorCentro(centroId, anoLetivoId);
        return ResponseEntity.ok(resultado);
    }

    /**
     * Aplica alocação para um centro específico.
     * 
     * @param centroId ID do centro
     * @param anoLetivoId ID do ano letivo
     * @return Resultado da alocação aplicada
     */
    @PostMapping("/aplicar/centro/{centroId}")
    @Operation(summary = "Aplicar alocação por centro")
    public ResponseEntity<AlocacaoResultadoDTO> aplicarAlocacaoPorCentro(
            @Parameter(description = "ID do centro") @PathVariable Long centroId,
            @Parameter(description = "ID do ano letivo") @RequestParam Long anoLetivoId) {
        
        AlocacaoResultadoDTO resultado = alocacaoService.aplicarAlocacaoPorCentro(centroId, anoLetivoId);
        return ResponseEntity.ok(resultado);
    }

    /**
     * Valida configuração antes da alocação.
     * 
     * @param centroId ID do centro
     * @param anoLetivoId ID do ano letivo
     * @return Resultado da validação
     */
    @GetMapping("/validar")
    @Operation(summary = "Validar configuração", 
               description = "Valida se centro tem configuração adequada para alocação")
    public ResponseEntity<?> validarConfiguracao(
            @Parameter(description = "ID do centro") @RequestParam Long centroId,
            @Parameter(description = "ID do ano letivo") @RequestParam Long anoLetivoId) {
        
        Map<String, Object> resultado = alocacaoService.validarConfiguracao(centroId, anoLetivoId);
        return ResponseEntity.ok(resultado);
    }

    /**
     * Obtém estatísticas de alocação.
     * 
     * @param centroId ID do centro
     * @param anoLetivoId ID do ano letivo
     * @return Estatísticas de alocação
     */
    @GetMapping("/estatisticas")
    @Operation(summary = "Estatísticas de alocação")
    public ResponseEntity<?> obterEstatisticas(
            @Parameter(description = "ID do centro") @RequestParam Long centroId,
            @Parameter(description = "ID do ano letivo") @RequestParam Long anoLetivoId) {
        
        Map<String, Object> estatisticas = alocacaoService.obterEstatisticas(centroId, anoLetivoId);
        return ResponseEntity.ok(estatisticas);
    }

    /**
     * Desfaz última alocação aplicada.
     * 
     * @param centroId ID do centro
     * @param anoLetivoId ID do ano letivo
     * @return Resultado da operação
     */
    @PostMapping("/desfazer")
    @Operation(summary = "Desfazer alocação", 
               description = "Desfaz a última alocação aplicada")
    public ResponseEntity<?> desfazerAlocacao(
            @Parameter(description = "ID do centro") @RequestParam Long centroId,
            @Parameter(description = "ID do ano letivo") @RequestParam Long anoLetivoId) {
        
        alocacaoService.desfazerAlocacao(centroId, anoLetivoId);
        return ResponseEntity.ok().body("Alocação desfeita com sucesso");
    }
}