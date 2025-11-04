package com.catequese.repository;

import com.catequese.entity.Sala;
import com.catequese.entity.Turma;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository para operações de dados da entidade Sala.
 * 
 * @author Sistema Catequese
 */
@Repository
public interface SalaRepository extends JpaRepository<Sala, Long> {

    /**
     * Busca salas ativas por centro.
     */
    List<Sala> findByCentroIdAndAtivoTrueOrderByNome(Long centroId);

    /**
     * Busca salas ativas.
     */
    List<Sala> findByAtivoTrueOrderByNome();

    /**
     * Busca salas disponíveis (sem turmas no horário especificado).
     */
    @Query("SELECT s FROM Sala s WHERE s.ativo = true " +
           "AND s.centro.id = :centroId " +
           "AND NOT EXISTS (SELECT t FROM Turma t WHERE t.sala = s " +
           "AND t.horario.id = :horarioId AND t.ativa = true)")
    List<Sala> findSalasDisponiveis(@Param("centroId") Long centroId, 
                                   @Param("horarioId") Long horarioId);

    /**
     * Busca salas com capacidade mínima.
     */
    @Query("SELECT s FROM Sala s WHERE s.ativo = true " +
           "AND s.capacidade >= :capacidadeMinima " +
           "ORDER BY s.capacidade ASC")
    List<Sala> findByCapacidadeMinimaOrderByCapacidade(@Param("capacidadeMinima") Integer capacidadeMinima);

    /**
     * Busca salas disponíveis para alocação automática.
     * Inclui apenas salas ativas sem turma no horário especificado.
     * 
     * @param centroId ID do centro
     * @param horarioId ID do horário
     * @return Lista de salas disponíveis ordenadas por capacidade
     */
    @Query("SELECT s FROM Sala s " +
           "WHERE s.ativo = true " +
           "AND s.centro.id = :centroId " +
           "AND NOT EXISTS (" +
           "    SELECT t FROM Turma t " +
           "    WHERE t.sala = s " +
           "    AND t.horario.id = :horarioId " +
           "    AND t.ativo = true" +
           ") " +
           "ORDER BY s.capacidade DESC, s.nome ASC")
    List<Sala> findAvailableForAllocation(@Param("centroId") Long centroId,
                                         @Param("horarioId") Long horarioId);

    /**
     * Busca salas adicionais que poderiam ser utilizadas.
     * 
     * @param centroId ID do centro
     * @return Lista de salas adicionais disponíveis
     */
    @Query("SELECT s FROM Sala s " +
           "WHERE s.ativo = true " +
           "AND s.centro.id = :centroId " +
           "AND s.capacidade > 0 " +
           "ORDER BY s.capacidade DESC")
    List<Sala> findAdditionalRooms(@Param("centroId") Long centroId);

    /**
     * Busca salas por faixa de capacidade.
     * 
     * @param capacidadeMinima Capacidade mínima
     * @param capacidadeMaxima Capacidade máxima
     * @param centroId ID do centro
     * @return Lista de salas na faixa de capacidade
     */
    @Query("SELECT s FROM Sala s " +
           "WHERE s.ativo = true " +
           "AND s.centro.id = :centroId " +
           "AND s.capacidade BETWEEN :capacidadeMinima AND :capacidadeMaxima " +
           "ORDER BY s.capacidade ASC")
    List<Sala> findByCapacityRange(@Param("capacidadeMinima") Integer capacidadeMinima,
                                  @Param("capacidadeMaxima") Integer capacidadeMaxima,
                                  @Param("centroId") Long centroId);

    /**
     * Conta salas disponíveis por centro e horário.
     * 
     * @param centroId ID do centro
     * @param horarioId ID do horário
     * @return Número de salas disponíveis
     */
    @Query("SELECT COUNT(s) FROM Sala s " +
           "WHERE s.ativo = true " +
           "AND s.centro.id = :centroId " +
           "AND NOT EXISTS (" +
           "    SELECT t FROM Turma t " +
           "    WHERE t.sala = s " +
           "    AND t.horario.id = :horarioId " +
           "    AND t.ativo = true" +
           ")")
    long countAvailableRooms(@Param("centroId") Long centroId,
                            @Param("horarioId") Long horarioId);

    // Método alternativo para compatibilidade
    default List<Sala> findByCentroIdAndAtivaTrue(Long centroId) {
        return findByCentroIdAndAtivoTrueOrderByNome(centroId);
    }
}