package com.catequese.repository;

import com.catequese.entity.Catequista;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository para operações de dados da entidade Catequista.
 * Suporta Specifications para filtros avançados.
 * 
 * @author Sistema Catequese
 */
@Repository
public interface CatequistalRepository extends JpaRepository<Catequista, Long>, 
                                             JpaSpecificationExecutor<Catequista> {

    /**
     * Busca catequistas ativos.
     * 
     * @param pageable Configuração de paginação
     * @return Página de catequistas ativos
     */
    Page<Catequista> findByAtivoTrue(Pageable pageable);

    /**
     * Busca catequistas por nome (case insensitive).
     * 
     * @param nome Nome a buscar
     * @param pageable Configuração de paginação
     * @return Página de catequistas encontrados
     */
    Page<Catequista> findByNomeContainingIgnoreCaseAndAtivoTrue(String nome, Pageable pageable);

    /**
     * Busca catequistas por centro.
     * Implementação simplificada - assumindo que todos os catequistas podem atuar em qualquer centro.
     * 
     * @param centroId ID do centro
     * @param pageable Configuração de paginação
     * @return Página de catequistas do centro
     */
    @Query("SELECT c FROM Catequista c " +
           "WHERE c.ativo = true")
    Page<Catequista> findByCentro(@Param("centroId") Long centroId, Pageable pageable);

    /**
     * Busca catequistas disponíveis para alocação automática.
     * Inclui apenas catequistas ativos sem turma no horário especificado.
     * 
     * @param centroId ID do centro
     * @param etapaId ID da etapa
     * @param horarioId ID do horário
     * @return Lista de catequistas disponíveis para alocação
     */
    @Query("SELECT c FROM Catequista c " +
           "WHERE c.ativo = true " +
           "AND NOT EXISTS (" +
           "    SELECT t FROM Turma t " +
           "    WHERE t.catequista.id = c.id " +
           "    AND t.centro.id = :centroId " +
           "    AND t.horario.id = :horarioId " +
           "    AND t.etapa.id = :etapaId " +
           "    AND t.ativa = true" +
           ") " +
           "ORDER BY c.experiencia DESC, c.nome ASC")
    List<Catequista> findAvailableForAllocation(@Param("centroId") Long centroId,
                                               @Param("etapaId") Long etapaId,
                                               @Param("horarioId") Long horarioId);

    /**
     * Busca catequistas por experiência mínima.
     * 
     * @param experienciaMinima Experiência mínima em anos
     * @return Lista de catequistas experientes
     */
    @Query("SELECT c FROM Catequista c " +
           "WHERE c.ativo = true " +
           "AND c.experiencia >= :experienciaMinima " +
           "ORDER BY c.experiencia DESC")
    List<Catequista> findByExperienciaMinima(@Param("experienciaMinima") Integer experienciaMinima);

    /**
     * Busca catequistas com preferência por etapa específica.
     * Implementação simplificada - retorna todos os catequistas ativos.
     * 
     * @param etapaId ID da etapa
     * @return Lista de catequistas com preferência pela etapa
     */
    @Query("SELECT c FROM Catequista c " +
           "WHERE c.ativo = true " +
           "ORDER BY c.experiencia DESC")
    List<Catequista> findByEtapaPreferida(@Param("etapaId") Long etapaId);

    /**
     * Busca catequistas disponíveis em horário específico.
     * Implementação simplificada - retorna todos os catequistas ativos.
     * 
     * @param horarioId ID do horário
     * @param centroId ID do centro
     * @return Lista de catequistas disponíveis no horário
     */
    @Query("SELECT c FROM Catequista c " +
           "WHERE c.ativo = true " +
           "ORDER BY c.experiencia DESC")
    List<Catequista> findAvailableBySchedule(@Param("horarioId") Long horarioId,
                                            @Param("centroId") Long centroId);

    /**
     * Conta catequistas ativos por centro.
     * Implementação simplificada - conta todos os catequistas ativos.
     * 
     * @param centroId ID do centro
     * @return Número de catequistas ativos no centro
     */
    @Query("SELECT COUNT(c) FROM Catequista c " +
           "WHERE c.ativo = true")
    long countByCentro(@Param("centroId") Long centroId);

    /**
     * Busca catequistas sem turma ativa.
     * 
     * @param anoLetivo Ano letivo
     * @return Lista de catequistas sem turma
     */
    @Query("SELECT c FROM Catequista c " +
           "WHERE c.ativo = true " +
           "AND NOT EXISTS (" +
           "    SELECT t FROM Turma t " +
           "    WHERE t.catequista.id = c.id " +
           "    AND t.anoLetivo.id = :anoLetivo " +
           "    AND t.ativa = true" +
           ") " +
           "ORDER BY c.experiencia DESC")
    List<Catequista> findWithoutActiveClass(@Param("anoLetivo") Long anoLetivo);

    /**
     * Busca catequistas por formação específica.
     * 
     * @param formacao Tipo de formação
     * @return Lista de catequistas com a formação
     */
    @Query("SELECT c FROM Catequista c " +
           "WHERE c.ativo = true " +
           "AND c.formacao LIKE %:formacao% " +
           "ORDER BY c.experiencia DESC")
    List<Catequista> findByFormacao(@Param("formacao") String formacao);
}