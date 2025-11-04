package com.catequese.repository;

import com.catequese.entity.Turma;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository para operações de dados da entidade Turma.
 * 
 * @author Sistema Catequese
 */
@Repository
public interface TurmaRepository extends JpaRepository<Turma, Long>, JpaSpecificationExecutor<Turma> {

    /**
     * Busca turmas ativas.
     * 
     * @return Lista de turmas ativas
     */
    List<Turma> findByAtivaTrue();

    /**
     * Busca turmas por centro.
     * 
     * @param centroId ID do centro
     * @return Lista de turmas do centro
     */
    List<Turma> findByCentroIdAndAtivaTrue(Long centroId);

    /**
     * Busca turmas por etapa e ano letivo.
     * 
     * @param etapaId ID da etapa
     * @param anoLetivoId ID do ano letivo
     * @return Lista de turmas
     */
    List<Turma> findByEtapaIdAndAnoLetivoIdAndAtivaTrue(Long etapaId, Long anoLetivoId);

    /**
     * Busca turmas sem catequista.
     * 
     * @return Lista de turmas sem catequista
     */
    List<Turma> findByCatequistaIsNullAndAtivaTrue();

    /**
     * Verifica se existe turma com a combinação única.
     * 
     * @param centroId ID do centro
     * @param salaId ID da sala
     * @param horarioId ID do horário
     * @param anoLetivoId ID do ano letivo
     * @return true se existe
     */
    boolean existsByCentroIdAndSalaIdAndHorarioIdAndAnoLetivoId(
        Long centroId, Long salaId, Long horarioId, Long anoLetivoId);

    /**
     * Conta turmas por centro e ano letivo.
     * 
     * @param centroId ID do centro
     * @param anoLetivoId ID do ano letivo
     * @return Número de turmas
     */
    @Query("SELECT COUNT(t) FROM Turma t WHERE t.centro.id = :centroId " +
           "AND t.anoLetivo.id = :anoLetivoId AND t.ativa = true")
    long countByCentroAndAnoLetivo(@Param("centroId") Long centroId, 
                                  @Param("anoLetivoId") Long anoLetivoId);

    /**
     * Busca turmas com ocupação abaixo do limite.
     * 
     * @param percentualMinimo Percentual mínimo de ocupação
     * @return Lista de turmas com baixa ocupação
     */
    @Query("SELECT t FROM Turma t WHERE t.ativa = true AND t.capacidadeMaxima > 0")
    List<Turma> findComBaixaOcupacao(@Param("percentualMinimo") Double percentualMinimo);

    /**
     * Busca turmas existentes por contexto de alocação.
     * Usado para verificar se já existem turmas antes de criar novas.
     * 
     * @param centroId ID do centro
     * @param etapaId ID da etapa
     * @param horarioId ID do horário
     * @param anoLetivoId ID do ano letivo
     * @return Lista de turmas existentes no contexto
     */
    @Query("SELECT t FROM Turma t " +
           "WHERE t.centro.id = :centroId " +
           "AND t.etapa.id = :etapaId " +
           "AND t.horario.id = :horarioId " +
           "AND t.anoLetivo.id = :anoLetivoId " +
           "AND t.ativa = true")
    List<Turma> findByContexto(@Param("centroId") Long centroId,
                              @Param("etapaId") Long etapaId,
                              @Param("horarioId") Long horarioId,
                              @Param("anoLetivoId") Long anoLetivoId);

    /**
     * Busca próximo nome de turma disponível para o contexto.
     * 
     * @param centroId ID do centro
     * @param etapaId ID da etapa
     * @param horarioId ID do horário
     * @param anoLetivoId ID do ano letivo
     * @return Lista de nomes de turmas já utilizados
     */
    @Query("SELECT t.nome FROM Turma t " +
           "WHERE t.centro.id = :centroId " +
           "AND t.etapa.id = :etapaId " +
           "AND t.horario.id = :horarioId " +
           "AND t.anoLetivo.id = :anoLetivoId " +
           "ORDER BY t.nome")
    List<String> findUsedClassNames(@Param("centroId") Long centroId,
                                   @Param("etapaId") Long etapaId,
                                   @Param("horarioId") Long horarioId,
                                   @Param("anoLetivoId") Long anoLetivoId);

    /**
     * Conta turmas por catequista no ano letivo.
     * 
     * @param catequistalId ID do catequista
     * @param anoLetivoId ID do ano letivo
     * @return Número de turmas do catequista
     */
    @Query("SELECT COUNT(t) FROM Turma t " +
           "WHERE t.catequista.id = :catequistalId " +
           "AND t.anoLetivo.id = :anoLetivoId " +
           "AND t.ativa = true")
    long countByCatequistalAndYear(@Param("catequistalId") Long catequistalId,
                                  @Param("anoLetivoId") Long anoLetivoId);

    /**
     * Busca turmas por sala e horário (para verificar conflitos).
     * 
     * @param salaId ID da sala
     * @param horarioId ID do horário
     * @param anoLetivoId ID do ano letivo
     * @return Lista de turmas que ocupam a sala no horário
     */
    @Query("SELECT t FROM Turma t " +
           "WHERE t.sala.id = :salaId " +
           "AND t.horario.id = :horarioId " +
           "AND t.anoLetivo.id = :anoLetivoId " +
           "AND t.ativa = true")
    List<Turma> findBySalaAndHorario(@Param("salaId") Long salaId,
                                    @Param("horarioId") Long horarioId,
                                    @Param("anoLetivoId") Long anoLetivoId);

    // Métodos de compatibilidade para AllocationEngineService
    
    /**
     * Busca turmas por centro e ano letivo (compatibilidade).
     * 
     * @param centroId ID do centro
     * @param anoLetivo Ano letivo como Integer
     * @return Lista de turmas
     */
    @Query("SELECT t FROM Turma t " +
           "JOIN t.anoLetivo al " +
           "WHERE t.centro.id = :centroId " +
           "AND al.ano = :anoLetivo " +
           "AND t.ativa = true")
    List<Turma> findByCentroIdAndAnoLetivoAndAtivoTrue(@Param("centroId") Long centroId,
                                                      @Param("anoLetivo") Integer anoLetivo);
}