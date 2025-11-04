package com.catequese.service;

import com.catequese.dto.CentroDTO;
import com.catequese.entity.Centro;
import com.catequese.mapper.CentroMapper;
import com.catequese.repository.CentroRepository;
import com.catequese.specification.CentroSpecification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.util.List;

/**
 * Serviço para gestão de Centros de Catequese.
 * Contém toda a lógica de negócio relacionada com centros.
 * 
 * @author Sistema Catequese
 */
@Service
@Transactional
public class CentroService {

    private final CentroRepository centroRepository;
    private final CentroMapper centroMapper;
    private final AuditService auditService;

    @Autowired
    public CentroService(CentroRepository centroRepository, 
                        CentroMapper centroMapper,
                        AuditService auditService) {
        this.centroRepository = centroRepository;
        this.centroMapper = centroMapper;
        this.auditService = auditService;
    }

    /**
     * Lista todos os centros ativos com paginação e filtros.
     * 
     * @param pageable Configuração de paginação
     * @param nome Filtro por nome (opcional)
     * @param coordenadorId Filtro por coordenador (opcional)
     * @param ativo Filtro por status ativo (opcional)
     * @return Página de centros
     */
    @Transactional(readOnly = true)
    public Page<CentroDTO> listarCentros(Pageable pageable, String nome, Long coordenadorId, Boolean ativo) {
        Specification<Centro> spec = Specification.where(CentroSpecification.notSoftDeleted())
                .and(CentroSpecification.nomeContains(nome))
                .and(CentroSpecification.coordenadorEquals(coordenadorId))
                .and(CentroSpecification.ativoEquals(ativo));

        Page<Centro> centros = centroRepository.findAll(spec, pageable);
        return centros.map(this::mapToDTO);
    }

    /**
     * Lista todos os centros ativos (para cache).
     * 
     * @return Lista de centros ativos
     */
    @Cacheable(value = "centros", key = "'ativos'")
    @Transactional(readOnly = true)
    public List<CentroDTO> listarCentrosAtivos() {
        List<Centro> centros = centroRepository.findByAtivoTrueAndSoftDeleteFalse();
        return centroMapper.toDTOList(centros);
    }

    /**
     * Busca centro por ID.
     * 
     * @param id ID do centro
     * @return Centro encontrado
     * @throws EntityNotFoundException se centro não encontrado
     */
    @Transactional(readOnly = true)
    public CentroDTO buscarPorId(Long id) {
        Centro centro = centroRepository.findById(id)
                .filter(c -> !c.getSoftDelete())
                .orElseThrow(() -> new EntityNotFoundException("Centro não encontrado com ID: " + id));
        return mapToDTO(centro);
    }

    /**
     * Busca centros por coordenador.
     * 
     * @param coordenadorId ID do coordenador
     * @return Lista de centros do coordenador
     */
    @Transactional(readOnly = true)
    public List<CentroDTO> buscarPorCoordenador(Long coordenadorId) {
        List<Centro> centros = centroRepository.findByCoordenadorIdAndAtivoTrueAndSoftDeleteFalse(coordenadorId);
        return centroMapper.toDTOList(centros);
    }

    /**
     * Cria um novo centro.
     * 
     * @param centroDTO Centro a ser criado
     * @return Centro criado
     * @throws IllegalArgumentException se nome já existe
     */
    @CacheEvict(value = "centros", allEntries = true)
    public CentroDTO criarCentro(CentroDTO centroDTO) {
        validarNomeUnico(centroDTO.getNome(), null);
        
        Centro centro = centroMapper.toEntity(centroDTO);
        centro.setAtivo(true);
        centro.setSoftDelete(false);
        
        Centro centroSalvo = centroRepository.save(centro);
        
        // Auditoria
        auditService.logCreate("Centro", centroSalvo.getId(), centroSalvo);
        
        return mapToDTO(centroSalvo);
    }

