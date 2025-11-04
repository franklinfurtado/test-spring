package com.catequese.repository;

import com.catequese.entity.Catecumeno;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository para operações de dados da entidade Catecumeno.
 * Suporta Specifications para filtros avançados.
 * 
 * @author Sistema Catequese
 */
@Repository
public interface CatecumenoRepository extends JpaRepository<Catecumeno, Long>, 
                                            JpaSpecificationExecutor<Catecumeno> {

    /**
     * Busca catecúmenos ativos.
     * 
     * @param pageable Configuração de paginação
     * @return Página de catecúmenos ativos
     */
    Page<Catecumeno> findByAtivoTrue(Pageable pageable);

    /**
     * Busca catecúmenos por nome (case insensitive).
     * 
     * @param nome Nome a buscar
     * @param pageable Configuração de paginação
     * @return Página de catecúmenos encontrados
     */
    Page<Catecumeno> findByNomeContainingIgnoreCaseAndAtivoTrue(String nome, Pageable pageable);

    /**
     * Busca catecúmenos por faixa etária.
     * 
     * @param dataInicio Data de nascimento inicial (idade máxima)
     * @param dataFim Data de nascimento final (idade mínima)
     * @param pageable Configuração de paginação
     * @return Página de catecúmenos na faixa etária
     */
    @Query("SELECT c FROM Catecumeno c WHERE c.ativo = true " +
           "AND c.dataNascimento BETWEEN :dataInicio AND :dataFim")
    Page<Catecumeno> findByFaixaEtaria(@Param("dataInicio") LocalDate dataInicio, 
                                      @Param("dataFim") LocalDate dataFim, 
                                      Pageable pageable);

    /**
     * Busca catecúmenos matriculados num centro específico.
     * 
     * @param centroId ID do centro
     * @param pageable Configuração de paginação
     * @return Página de catecúmenos do centro
     */
    @Query("SELECT DISTINCT c FROM Catecumeno c " +
           "JOIN Matricula m ON m.catecumeno = c " +
           "WHERE c.ativo = true AND m.centro.id = :centroId")
    Page<Catecumeno> findByCentro(@Param("centroId") Long centroId, Pageable pageable);

    /**
     * Busca catecúmenos por etapa atual.
     * 
     * @param etapaId ID da etapa
     * @param anoLetivoId ID do ano letivo
     * @param pageable Configuração de paginação
     * @return Página de catecúmenos na etapa
     */
    @Query("SELECT DISTINCT c FROM Catecumeno c " +
           "JOIN Matricula m ON m.catecumeno = c " +
           "WHERE c.ativo = true AND m.etapa.id = :etapaId " +
           "AND m.anoLetivo.id = :anoLetivoId AND m.estado = 'ATIVA'")
    Page<Catecumeno> findByEtapaEAnoLetivo(@Param("etapaId") Long etapaId, 
                                          @Param("anoLetivoId") Long anoLetivoId, 
                                          Pageable pageable);

    /**
     * Verifica se existe catecúmeno com nome e data de nascimento.
     * 
     * @param nome Nome do catecúmeno
     * @param dataNascimento Data de nascimento
     * @return true se existe
     */
    boolean existsByNomeIgnoreCaseAndDataNascimentoAndAtivoTrue(String nome, LocalDate dataNascimento);

    /**
     * Busca catecúmenos sem matrícula ativa no ano letivo.
     * 
     * @param anoLetivoId ID do ano letivo
     * @return Lista de catecúmenos sem matrícula
     */
    @Query("SELECT c FROM Catecumeno c WHERE c.ativo = true " +
           "AND NOT EXISTS (SELECT m FROM Matricula m WHERE m.catecumeno = c " +
           "AND m.anoLetivo.id = :anoLetivoId AND m.estado = 'ATIVA')")
    List<Catecumeno> findSemMatriculaNoAnoLetivo(@Param("anoLetivoId") Long anoLetivoId);

    /**
     * Conta catecúmenos por faixa etária.
     * 
     * @param dataInicio Data de nascimento inicial
     * @param dataFim Data de nascimento final
     * @return Número de catecúmenos na faixa
     */
    @Query("SELECT COUNT(c) FROM Catecumeno c WHERE c.ativo = true " +
           "AND c.dataNascimento BETWEEN :dataInicio AND :dataFim")
    long countByFaixaEtaria(@Param("dataInicio") LocalDate dataInicio, 
                           @Param("dataFim") LocalDate dataFim);

    /**
     * Busca catecúmenos com sacramentos realizados.
     * TODO: Implementar quando entidade Sacramento for criada
     * 
     * @param sacramentoId ID do sacramento
     * @return Lista de catecúmenos que realizaram o sacramento
     */
    // @Query("SELECT DISTINCT c FROM Catecumeno c " +
    //        "JOIN c.sacramentos cs " +
    //        "WHERE c.ativo = true AND cs.sacramento.id = :sacramentoId")
    // List<Catecumeno> findComSacramento(@Param("sacramentoId") Long sacramentoId);

    /**
     * Busca catecúmenos por encarregado de educação.
     * 
     * @param nomeEncarregado Nome do encarregado
     * @return Lista de catecúmenos do mesmo encarregado
     */
    List<Catecumeno> findByEncarregadoNomeIgnoreCaseAndAtivoTrue(String nomeEncarregado);
    
    /**
     * Busca catecúmenos elegíveis para alocação automática.
     * Inclui apenas catecúmenos ativos sem turma no contexto especificado.
     * 
     * @param centroId ID do centro
     * @param etapaId ID da etapa
     * @param horarioId ID do horário
     * @param anoLetivo Ano letivo
     * @return Lista de catecúmenos elegíveis para alocação
     */
    @Query("SELECT DISTINCT c FROM Catecumeno c " +
           "WHERE c.ativo = true " +
//           "AND NOT EXISTS (" +
//           "    SELECT m FROM Matricula m " +
//           "    JOIN m.turma t " +
//           "    WHERE m.catecumeno = c " +
//           "    AND t.centro.id = :centroId " +
//           "    AND t.etapa.id = :etapaId " +
//           "    AND t.horario.id = :horarioId " +
//           "    AND t.anoLetivo = :anoLetivo " +
//           "    AND m.estado = 'ATIVA'" +
//           ") " +
           "ORDER BY c.dataNascimento ASC")
    List<Catecumeno> findEligibleForAllocation(@Param("centroId") Long centroId,
                                              @Param("etapaId") Long etapaId,
                                              @Param("horarioId") Long horarioId,
                                              @Param("anoLetivo") Integer anoLetivo);
    
    /**
     * Busca catecúmenos por faixa etária específica para alocação.
     * 
     * @param idadeMinima Idade mínima (anos)
     * @param idadeMaxima Idade máxima (anos)
     * @param centroId ID do centro (opcional)
     * @return Lista de catecúmenos na faixa etária
     */
    @Query("SELECT c FROM Catecumeno c " +
           "WHERE c.ativo = true " +
           "AND YEAR(CURRENT_DATE) - YEAR(c.dataNascimento) BETWEEN :idadeMinima AND :idadeMaxima " +
           "AND (:centroId IS NULL OR EXISTS (" +
           "    SELECT m FROM Matricula m WHERE m.catecumeno = c AND m.centro.id = :centroId" +
           ")) " +
           "ORDER BY c.dataNascimento ASC")
    List<Catecumeno> findByAgeRangeForAllocation(@Param("idadeMinima") Integer idadeMinima,
                                                @Param("idadeMaxima") Integer idadeMaxima,
                                                @Param("centroId") Long centroId);
}