package com.catequese.repository;

import com.catequese.entity.Etapa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository para operações de dados da entidade Etapa.
 * 
 * @author Sistema Catequese
 */
@Repository
public interface EtapaRepository extends JpaRepository<Etapa, Long>, 
                                        JpaSpecificationExecutor<Etapa>,
                                        QuerydslPredicateExecutor<Etapa> {

    /**
     * Busca etapas ativas e não soft deleted.
     * 
     * @return Lista de etapas ativas ordenadas por ordem sequencial
     */
    List<Etapa> findByAtivaTrueAndSoftDeleteFalseOrderByOrdemSequencial();

    /**
     * Busca etapa por nome (case insensitive).
     * 
     * @param nome Nome da etapa
     * @return Etapa encontrada
     */
    Optional<Etapa> findByNomeIgnoreCaseAndSoftDeleteFalse(String nome);

    /**
     * Busca etapa por ordem sequencial.
     * 
     * @param ordemSequencial Ordem sequencial
     * @return Etapa encontrada
     */
    Optional<Etapa> findByOrdemSequencialAndSoftDeleteFalse(Integer ordemSequencial);

    /**
     * Verifica se existe etapa com o nome especificado.
     * 
     * @param nome Nome da etapa
     * @return true se existe, false caso contrário
     */
    boolean existsByNomeIgnoreCaseAndSoftDeleteFalse(String nome);

    /**
     * Verifica se existe etapa com o nome especificado, excluindo um ID.
     * 
     * @param nome Nome da etapa
     * @param id ID a excluir da verificação
     * @return true se existe, false caso contrário
     */
    boolean existsByNomeIgnoreCaseAndIdNotAndSoftDeleteFalse(String nome, Long id);

    /**
     * Verifica se existe etapa com a ordem sequencial especificada.
     * 
     * @param ordemSequencial Ordem sequencial
     * @return true se existe, false caso contrário
     */
    boolean existsByOrdemSequencialAndSoftDeleteFalse(Integer ordemSequencial);

    /**
     * Verifica se existe etapa com a ordem sequencial especificada, excluindo um ID.
     * 
     * @param ordemSequencial Ordem sequencial
     * @param id ID a excluir da verificação
     * @return true se existe, false caso contrário
     */
    boolean existsByOrdemSequencialAndIdNotAndSoftDeleteFalse(Integer ordemSequencial, Long id);

    /**
     * Busca etapas por faixa etária.
     * 
     * @param idade Idade a verificar
     * @return Lista de etapas compatíveis com a idade
     */
    @Query("SELECT e FROM Etapa e WHERE e.softDelete = false " +
           "AND e.ativa = true " +
           "AND :idade BETWEEN e.idadeMinima AND e.idadeMaxima " +
           "ORDER BY e.ordemSequencial")
    List<Etapa> findByIdadeCompativel(@Param("idade") Integer idade);

    /**
     * Busca etapas com estatísticas agregadas.
     * 
     * @return Lista de etapas com estatísticas
     */
    @Query("SELECT e.id, e.nome, e.idadeMinima, e.idadeMaxima, " +
           "e.ordemSequencial, e.descricao, e.corHex, e.ativa, " +
           "e.createdAt, e.updatedAt, " +
           "COUNT(DISTINCT m.id) as totalMatriculas, " +
           "COUNT(DISTINCT t.id) as totalTurmas " +
           "FROM Etapa e " +
           "LEFT JOIN Matricula m ON m.etapa = e AND m.softDelete = false " +
           "LEFT JOIN Turma t ON t.etapa = e AND t.ativa = true AND t.softDelete = false " +
           "WHERE e.softDelete = false " +
           "GROUP BY e.id, e.nome, e.idadeMinima, e.idadeMaxima, " +
           "e.ordemSequencial, e.descricao, e.corHex, e.ativa, " +
           "e.createdAt, e.updatedAt " +
           "ORDER BY e.ordemSequencial")
    List<Object[]> findEtapasWithStatistics();

    // Métodos alternativos para compatibilidade
    default List<Etapa> findByAtivoTrueOrderByOrdemSequencial() {
        return findByAtivaTrueAndSoftDeleteFalseOrderByOrdemSequencial();
    }

    default Optional<Etapa> findByOrdemSequencialAndAtivoTrue(int ordemSequencial) {
        return findByOrdemSequencialAndSoftDeleteFalse(ordemSequencial);
    }

    default List<Etapa> findEtapasCompativeisComIdade(Integer idade) {
        return findByIdadeCompativel(idade);
    }

    default boolean existsByOrdemSequencialAndIdNotAndAtivoTrue(Integer ordemSequencial, Long id) {
        return existsByOrdemSequencialAndIdNotAndSoftDeleteFalse(ordemSequencial, id);
    }

    default boolean existsByOrdemSequencialAndAtivoTrue(Integer ordemSequencial) {
        return existsByOrdemSequencialAndSoftDeleteFalse(ordemSequencial);
    }
}