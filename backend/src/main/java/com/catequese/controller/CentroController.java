package com.catequese.controller;

import com.catequese.dto.CentroDTO;
import com.catequese.service.CentroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.persistence.EntityNotFoundException;
import javax.validation.Valid;
import java.util.List;

/**
 * Controller REST para gestão de Centros de Catequese.
 * Expõe endpoints para operações CRUD de centros com paginação e filtros avançados.
 * 
 * @author Sistema Catequese
 */
@RestController
@RequestMapping("/api/centros")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Centros", description = "Gestão de Centros de Catequese")
public class CentroController {

    private final CentroService centroService;

    @Autowired
    public CentroController(CentroService centroService) {
        this.centroService = centroService;
    }

    /**
     * Lista centros com paginação e filtros avançados.
     */
    @GetMapping
    @Operation(summary = "Listar centros", description = "Lista centros com paginação e filtros avançados")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de centros retornada com sucesso",
                    content = @Content(schema = @Schema(implementation = Page.class)))
    })
    public ResponseEntity<Page<CentroDTO>> listarCentros(
            @PageableDefault(size = 20, sort = "nome") Pageable pageable,
            @Parameter(description = "Filtro por nome (busca parcial)") 
            @RequestParam(required = false) String nome,
            @Parameter(description = "Filtro por ID do coordenador") 
            @RequestParam(required = false) Long coordenadorId,
            @Parameter(description = "Filtro por status ativo") 
            @RequestParam(required = false) Boolean ativo) {
        
        Page<CentroDTO> centros = centroService.listarCentros(pageable, nome, coordenadorId, ativo);
        return ResponseEntity.ok(centros);
    }

    /**
     * Lista todos os centros ativos (para cache/dropdown).
     */
    @GetMapping("/ativos")
    @Operation(summary = "Listar centros ativos", description = "Lista todos os centros ativos para uso em dropdowns")
    @ApiResponse(responseCode = "200", description = "Lista de centros ativos")
    public ResponseEntity<List<CentroDTO>> listarCentrosAtivos() {
        List<CentroDTO> centros = centroService.listarCentrosAtivos();
        return ResponseEntity.ok(centros);
    }

    /**
     * Lista centros com estatísticas agregadas.
     * TODO: Implementar quando relacionamentos estiverem completos
     */
    // @GetMapping("/estatisticas")
    // @Operation(summary = "Centros com estatísticas", description = "Lista centros com estatísticas agregadas (salas, turmas, catecúmenos)")
    // @ApiResponse(responseCode = "200", description = "Lista de centros com estatísticas")
    // public ResponseEntity<List<CentroDTO>> listarCentrosComEstatisticas() {
    //     List<CentroDTO> centros = centroService.buscarCentrosComEstatisticas();
    //     return ResponseEntity.ok(centros);
    // }

    /**
     * Busca centro por ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Buscar centro por ID", description = "Busca um centro específico pelo seu ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Centro encontrado",
                    content = @Content(schema = @Schema(implementation = CentroDTO.class))),
        @ApiResponse(responseCode = "404", description = "Centro não encontrado")
    })
    public ResponseEntity<CentroDTO> buscarCentroPorId(
            @Parameter(description = "ID do centro", required = true) 
            @PathVariable Long id) {
        try {
            CentroDTO centro = centroService.buscarPorId(id);
            return ResponseEntity.ok(centro);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Busca centros por coordenador.
     */
    @GetMapping("/coordenador/{coordenadorId}")
    @Operation(summary = "Buscar centros por coordenador", description = "Lista centros geridos por um coordenador específico")
    @ApiResponse(responseCode = "200", description = "Lista de centros do coordenador")
    public ResponseEntity<List<CentroDTO>> buscarCentrosPorCoordenador(
            @Parameter(description = "ID do coordenador", required = true) 
            @PathVariable Long coordenadorId) {
        List<CentroDTO> centros = centroService.buscarPorCoordenador(coordenadorId);
        return ResponseEntity.ok(centros);
    }

    /**
     * Cria um novo centro.
     */
    @PostMapping
    @Operation(summary = "Criar centro", description = "Cria um novo centro de catequese")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Centro criado com sucesso",
                    content = @Content(schema = @Schema(implementation = CentroDTO.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos ou nome duplicado")
    })
    public ResponseEntity<?> criarCentro(
            @Parameter(description = "Dados do centro a ser criado", required = true)
            @Valid @RequestBody CentroDTO centroDTO) {
        try {
            CentroDTO centroCriado = centroService.criarCentro(centroDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(centroCriado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    /**
     * Atualiza um centro existente.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar centro", description = "Atualiza os dados de um centro existente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Centro atualizado com sucesso",
                    content = @Content(schema = @Schema(implementation = CentroDTO.class))),
        @ApiResponse(responseCode = "404", description = "Centro não encontrado"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos ou nome duplicado")
    })
    public ResponseEntity<?> atualizarCentro(
            @Parameter(description = "ID do centro", required = true) 
            @PathVariable Long id,
            @Parameter(description = "Dados atualizados do centro", required = true)
            @Valid @RequestBody CentroDTO centroDTO) {
        try {
            CentroDTO centroAtualizado = centroService.atualizarCentro(id, centroDTO);
            return ResponseEntity.ok(centroAtualizado);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    /**
     * Desativa um centro (soft delete).
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Desativar centro", description = "Desativa um centro (soft delete)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Centro desativado com sucesso"),
        @ApiResponse(responseCode = "404", description = "Centro não encontrado")
    })
    public ResponseEntity<Void> desativarCentro(
            @Parameter(description = "ID do centro", required = true) 
            @PathVariable Long id) {
        try {
            centroService.desativarCentro(id);
            return ResponseEntity.noContent().build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Classe para resposta de erro.
     */
    public static class ErrorResponse {
        private String message;

        public ErrorResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}