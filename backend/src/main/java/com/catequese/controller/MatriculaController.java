package com.catequese.controller;

import com.catequese.dto.MatriculaDTO;
import com.catequese.service.MatriculaService;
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

/**
 * Controller REST para gestão de Matrículas.
 * Implementa validações de negócio para idade e pré-requisitos.
 * 
 * @author Sistema Catequese
 */
@RestController
@RequestMapping("/api/matriculas")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Matrículas", description = "Gestão de matrículas de catecúmenos")
public class MatriculaController {

    private final MatriculaService matriculaService;

    @Autowired
    public MatriculaController(MatriculaService matriculaService) {
        this.matriculaService = matriculaService;
    }

    /**
     * Lista matrículas com paginação e filtros.
     * 
     * @param centro ID do centro
     * @param etapa ID da etapa
     * @param anoLetivo ID do ano letivo
     * @param estado Estado da matrícula
     * @param catecumeno ID do catecúmeno
     * @param pageable Configuração de paginação
     * @return Página de matrículas
     */
    @GetMapping
    @Operation(summary = "Listar matrículas", 
               description = "Lista matrículas com paginação e filtros avançados")
    public ResponseEntity<Page<MatriculaDTO>> listarMatriculas(
            @Parameter(description = "ID do centro") @RequestParam(required = false) Long centro,
            @Parameter(description = "ID da etapa") @RequestParam(required = false) Long etapa,
            @Parameter(description = "ID do ano letivo") @RequestParam(name = "ano_letivo", required = false) Long anoLetivo,
            @Parameter(description = "Estado da matrícula") @RequestParam(required = false) String estado,
            @Parameter(description = "ID do catecúmeno") @RequestParam(required = false) Long catecumeno,
            @PageableDefault(size = 20, sort = "dataMatricula") Pageable pageable) {
        
        Page<MatriculaDTO> matriculas = matriculaService.listarComFiltros(
            centro, etapa, anoLetivo, estado, catecumeno, pageable);
        
        return ResponseEntity.ok(matriculas);
    }

    /**
     * Busca matrícula por ID.
     * 
     * @param id ID da matrícula
     * @return Matrícula encontrada
     */
    @GetMapping("/{id}")
    @Operation(summary = "Buscar matrícula por ID")
    public ResponseEntity<MatriculaDTO> buscarPorId(@PathVariable Long id) {
        MatriculaDTO matricula = matriculaService.buscarPorId(id);
        return ResponseEntity.ok(matricula);
    }

    /**
     * Cria nova matrícula com validações de idade e pré-requisitos.
     * 
     * @param matriculaDTO Dados da matrícula
     * @return Matrícula criada
     */
    @PostMapping
    @Operation(summary = "Criar matrícula", 
               description = "Cria matrícula validando idade e pré-requisitos da etapa")
    public ResponseEntity<MatriculaDTO> criarMatricula(@Valid @RequestBody MatriculaDTO matriculaDTO) {
        MatriculaDTO matriculaCriada = matriculaService.criar(matriculaDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(matriculaCriada);
    }

    /**
     * Atualiza matrícula existente.
     * 
     * @param id ID da matrícula
     * @param matriculaDTO Dados atualizados
     * @return Matrícula atualizada
     */
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar matrícula")
    public ResponseEntity<MatriculaDTO> atualizarMatricula(
            @PathVariable Long id, 
            @Valid @RequestBody MatriculaDTO matriculaDTO) {
        MatriculaDTO matriculaAtualizada = matriculaService.atualizar(id, matriculaDTO);
        return ResponseEntity.ok(matriculaAtualizada);
    }

    /**
     * Confirma matrícula pendente.
     * 
     * @param id ID da matrícula
     * @return Matrícula confirmada
     */
    @PostMapping("/{id}/confirmar")
    @Operation(summary = "Confirmar matrícula", 
               description = "Confirma matrícula pendente aplicando regras de negócio")
    public ResponseEntity<MatriculaDTO> confirmarMatricula(@PathVariable Long id) {
        MatriculaDTO matriculaConfirmada = matriculaService.confirmar(id);
        return ResponseEntity.ok(matriculaConfirmada);
    }

    /**
     * Cancela matrícula.
     * 
     * @param id ID da matrícula
     * @param motivo Motivo do cancelamento
     * @return Resposta sem conteúdo
     */
    @PostMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar matrícula")
    public ResponseEntity<Void> cancelarMatricula(
            @PathVariable Long id,
            @Parameter(description = "Motivo do cancelamento") @RequestParam(required = false) String motivo) {
        matriculaService.cancelar(id, motivo);
        return ResponseEntity.noContent().build();
    }

    /**
     * Valida se catecúmeno pode ser matriculado na etapa.
     * 
     * @param catecumenoId ID do catecúmeno
     * @param etapaId ID da etapa
     * @return Resultado da validação
     */
    @GetMapping("/validar")
    @Operation(summary = "Validar matrícula", 
               description = "Valida se catecúmeno pode ser matriculado na etapa")
    public ResponseEntity<?> validarMatricula(
            @Parameter(description = "ID do catecúmeno") @RequestParam Long catecumenoId,
            @Parameter(description = "ID da etapa") @RequestParam Long etapaId) {
        
        Map<String, Object> resultado = matriculaService.validarMatricula(catecumenoId, etapaId);
        return ResponseEntity.ok(resultado);
    }

    /**
     * Lista matrículas pendentes de confirmação.
     * 
     * @param pageable Configuração de paginação
     * @return Página de matrículas pendentes
     */
    @GetMapping("/pendentes")
    @Operation(summary = "Listar matrículas pendentes")
    public ResponseEntity<Page<MatriculaDTO>> listarMatriculasPendentes(
            @PageableDefault(size = 20, sort = "dataMatricula") Pageable pageable) {
        
        Page<MatriculaDTO> matriculasPendentes = matriculaService.listarPendentes(pageable);
        return ResponseEntity.ok(matriculasPendentes);
    }

    /**
     * Promove catecúmenos aprovados para próxima etapa.
     * 
     * @param anoLetivoId ID do ano letivo
     * @param etapaId ID da etapa atual
     * @return Número de promoções realizadas
     */
    @PostMapping("/promover")
    @Operation(summary = "Promover catecúmenos", 
               description = "Promove catecúmenos aprovados para próxima etapa")
    public ResponseEntity<?> promoverCatecumenos(
            @Parameter(description = "ID do ano letivo") @RequestParam Long anoLetivoId,
            @Parameter(description = "ID da etapa atual") @RequestParam Long etapaId) {
        
        int promocoes = matriculaService.promoverCatecumenos(anoLetivoId, etapaId);
        return ResponseEntity.ok().body("Promovidos " + promocoes + " catecúmenos");
    }
}