    /**
     * Atualiza um centro existente.
     * 
     * @param id ID do centro
     * @param centroDTO Dados atualizados
     * @return Centro atualizado
     * @throws EntityNotFoundException se centro não encontrado
     * @throws IllegalArgumentException se nome já existe
     */
    @CacheEvict(value = "centros", allEntries = true)
    public CentroDTO atualizarCentro(Long id, CentroDTO centroDTO) {
        Centro centroExistente = centroRepository.findById(id)
                .filter(c -> !c.getSoftDelete())
                .orElseThrow(() -> new EntityNotFoundException("Centro não encontrado com ID: " + id));
        
        validarNomeUnico(centroDTO.getNome(), id);
        
        // Capturar estado anterior para auditoria
        Centro estadoAnterior = new Centro();
        estadoAnterior.setNome(centroExistente.getNome());
        estadoAnterior.setMorada(centroExistente.getMorada());
        estadoAnterior.setTelefone(centroExistente.getTelefone());
        estadoAnterior.setEmail(centroExistente.getEmail());
        estadoAnterior.setCoordenadorId(centroExistente.getCoordenadorId());
        
        // Atualizar campos
        centroMapper.updateEntityFromDTO(centroDTO, centroExistente);
        
        Centro centroAtualizado = centroRepository.save(centroExistente);
        
        // Auditoria
        auditService.logUpdate("Centro", centroAtualizado.getId(), estadoAnterior, centroAtualizado);
        
        return mapToDTO(centroAtualizado);
    }

    /**
     * Desativa um centro (soft delete).
     * 
     * @param id ID do centro
     * @throws EntityNotFoundException se centro não encontrado
     */
    @CacheEvict(value = "centros", allEntries = true)
    public void desativarCentro(Long id) {
        Centro centro = centroRepository.findById(id)
                .filter(c -> !c.getSoftDelete())
                .orElseThrow(() -> new EntityNotFoundException("Centro não encontrado com ID: " + id));
        
        centro.setSoftDelete(true);
        centroRepository.save(centro);
        
        // Auditoria
        auditService.logDelete("Centro", centro.getId(), centro);
    }

    /**
     * Busca centros com estatísticas agregadas.
     * TODO: Implementar quando relacionamentos estiverem completos
     * 
     * @return Lista de centros com estatísticas
     */
    // @Cacheable(value = "centros", key = "'estatisticas'")
    // @Transactional(readOnly = true)
    // public List<CentroDTO> buscarCentrosComEstatisticas() {
    //     List<Object[]> resultados = centroRepository.findCentrosWithStatistics();
    //     return resultados.stream()
    //             .map(this::mapStatisticsToDTO)
    //             .collect(java.util.stream.Collectors.toList());
    // }

    /**
     * Valida se o nome do centro é único.
     * 
     * @param nome Nome a validar
     * @param idExcluir ID a excluir da validação (para updates)
     * @throws IllegalArgumentException se nome já existe
     */
    private void validarNomeUnico(String nome, Long idExcluir) {
        boolean nomeExiste;
        
        if (idExcluir != null) {
            nomeExiste = centroRepository.existsByNomeIgnoreCaseAndIdNotAndSoftDeleteFalse(nome, idExcluir);
        } else {
            nomeExiste = centroRepository.existsByNomeIgnoreCaseAndSoftDeleteFalse(nome);
        }
        
        if (nomeExiste) {
            throw new IllegalArgumentException("Já existe um centro com o nome: " + nome);
        }
    }

    /**
     * Mapeia Centro para CentroDTO com estatísticas.
     */
    private CentroDTO mapToDTO(Centro centro) {
        CentroDTO dto = centroMapper.toDTO(centro);
        // Adicionar estatísticas se necessário
        return dto;
    }

    /**
     * Mapeia resultado de query com estatísticas para CentroDTO.
     */
    private CentroDTO mapStatisticsToDTO(Object[] result) {
        CentroDTO dto = new CentroDTO();
        dto.setId((Long) result[0]);
        dto.setNome((String) result[1]);
        dto.setMorada((String) result[2]);
        dto.setTelefone((String) result[3]);
        dto.setEmail((String) result[4]);
        dto.setCoordenadorId((Long) result[5]);
        dto.setCoordenadorNome((String) result[6]);
        dto.setAtivo((Boolean) result[7]);
        dto.setCreatedAt((java.time.LocalDateTime) result[8]);
        dto.setUpdatedAt((java.time.LocalDateTime) result[9]);
        dto.setTotalSalas(((Number) result[10]).intValue());
        dto.setTotalTurmas(((Number) result[11]).intValue());
        dto.setTotalCatecumenos(((Number) result[12]).intValue());
        return dto;
    }
}