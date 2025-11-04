package com.catequese.controller;

import com.catequese.dto.EtapaDTO;
import com.catequese.service.EtapaService;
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
 * Controller REST para gestão de Etapas Catequéticas.
 * Implementa cache Redis para otimização de performance.
 * 
 * @author Sistema Catequese
 */
@RestController
@RequestMapping("/api/etapas")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Etapas", description = "Gestão de etapas catequéticas")
public class EtapaController {

    private final EtapaService etapaService;

    @Autowired
    public EtapaController(EtapaService etapaService) {
        this.etapaService = etapaService;
    }

    /**
     * Lista todas as etapas ativas (com cache).
     * 
     * @return Lista de etapas
     */
    @GetMapping
    @Operation(summary = "Listar etapas", 
               description = "Lista todas as etapas ativas ordenadas por sequência")
    public ResponseEntity<List<EtapaDTO>> listarEtapas() {
        List<EtapaDTO> etapas = etapaService.listarEtapasAtivas();
        return ResponseEntity.ok(etapas);
    }

    /**
     * Lista etapas com paginação e filtros.
     * 
     * @param nome Nome para busca parcial
     * @param idadeMin Idade mínima
     * @param idadeMax Idade máxima
     * @param intensivo Filtro por etapas intensivas
     * @param pageable Configuração de paginação
     * @return Página de etapas
     */
    @GetMapping("/paginado")
    @Operation(summary = "Listar etapas paginado", 
               description = "Lista etapas com paginação e filtros avançados")
    public ResponseEntity<Page<EtapaDTO>> listarEtapasPaginado(
            @Parameter(description = "Nome para busca") @RequestParam(required = false) String nome,
            @Parameter(description = "Idade mínima") @RequestParam(name = "idade_min", required = false) Integer idadeMin,
            @Parameter(description = "Idade máxima") @RequestParam(name = "idade_max", required = false) Integer idadeMax,
            @Parameter(description = "Apenas etapas intensivas") @RequestParam(required = false) Boolean intensivo,
            @PageableDefault(size = 20, sort = "ordemSequencial") Pageable pageable) {
        
        Page<EtapaDTO> etapas = etapaService.listarComFiltros(nome, idadeMin, idadeMax, intensivo, pageable);
        return ResponseEntity.ok(etapas);
    }

    /**
     * Busca etapa por ID.
     * 
     * @param id ID da etapa
     * @return Etapa encontrada
     */
    @GetMapping("/{id}")
    @Operation(summary = "Buscar etapa por ID")
    public ResponseEntity<EtapaDTO> buscarPorId(@PathVariable Long id) {
        EtapaDTO etapa = etapaService.buscarPorId(id);
        return ResponseEntity.ok(etapa);
    }

    /**
     * Cria nova etapa.
     * 
     * @param etapaDTO Dados da etapa
     * @return Etapa criada
     */
    @PostMapping
    @Operation(summary = "Criar etapa")
    public ResponseEntity<EtapaDTO> criarEtapa(@Valid @RequestBody EtapaDTO etapaDTO) {
        EtapaDTO etapaCriada = etapaService.criar(etapaDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(etapaCriada);
    }

    /**
     * Atualiza etapa existente.
     * 
     * @param id ID da etapa
     * @param etapaDTO Dados atualizados
     * @return Etapa atualizada
     */
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar etapa")
    public ResponseEntity<EtapaDTO> atualizarEtapa(
            @PathVariable Long id, 
            @Valid @RequestBody EtapaDTO etapaDTO) {
        EtapaDTO etapaAtualizada = etapaService.atualizar(id, etapaDTO);
        return ResponseEntity.ok(etapaAtualizada);
    }

    /**
     * Desativa etapa (soft delete).
     * 
     * @param id ID da etapa
     * @return Resposta sem conteúdo
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Desativar etapa")
    public ResponseEntity<Void> desativarEtapa(@PathVariable Long id) {
        etapaService.desativar(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Busca próxima etapa na sequência.
     * 
     * @param id ID da etapa atual
     * @return Próxima etapa ou 404 se não existir
     */
    @GetMapping("/{id}/proxima")
    @Operation(summary = "Buscar próxima etapa", 
               description = "Busca a próxima etapa na sequência catequética")
    public ResponseEntity<EtapaDTO> buscarProximaEtapa(@PathVariable Long id) {
        EtapaDTO proximaEtapa = etapaService.buscarProximaEtapa(id);
        return ResponseEntity.ok(proximaEtapa);
    }

    /**
     * Busca etapa anterior na sequência.
     * 
     * @param id ID da etapa atual
     * @return Etapa anterior ou 404 se não existir
     */
    @GetMapping("/{id}/anterior")
    @Operation(summary = "Buscar etapa anterior", 
               description = "Busca a etapa anterior na sequência catequética")
    public ResponseEntity<EtapaDTO> buscarEtapaAnterior(@PathVariable Long id) {
        EtapaDTO etapaAnterior = etapaService.buscarEtapaAnterior(id);
        return ResponseEntity.ok(etapaAnterior);
    }

    /**
     * Valida se catecúmeno pode ser matriculado na etapa.
     * 
     * @param id ID da etapa
     * @param idade Idade do catecúmeno
     * @return Resultado da validação
     */
    @GetMapping("/{id}/validar-idade")
    @Operation(summary = "Validar idade para etapa", 
               description = "Valida se idade é compatível com a etapa")
    public ResponseEntity<?> validarIdadeParaEtapa(
            @PathVariable Long id,
            @Parameter(description = "Idade do catecúmeno") @RequestParam Integer idade) {
        
        Map<String, Object> resultado = etapaService.validarIdadeParaEtapa(id, idade);
        return ResponseEntity.ok(resultado);
    }

    /**
     * Lista etapas disponíveis para uma idade específica.
     * 
     * @param idade Idade do catecúmeno
     * @return Lista de etapas compatíveis
     */
    @GetMapping("/por-idade/{idade}")
    @Operation(summary = "Etapas por idade", 
               description = "Lista etapas compatíveis com a idade especificada")
    public ResponseEntity<List<EtapaDTO>> buscarEtapasPorIdade(@PathVariable Integer idade) {
        List<EtapaDTO> etapas = etapaService.buscarEtapasPorIdade(idade);
        return ResponseEntity.ok(etapas);
    }

    /**
     * Reordena etapas na sequência.
     * 
     * @param novaOrdem Lista com IDs das etapas na nova ordem
     * @return Resposta de sucesso
     */
    @PutMapping("/reordenar")
    @Operation(summary = "Reordenar etapas", 
               description = "Reordena etapas na sequência catequética")
    public ResponseEntity<?> reordenarEtapas(@RequestBody List<Long> novaOrdem) {
        etapaService.reordenarEtapas(novaOrdem);
        return ResponseEntity.ok().body("Etapas reordenadas com sucesso");
    }

    /**
     * Limpa cache de etapas.
     * 
     * @return Resposta de sucesso
     */
    @PostMapping("/limpar-cache")
    @Operation(summary = "Limpar cache", 
               description = "Limpa cache Redis das etapas")
    public ResponseEntity<?> limparCache() {
        etapaService.limparCache();
        return ResponseEntity.ok().body("Cache de etapas limpo com sucesso");
    }
}