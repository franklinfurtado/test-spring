package com.catequese.service;

import com.catequese.dto.CatecumenoDTO;
import com.catequese.entity.Catecumeno;
import com.catequese.mapper.CatecumenoMapper;
import com.catequese.repository.CatecumenoRepository;
import com.catequese.specification.CatecumenoSpecification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.time.LocalDate;
import java.time.Period;

/**
 * Serviço para gestão de Catecúmenos.
 * Implementa lógica de negócio e validações.
 * 
 * @author Sistema Catequese
 */
@Service
@Transactional
public class CatecumenoService {

    private final CatecumenoRepository catecumenoRepository;
    private final CatecumenoMapper catecumenoMapper;
    private final AuditService auditService;

    @Autowired
    public CatecumenoService(CatecumenoRepository catecumenoRepository, 
                           CatecumenoMapper catecumenoMapper,
                           AuditService auditService) {
        this.catecumenoRepository = catecumenoRepository;
        this.catecumenoMapper = catecumenoMapper;
        this.auditService = auditService;
    }

    /**
     * Lista catecúmenos com filtros avançados e paginação.
     * 
     * @param centroId ID do centro
     * @param etapaId ID da etapa
     * @param idadeMin Idade mínima
     * @param idadeMax Idade máxima
     * @param nome Nome para busca parcial
     * @param anoLetivoId ID do ano letivo
     * @param pageable Configuração de paginação
     * @return Página de catecúmenos
     */
    @Transactional(readOnly = true)
    public Page<CatecumenoDTO> listarComFiltros(Long centroId, Long etapaId, Integer idadeMin, 
                                               Integer idadeMax, String nome, Long anoLetivoId, 
                                               Pageable pageable) {
        
        Specification<Catecumeno> spec = Specification.where(CatecumenoSpecification.ativo())
                .and(CatecumenoSpecification.porCentro(centroId))
                .and(CatecumenoSpecification.porEtapa(etapaId))
                .and(CatecumenoSpecification.porIdadeMinima(idadeMin))
                .and(CatecumenoSpecification.porIdadeMaxima(idadeMax))
                .and(CatecumenoSpecification.porNome(nome))
                .and(CatecumenoSpecification.porAnoLetivo(anoLetivoId));

        Page<Catecumeno> catecumenos = catecumenoRepository.findAll(spec, pageable);
        return catecumenos.map(this::mapearComIdade);
    }

    /**
     * Busca catecúmeno por ID.
     * 
     * @param id ID do catecúmeno
     * @return DTO do catecúmeno
     * @throws EntityNotFoundException se não encontrado
     */
    @Cacheable(value = "catecumenos", key = "#id")
    @Transactional(readOnly = true)
    public CatecumenoDTO buscarPorId(Long id) {
        Catecumeno catecumeno = catecumenoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Catecúmeno não encontrado com ID: " + id));
        
        return mapearComIdade(catecumeno);
    }

    /**
     * Cria novo catecúmeno.
     * 
     * @param catecumenoDTO Dados do catecúmeno
     * @return DTO do catecúmeno criado
     */
    @CacheEvict(value = "catecumenos", allEntries = true)
    public CatecumenoDTO criar(CatecumenoDTO catecumenoDTO) {
        validarDadosCatecumeno(catecumenoDTO);
        
        Catecumeno catecumeno = catecumenoMapper.toEntity(catecumenoDTO);
        catecumeno = catecumenoRepository.save(catecumeno);
        
        auditService.registrarOperacao("CRIAR_CATECUMENO", "Catecúmeno criado: " + catecumeno.getNome());
        
        return mapearComIdade(catecumeno);
    }

    /**
     * Atualiza catecúmeno existente.
     * 
     * @param id ID do catecúmeno
     * @param catecumenoDTO Dados atualizados
     * @return DTO do catecúmeno atualizado
     * @throws EntityNotFoundException se não encontrado
     */
    @CacheEvict(value = "catecumenos", key = "#id")
    public CatecumenoDTO atualizar(Long id, CatecumenoDTO catecumenoDTO) {
        Catecumeno catecumenoExistente = catecumenoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Catecúmeno não encontrado com ID: " + id));

        validarDadosCatecumeno(catecumenoDTO);
        
        String dadosAnteriores = catecumenoExistente.toString();
        
        catecumenoMapper.updateEntityFromDto(catecumenoDTO, catecumenoExistente);
        catecumenoExistente = catecumenoRepository.save(catecumenoExistente);
        
        auditService.registrarOperacao("ATUALIZAR_CATECUMENO", 
            "Catecúmeno atualizado: " + catecumenoExistente.getNome(), 
            dadosAnteriores, catecumenoExistente.toString());
        
        return mapearComIdade(catecumenoExistente);
    }

    /**
     * Remove catecúmeno (soft delete).
     * 
     * @param id ID do catecúmeno
     * @throws EntityNotFoundException se não encontrado
     */
    @CacheEvict(value = "catecumenos", key = "#id")
    public void remover(Long id) {
        Catecumeno catecumeno = catecumenoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Catecúmeno não encontrado com ID: " + id));

        catecumeno.setAtivo(false);
        catecumenoRepository.save(catecumeno);
        
        auditService.registrarOperacao("REMOVER_CATECUMENO", "Catecúmeno removido: " + catecumeno.getNome());
    }

    /**
     * Calcula idade do catecúmeno baseada na data de nascimento.
     * 
     * @param dataNascimento Data de nascimento
     * @return Idade em anos
     */
    public int calcularIdade(LocalDate dataNascimento) {
        if (dataNascimento == null) {
            return 0;
        }
        return Period.between(dataNascimento, LocalDate.now()).getYears();
    }

    /**
     * Valida se catecúmeno pode ser matriculado numa etapa específica.
     * 
     * @param catecumenoId ID do catecúmeno
     * @param etapaId ID da etapa
     * @return true se pode ser matriculado
     */
    @Transactional(readOnly = true)
    public boolean podeMatricularNaEtapa(Long catecumenoId, Long etapaId) {
        // TODO: Implementar validação com base na idade e pré-requisitos
        return true;
    }

    /**
     * Mapeia entidade para DTO incluindo cálculo da idade.
     * 
     * @param catecumeno Entidade
     * @return DTO com idade calculada
     */
    private CatecumenoDTO mapearComIdade(Catecumeno catecumeno) {
        CatecumenoDTO dto = catecumenoMapper.toDto(catecumeno);
        dto.setIdade(calcularIdade(catecumeno.getDataNascimento()));
        return dto;
    }

    /**
     * Valida dados do catecúmeno.
     * 
     * @param catecumenoDTO Dados a validar
     * @throws IllegalArgumentException se dados inválidos
     */
    private void validarDadosCatecumeno(CatecumenoDTO catecumenoDTO) {
        if (catecumenoDTO.getDataNascimento() != null && 
            catecumenoDTO.getDataNascimento().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data de nascimento não pode ser no futuro");
        }

        int idade = calcularIdade(catecumenoDTO.getDataNascimento());
        if (idade > 25) {
            throw new IllegalArgumentException("Idade máxima permitida é 25 anos");
        }
    }
}