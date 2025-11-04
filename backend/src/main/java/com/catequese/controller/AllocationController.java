package com.catequese.controller;

import com.catequese.dto.AllocationRequestDTO;
import com.catequese.dto.AllocationResultDTO;
import com.catequese.dto.AllocationSimulationDTO;
import com.catequese.service.AllocationEngineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
// Validation import removed - using basic validation in service layer
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller REST para o Motor de Alocação de Turmas.
 * 
 * Fornece endpoints para simulação e aplicação de alocação automática de catecúmenos em turmas,
 * considerando regras de idade, capacidade de salas, disponibilidade de catequistas e otimização
 * de recursos.
 * 
 * @author Sistema de Gestão de Catequese
 */
@RestController
@RequestMapping("/api/allocate")
@Tag(name = "Alocação de Turmas", description = "Motor inteligente de alocação automática de turmas")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AllocationController {
    
    private static final Logger logger = LoggerFactory.getLogger(AllocationController.class);
    
    @Autowired
    private AllocationEngineService allocationEngineService;
    
    /**
     * Simula a alocação de turmas sem persistir dados.
     * 
     * Executa o algoritmo de alocação e retorna um relatório detalhado com:
     * - Turmas que seriam criadas
     * - Estudantes que não puderam ser alocados (overflow)
     * - Sugestões para otimização
     * - Métricas de qualidade da alocação
     * 
     * @param request Parâmetros da simulação
     * @return Resultado detalhado da simulação
     */
    @PostMapping("/simulate")
    @Operation(
        summary = "Simular alocação de turmas",
        description = "Executa simulação do algoritmo de alocação sem persistir dados no banco. " +
                     "Retorna relatório detalhado com turmas propostas, overflow e sugestões."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Simulação executada com sucesso"),
        @ApiResponse(responseCode = "400", description = "Parâmetros inválidos"),
        @ApiResponse(responseCode = "404", description = "Centro, etapa ou horário não encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno durante simulação")
    })
    @PreAuthorize("hasRole('ADMIN') or hasRole('COORDENADOR')")
    public ResponseEntity<AllocationSimulationDTO> simulateAllocation(
            @Parameter(description = "Parâmetros da simulação de alocação", required = true)
            @RequestBody AllocationRequestDTO request) {
        
        logger.info("Recebida requisição de simulação de alocação: {}", request);
        
        try {
            // Validar parâmetros básicos
            validateAllocationRequest(request);
            
            // Executar simulação
            AllocationSimulationDTO simulation = allocationEngineService.simulateAllocation(request);
            
            logger.info("Simulação concluída com sucesso. Turmas: {}, Overflow: {}, Tempo: {}ms",
                       simulation.getTotalClassesCreated(),
                       simulation.getTotalOverflowStudents(),
                       simulation.getExecutionTimeMs());
            
            return ResponseEntity.ok(simulation);
            
        } catch (IllegalArgumentException e) {
            logger.warn("Parâmetros inválidos para simulação: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
            
        } catch (Exception e) {
            logger.error("Erro durante simulação de alocação", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Aplica a alocação de turmas persistindo no banco de dados.
     * 
     * Executa o algoritmo de alocação e persiste:
     * - Turmas criadas
     * - Matrículas dos estudantes
     * - Associações com catequistas e salas
     * 
     * @param request Parâmetros da alocação
     * @return Resultado da aplicação com IDs das entidades criadas
     */
    @PostMapping("/apply")
    @Operation(
        summary = "Aplicar alocação de turmas",
        description = "Executa o algoritmo de alocação e persiste as turmas, matrículas e associações " +
                     "no banco de dados. Operação irreversível que cria dados reais no sistema."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Alocação aplicada com sucesso"),
        @ApiResponse(responseCode = "400", description = "Parâmetros inválidos ou turmas já existem"),
        @ApiResponse(responseCode = "404", description = "Centro, etapa ou horário não encontrado"),
        @ApiResponse(responseCode = "409", description = "Conflito - turmas já existem para este contexto"),
        @ApiResponse(responseCode = "500", description = "Erro interno durante aplicação")
    })
    @PreAuthorize("hasRole('ADMIN') or hasRole('COORDENADOR')")
    public ResponseEntity<AllocationResultDTO> applyAllocation(
            @Parameter(description = "Parâmetros da alocação a ser aplicada", required = true)
            @RequestBody AllocationRequestDTO request) {
        
        logger.info("Recebida requisição de aplicação de alocação: {}", request);
        
        try {
            // Validar parâmetros básicos
            validateAllocationRequest(request);
            
            // Executar alocação
            AllocationResultDTO result = allocationEngineService.applyAllocation(request);
            
            if (result.getSuccess()) {
                logger.info("Alocação aplicada com sucesso. Turmas criadas: {}, Matrículas: {}, Tempo: {}ms",
                           result.getTotalClassesCreated(),
                           result.getTotalEnrollmentsCreated(),
                           result.getExecutionTimeMs());
                
                return ResponseEntity.ok(result);
            } else {
                logger.warn("Falha na aplicação de alocação: {}", result.getMessage());
                return ResponseEntity.status(HttpStatus.CONFLICT).body(result);
            }
            
        } catch (IllegalArgumentException e) {
            logger.warn("Parâmetros inválidos para aplicação: {}", e.getMessage());
            AllocationResultDTO errorResult = new AllocationResultDTO(false, e.getMessage());
            return ResponseEntity.badRequest().body(errorResult);
            
        } catch (IllegalStateException e) {
            logger.warn("Estado inválido para aplicação: {}", e.getMessage());
            AllocationResultDTO errorResult = new AllocationResultDTO(false, e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResult);
            
        } catch (Exception e) {
            logger.error("Erro durante aplicação de alocação", e);
            AllocationResultDTO errorResult = new AllocationResultDTO(false, 
                "Erro interno durante aplicação: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResult);
        }
    }
    
    /**
     * Retorna informações sobre o algoritmo de alocação.
     * 
     * @return Metadados do algoritmo, parâmetros padrão e versão
     */
    @GetMapping("/algorithm-info")
    @Operation(
        summary = "Informações do algoritmo",
        description = "Retorna metadados sobre o algoritmo de alocação, incluindo versão, " +
                     "parâmetros padrão e configurações disponíveis."
    )
    @ApiResponse(responseCode = "200", description = "Informações retornadas com sucesso")
    public ResponseEntity<Map<String, Object>> getAlgorithmInfo() {
        
        Map<String, Object> algorithmInfo = new HashMap<>();
        
        algorithmInfo.put("version", "1.0.0");
        algorithmInfo.put("algorithm", "Intelligent Class Allocation Engine");
        algorithmInfo.put("complexity", "O(n log n)");
        algorithmInfo.put("description", "Motor inteligente de alocação de turmas com otimização por idade, capacidade e preferências");
        
        // Parâmetros padrão
        Map<String, Object> defaultParams = new HashMap<>();
        defaultParams.put("minStudentsPerClass", 8);
        defaultParams.put("maxStudentsPerClass", 25);
        defaultParams.put("idealStudentsPerClass", 15);
        defaultParams.put("maxAgeGapInClass", 3);
        defaultParams.put("prioritizeAgeGrouping", true);
        defaultParams.put("preferExperiencedTeachers", true);
        defaultParams.put("optimizeRoomCapacity", true);
        
        algorithmInfo.put("defaultParameters", defaultParams);
        
        // Recursos suportados
        algorithmInfo.put("features", new String[]{
            "Agrupamento por faixa etária",
            "Otimização de capacidade de salas",
            "Priorização de catequistas experientes",
            "Geração de relatórios de overflow",
            "Sugestões automáticas para problemas",
            "Simulação sem persistência",
            "Métricas de qualidade da alocação"
        });
        
        return ResponseEntity.ok(algorithmInfo);
    }
    
    /**
     * Endpoint para validar parâmetros de alocação sem executar o algoritmo.
     * 
     * @param request Parâmetros a serem validados
     * @return Resultado da validação
     */
    @PostMapping("/validate")
    @Operation(
        summary = "Validar parâmetros de alocação",
        description = "Valida os parâmetros de alocação sem executar o algoritmo. " +
                     "Útil para validação prévia em interfaces de usuário."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Parâmetros válidos"),
        @ApiResponse(responseCode = "400", description = "Parâmetros inválidos")
    })
    public ResponseEntity<Map<String, Object>> validateAllocationParameters(
            @Parameter(description = "Parâmetros a serem validados", required = true)
            @RequestBody AllocationRequestDTO request) {
        
        Map<String, Object> validationResult = new HashMap<>();
        
        try {
            validateAllocationRequest(request);
            
            validationResult.put("valid", true);
            validationResult.put("message", "Parâmetros válidos");
            
            // Adicionar informações contextuais
            validationResult.put("estimatedStudents", "Será calculado durante execução");
            validationResult.put("availableRooms", "Será calculado durante execução");
            validationResult.put("availableTeachers", "Será calculado durante execução");
            
            return ResponseEntity.ok(validationResult);
            
        } catch (IllegalArgumentException e) {
            validationResult.put("valid", false);
            validationResult.put("message", e.getMessage());
            
            return ResponseEntity.badRequest().body(validationResult);
        }
    }
    
    /**
     * Valida os parâmetros básicos da requisição de alocação.
     * 
     * @param request Requisição a ser validada
     * @throws IllegalArgumentException Se algum parâmetro for inválido
     */
    private void validateAllocationRequest(AllocationRequestDTO request) {
        if (request.getCentroId() == null || request.getCentroId() <= 0) {
            throw new IllegalArgumentException("ID do centro deve ser um número positivo");
        }
        
        if (request.getEtapaId() == null || request.getEtapaId() <= 0) {
            throw new IllegalArgumentException("ID da etapa deve ser um número positivo");
        }
        
        if (request.getHorarioId() == null || request.getHorarioId() <= 0) {
            throw new IllegalArgumentException("ID do horário deve ser um número positivo");
        }
        
        if (request.getAnoLetivo() == null || request.getAnoLetivo() < 2020 || request.getAnoLetivo() > 2030) {
            throw new IllegalArgumentException("Ano letivo deve estar entre 2020 e 2030");
        }
        
        // Validar parâmetros opcionais se fornecidos
        if (request.getMinStudentsPerClass() != null && request.getMaxStudentsPerClass() != null) {
            if (request.getMinStudentsPerClass() >= request.getMaxStudentsPerClass()) {
                throw new IllegalArgumentException("Mínimo de estudantes deve ser menor que o máximo");
            }
        }
        
        if (request.getIdealStudentsPerClass() != null) {
            if (request.getMinStudentsPerClass() != null && 
                request.getIdealStudentsPerClass() < request.getMinStudentsPerClass()) {
                throw new IllegalArgumentException("Número ideal deve ser maior ou igual ao mínimo");
            }
            
            if (request.getMaxStudentsPerClass() != null && 
                request.getIdealStudentsPerClass() > request.getMaxStudentsPerClass()) {
                throw new IllegalArgumentException("Número ideal deve ser menor ou igual ao máximo");
            }
        }
    }
}