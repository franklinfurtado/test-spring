package com.catequese.controller;

import com.catequese.dto.CatecumenoDTO;
import com.catequese.service.CatecumenoService;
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

/**
 * Controller REST para gestão de Catecúmenos.
 * Suporta paginação e filtros avançados.
 * 
 * @author Sistema Catequese
 */
@RestController
@RequestMapping("/api/catecumenos")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Catecúmenos", description = "Gestão de catecúmenos")
public class CatecumenoController {

    private final CatecumenoService catecumenoService;

    @Autowired
    public CatecumenoController(CatecumenoService catecumenoService) {
        this.catecumenoService = catecumenoService;
    }

    /**
     * Lista catecúmenos com paginação e filtros.
     * 
     * @param centro ID do centro
     * @param etapa ID da etapa
     * @param idadeMin Idade mínima
     * @param idadeMax Idade máxima
     * @param nome Nome para busca parcial
     * @param anoLetivo ID do ano letivo
     * @param pageable Configuração de paginação
     * @return Página de catecúmenos
     */
    @GetMapping
    @Operation(summary = "Listar catecúmenos", 
               description = "Lista catecúmenos com paginação e filtros avançados")
    public ResponseEntity<Page<CatecumenoDTO>> listarCatecumenos(
            @Parameter(description = "ID do centro") @RequestParam(required = false) Long centro,
            @Parameter(description = "ID da etapa") @RequestParam(required = false) Long etapa,
            @Parameter(description = "Idade mínima") @RequestParam(name = "idade_min", required = false) Integer idadeMin,
            @Parameter(description = "Idade máxima") @RequestParam(name = "idade_max", required = false) Integer idadeMax,
            @Parameter(description = "Nome para busca") @RequestParam(required = false) String nome,
            @Parameter(description = "ID do ano letivo") @RequestParam(name = "ano_letivo", required = false) Long anoLetivo,
            @PageableDefault(size = 20, sort = "nome") Pageable pageable) {
        
        Page<CatecumenoDTO> catecumenos = catecumenoService.listarComFiltros(
            centro, etapa, idadeMin, idadeMax, nome, anoLetivo, pageable);
        
        return ResponseEntity.ok(catecumenos);
    }

    /**
     * Busca catecúmeno por ID.
     * 
     * @param id ID do catecúmeno
     * @return Catecúmeno encontrado
     */
    @GetMapping("/{id}")
    @Operation(summary = "Buscar catecúmeno por ID")
    public ResponseEntity<CatecumenoDTO> buscarPorId(@PathVariable Long id) {
        CatecumenoDTO catecumeno = catecumenoService.buscarPorId(id);
        return ResponseEntity.ok(catecumeno);
    }

    /**
     * Cria novo catecúmeno.
     * 
     * @param catecumenoDTO Dados do catecúmeno
     * @return Catecúmeno criado
     */
    @PostMapping
    @Operation(summary = "Criar catecúmeno")
    public ResponseEntity<CatecumenoDTO> criarCatecumeno(@Valid @RequestBody CatecumenoDTO catecumenoDTO) {
        CatecumenoDTO catecumenoCriado = catecumenoService.criar(catecumenoDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(catecumenoCriado);
    }

    /**
     * Atualiza catecúmeno existente.
     * 
     * @param id ID do catecúmeno
     * @param catecumenoDTO Dados atualizados
     * @return Catecúmeno atualizado
     */
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar catecúmeno")
    public ResponseEntity<CatecumenoDTO> atualizarCatecumeno(
            @PathVariable Long id, 
            @Valid @RequestBody CatecumenoDTO catecumenoDTO) {
        CatecumenoDTO catecumenoAtualizado = catecumenoService.atualizar(id, catecumenoDTO);
        return ResponseEntity.ok(catecumenoAtualizado);
    }

    /**
     * Remove catecúmeno (soft delete).
     * 
     * @param id ID do catecúmeno
     * @return Resposta sem conteúdo
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Remover catecúmeno")
    public ResponseEntity<Void> removerCatecumeno(@PathVariable Long id) {
        catecumenoService.remover(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Busca histórico de sacramentos do catecúmeno.
     * 
     * @param id ID do catecúmeno
     * @return Lista de sacramentos realizados
     */
    @GetMapping("/{id}/sacramentos")
    @Operation(summary = "Histórico de sacramentos do catecúmeno")
    public ResponseEntity<?> buscarHistoricoSacramentos(@PathVariable Long id) {
        // TODO: Implementar busca de histórico de sacramentos
        return ResponseEntity.ok().build();
    }
}