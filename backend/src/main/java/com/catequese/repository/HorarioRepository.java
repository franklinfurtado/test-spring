package com.catequese.repository;

import com.catequese.entity.Horario;
import com.catequese.entity.Turma;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;

/**
 * Repository para operações de dados da entidade Horario.
 * 
 * @author Sistema Catequese
 */
@Repository
public interface HorarioRepository extends JpaRepository<Horario, Long> {

    /**
     * Busca horários ativos ordenados por dia e hora.
     */
    List<Horario> findByAtivoTrueOrderByDiaSemanaAscHoraInicioAsc();

    /**
     * Busca horários por dia da semana.
     */
    List<Horario> findByDiaSemanaAndAtivoTrueOrderByHoraInicio(Horario.DiaSemana diaSemana);

    /**
     * Verifica conflitos de horário.
     */
    @Query("SELECT h FROM Horario h WHERE h.ativo = true " +
           "AND h.diaSemana = :diaSemana " +
           "AND (:excluirId IS NULL OR h.id != :excluirId) " +
           "AND ((h.horaInicio < :horaFim AND h.horaFim > :horaInicio))")
    List<Horario> findConflitos(@Param("diaSemana") Horario.DiaSemana diaSemana,
                               @Param("horaInicio") LocalTime horaInicio,
                               @Param("horaFim") LocalTime horaFim,
                               @Param("excluirId") Long excluirId);

    /**
     * Busca horários disponíveis (sem turmas alocadas).
     */
    @Query("SELECT h FROM Horario h WHERE h.ativo = true " +
           "AND NOT EXISTS (SELECT t FROM Turma t WHERE t.horario = h AND t.ativa = true)")
    List<Horario> findHorariosDisponiveis();

    /**
     * Busca horários alternativos para alocação.
     * Exclui o horário atual e busca outros horários no mesmo centro.
     * 
     * @param centroId ID do centro
     * @param horarioAtualId ID do horário atual (para excluir)
     * @return Lista de horários alternativos
     */
    @Query("SELECT h FROM Horario h " +
           "WHERE h.ativo = true " +
           "AND h.id != :horarioAtualId " +
           "AND EXISTS (" +
           "    SELECT s FROM Sala s " +
           "    WHERE s.centro.id = :centroId " +
           "    AND s.ativo = true" +
           ") " +
           "ORDER BY h.diaSemana, h.horaInicio")
    List<Horario> findAlternativeSchedules(@Param("centroId") Long centroId,
                                          @Param("horarioAtualId") Long horarioAtualId);

    /**
     * Busca horários com menor ocupação.
     * 
     * @param centroId ID do centro
     * @param anoLetivo Ano letivo
     * @return Lista de horários ordenados por ocupação
     */
    @Query("SELECT h, COUNT(t) as turmaCount FROM Horario h " +
           "LEFT JOIN Turma t ON t.horario = h AND t.centro.id = :centroId " +
           "JOIN t.anoLetivo al ON al.ano = :anoLetivo AND t.ativa = true " +
           "WHERE h.ativo = true " +
           "GROUP BY h " +
           "ORDER BY turmaCount ASC, h.diaSemana, h.horaInicio")
    List<Object[]> findByOccupancyLevel(@Param("centroId") Long centroId,
                                       @Param("anoLetivo") Integer anoLetivo);

    /**
     * Conta turmas por horário.
     * 
     * @param horarioId ID do horário
     * @param centroId ID do centro
     * @param anoLetivo Ano letivo
     * @return Número de turmas no horário
     */
    @Query("SELECT COUNT(t) FROM Turma t " +
           "JOIN t.anoLetivo al " +
           "WHERE t.horario.id = :horarioId " +
           "AND t.centro.id = :centroId " +
           "AND al.ano = :anoLetivo " +
           "AND t.ativa = true")
    long countTurmasByHorario(@Param("horarioId") Long horarioId,
                             @Param("centroId") Long centroId,
                             @Param("anoLetivo") Integer anoLetivo);

    // Método alternativo para compatibilidade
    default List<Horario> findByAtivoTrue() {
        return findByAtivoTrueOrderByDiaSemanaAscHoraInicioAsc();
    }
}