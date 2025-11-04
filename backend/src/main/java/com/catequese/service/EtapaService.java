package com.catequese.service;

import com.catequese.dto.EtapaDTO;
import com.catequese.entity.Etapa;
import com.catequese.mapper.EtapaMapper;
import com.catequese.repository.EtapaRepository;
import com.catequese.specification.EtapaSpecification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * Serviço para gestão de Etapas Catequéticas.
 * Implementa cache Redis e validações de negócio.
 * 
 * @author Sistema Catequese
 */
@Service
@Transactional
public class EtapaService {

    private final EtapaRepository etapaRepository;
    private final EtapaMapper etapaMapper;
    private final AuditService auditService;

    @Autowired
    public EtapaService(EtapaRepository etapaRepository, 
                       EtapaMapper etapaMapper,
                       AuditService auditService) {
        this.etapaRepository = etapaRepository;
        this.etapaMapper = etapaMapper;
        this.auditService = auditService;
    }

    /**
     * Lista todas as etapas ativas ordenadas por sequência (com cache).
     * 
     * @return Lista de etapas ativas
     */
    @Cacheable(value = "etapas", key = "'todas-ativas'")
    @Transactional(readOnly = true)
    public List<EtapaDTO> listarEtapasAtivas() {
        List<Etapa> etapas = etapaRepository.findByAtivoTrueOrderByOrdemSequencial();
        return etapas.stream()
                    .map(etapaMapper::toDTO)
                    .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Lista etapas com filtros e paginação.
     * 
     * @param nome Nome para busca parcial
     * @param idadeMin Idade mínima
     * @param idadeMax Idade máxima
     * @param intensivo Filtro por etapas intensivas
     * @param pageable Configuração de paginação
     * @return Página de etapas
     */
    @Transactional(readOnly = true)
    public Page<EtapaDTO> listarComFiltros(String nome, Integer idadeMin, Integer idadeMax, 
                                          Boolean intensivo, Pageable pageable) {
        
        Specification<Etapa> spec = Specification.where(EtapaSpecification.ativa())
                .and(EtapaSpecification.porNome(nome))
                .and(EtapaSpecification.porIdadeMinima(idadeMin))
                .and(EtapaSpecification.porIdadeMaxima(idadeMax))
                .and(EtapaSpecification.intensiva(intensivo));

        Page<Etapa> etapas = etapaRepository.findAll(spec, pageable);
        return etapas.map(etapaMapper::toDTO);
    }

    /**
     * Busca etapa por ID (com cache).
     * 
     * @param id ID da etapa
     * @return DTO da etapa
     * @throws EntityNotFoundException se não encontrada
     */
    @Cacheable(value = "etapas", key = "#id")
    @Transactional(readOnly = true)
    public EtapaDTO buscarPorId(Long id) {
        Etapa etapa = etapaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Etapa não encontrada com ID: " + id));
        
        return etapaMapper.toDTO(etapa);
    }

    /**
     * Cria nova etapa.
     * 
     * @param etapaDTO Dados da etapa
     * @return DTO da etapa criada
     */
    @CacheEvict(value = "etapas", allEntries = true)
    public EtapaDTO criar(EtapaDTO etapaDTO) {
        validarDadosEtapa(etapaDTO);
        validarOrdemSequencialUnica(etapaDTO.getOrdemSequencial(), null);
        
        Etapa etapa = etapaMapper.toEntity(etapaDTO);
        etapa = etapaRepository.save(etapa);
        
        auditService.registrarOperacao("CRIAR_ETAPA", "Etapa criada: " + etapa.getNome());
        
        return etapaMapper.toDTO(etapa);
    }

    /**
     * Atualiza etapa existente.
     * 
     * @param id ID da etapa
     * @param etapaDTO Dados atualizados
     * @return DTO da etapa atualizada
     * @throws EntityNotFoundException se não encontrada
     */
    @CacheEvict(value = "etapas", allEntries = true)
    public EtapaDTO atualizar(Long id, EtapaDTO etapaDTO) {
        Etapa etapaExistente = etapaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Etapa não encontrada com ID: " + id));

        validarDadosEtapa(etapaDTO);
        validarOrdemSequencialUnica(etapaDTO.getOrdemSequencial(), id);
        
        String dadosAnteriores = etapaExistente.toString();
        
        etapaMapper.updateEntityFromDto(etapaDTO, etapaExistente);
        etapaExistente = etapaRepository.save(etapaExistente);
        
        auditService.registrarOperacao("ATUALIZAR_ETAPA", 
            "Etapa atualizada: " + etapaExistente.getNome(), 
            dadosAnteriores, etapaExistente.toString());
        
        return etapaMapper.toDTO(etapaExistente);
    }

    /**
     * Desativa etapa (soft delete).
     * 
     * @param id ID da etapa
     * @throws EntityNotFoundException se não encontrada
     */
    @CacheEvict(value = "etapas", allEntries = true)
    public void desativar(Long id) {
        Etapa etapa = etapaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Etapa não encontrada com ID: " + id));

        etapa.setAtivo(false);
        etapaRepository.save(etapa);
        
        auditService.registrarOperacao("DESATIVAR_ETAPA", "Etapa desativada: " + etapa.getNome());
    }

    /**
     * Busca próxima etapa na sequência.
     * 
     * @param id ID da etapa atual
     * @return DTO da próxima etapa
     * @throws EntityNotFoundException se não encontrada
     */
    @Transactional(readOnly = true)
    public EtapaDTO buscarProximaEtapa(Long id) {
        Etapa etapaAtual = etapaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Etapa não encontrada com ID: " + id));
        
        Etapa proximaEtapa = etapaRepository.findByOrdemSequencialAndAtivoTrue(etapaAtual.getOrdemSequencial() + 1)
                .orElseThrow(() -> new EntityNotFoundException("Próxima etapa não encontrada"));
        
        return etapaMapper.toDTO(proximaEtapa);
    }

    /**
     * Busca etapa anterior na sequência.
     * 
     * @param id ID da etapa atual
     * @return DTO da etapa anterior
     * @throws EntityNotFoundException se não encontrada
     */
    @Transactional(readOnly = true)
    public EtapaDTO buscarEtapaAnterior(Long id) {
        Etapa etapaAtual = etapaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Etapa não encontrada com ID: " + id));
        
        if (etapaAtual.getOrdemSequencial() <= 1) {
            throw new EntityNotFoundException("Não existe etapa anterior");
        }
        
        Etapa etapaAnterior = etapaRepository.findByOrdemSequencialAndAtivoTrue(etapaAtual.getOrdemSequencial() - 1)
                .orElseThrow(() -> new EntityNotFoundException("Etapa anterior não encontrada"));
        
        return etapaMapper.toDTO(etapaAnterior);
    }

    /**
     * Valida se idade é compatível com a etapa.
     * 
     * @param id ID da etapa
     * @param idade Idade do catecúmeno
     * @return Resultado da validação
     */
    @Transactional(readOnly = true)
    public Map<String, Object> validarIdadeParaEtapa(Long id, Integer idade) {
        Etapa etapa = etapaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Etapa não encontrada com ID: " + id));

        Map<String, Object> resultado = new HashMap<>();
        
        // Etapas intensivas sempre aceitam qualquer idade
        if (etapa.getIntensivo()) {
            resultado.put("valida", true);
            resultado.put("motivo", "Etapa intensiva - sem restrição de idade");
        } else {
            boolean idadeValida = idade >= etapa.getIdadeMinima() && idade <= etapa.getIdadeMaxima();
            resultado.put("valida", idadeValida);
            
            if (idadeValida) {
                resultado.put("motivo", "Idade compatível com a etapa");
            } else {
                resultado.put("motivo", String.format(
                    "Idade %d não compatível. Etapa aceita idades entre %d e %d anos",
                    idade, etapa.getIdadeMinima(), etapa.getIdadeMaxima()));
            }
        }
        
        resultado.put("etapa", etapa.getNome());
        resultado.put("idade", idade);
        resultado.put("idadeMinima", etapa.getIdadeMinima());
        resultado.put("idadeMaxima", etapa.getIdadeMaxima());
        resultado.put("intensivo", etapa.getIntensivo());
        
        return resultado;
    }

    /**
     * Busca etapas compatíveis com uma idade específica.
     * 
     * @param idade Idade do catecúmeno
     * @return Lista de etapas compatíveis
     */
    @Transactional(readOnly = true)
    public List<EtapaDTO> buscarEtapasPorIdade(Integer idade) {
        List<Etapa> etapas = etapaRepository.findEtapasCompativeisComIdade(idade);
        return etapas.stream()
                    .map(etapaMapper::toDTO)
                    .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Reordena etapas na sequência.
     * 
     * @param novaOrdem Lista com IDs das etapas na nova ordem
     */
    @CacheEvict(value = "etapas", allEntries = true)
    public void reordenarEtapas(List<Long> novaOrdem) {
        if (novaOrdem == null || novaOrdem.isEmpty()) {
            throw new IllegalArgumentException("Lista de nova ordem não pode ser vazia");
        }
        
        // Validar se todos os IDs existem
        List<Etapa> etapas = etapaRepository.findAllById(novaOrdem);
        if (etapas.size() != novaOrdem.size()) {
            throw new IllegalArgumentException("Alguns IDs de etapas não foram encontrados");
        }
        
        // Aplicar nova ordem
        IntStream.range(0, novaOrdem.size())
                .forEach(i -> {
                    Long etapaId = novaOrdem.get(i);
                    Etapa etapa = etapas.stream()
                            .filter(e -> e.getId().equals(etapaId))
                            .findFirst()
                            .orElseThrow();
                    etapa.setOrdemSequencial(i + 1);
                });
        
        etapaRepository.saveAll(etapas);
        
        auditService.registrarOperacao("REORDENAR_ETAPAS", 
            "Etapas reordenadas. Nova ordem: " + novaOrdem);
    }

    /**
     * Limpa cache de etapas.
     */
    @CacheEvict(value = "etapas", allEntries = true)
    public void limparCache() {
        auditService.registrarOperacao("LIMPAR_CACHE_ETAPAS", "Cache de etapas limpo manualmente");
    }

    /**
     * Valida dados da etapa.
     * 
     * @param etapaDTO Dados a validar
     * @throws IllegalArgumentException se dados inválidos
     */
    private void validarDadosEtapa(EtapaDTO etapaDTO) {
        if (etapaDTO.getIdadeMinima() != null && etapaDTO.getIdadeMaxima() != null) {
            if (etapaDTO.getIdadeMinima() > etapaDTO.getIdadeMaxima()) {
                throw new IllegalArgumentException("Idade mínima não pode ser maior que idade máxima");
            }
        }
        
        if (etapaDTO.getOrdemSequencial() != null && etapaDTO.getOrdemSequencial() < 1) {
            throw new IllegalArgumentException("Ordem sequencial deve ser maior que zero");
        }
    }

    /**
     * Valida se ordem sequencial é única.
     * 
     * @param ordemSequencial Ordem a validar
     * @param idExcluir ID a excluir da validação (para updates)
     * @throws IllegalArgumentException se ordem já existe
     */
    private void validarOrdemSequencialUnica(Integer ordemSequencial, Long idExcluir) {
        if (ordemSequencial == null) {
            return;
        }
        
        boolean ordemExiste;
        if (idExcluir != null) {
            ordemExiste = etapaRepository.existsByOrdemSequencialAndIdNotAndAtivoTrue(ordemSequencial, idExcluir);
        } else {
            ordemExiste = etapaRepository.existsByOrdemSequencialAndAtivoTrue(ordemSequencial);
        }
        
        if (ordemExiste) {
            throw new IllegalArgumentException("Já existe uma etapa com ordem sequencial: " + ordemSequencial);
        }
    }
}