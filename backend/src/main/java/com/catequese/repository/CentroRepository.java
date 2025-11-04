package com.catequese.repository;

import com.catequese.entity.Centro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository para operações de dados da entidade Centro.
 * 
 * @author Sistema Catequese
 */
@Repository
public interface CentroRepository extends JpaRepository<Centro, Long>, 
                                         JpaSpecificationExecutor<Centro>,
                                         QuerydslPredicateExecutor<Centro> {

    /**
     * Busca centros ativos e não soft deleted.
     * 
     * @return Lista de centros ativos
     */
    List<Centro> findByAtivoTrueAndSoftDeleteFalse();

    /**
     * Busca centro por nome (case insensitive).
     * 
     * @param nome Nome do centro
     * @return Centro encontrado
     */
    Optional<Centro> findByNomeIgnoreCaseAndSoftDeleteFalse(String nome);

    /**
     * Busca centros por coordenador.
     * 
     * @param coordenadorId ID do coordenador
     * @return Lista de centros do coordenador
     */
    List<Centro> findByCoordenadorIdAndAtivoTrueAndSoftDeleteFalse(Long coordenadorId);

    /**
     * Verifica se existe centro com o nome especificado.
     * 
     * @param nome Nome do centro
     * @return true se existe, false caso contrário
     */
    boolean existsByNomeIgnoreCaseAndSoftDeleteFalse(String nome);

    /**
     * Verifica se existe centro com o nome especificado, excluindo um ID.
     * 
     * @param nome Nome do centro
     * @param id ID a excluir da verificação
     * @return true se existe, false caso contrário
     */
    boolean existsByNomeIgnoreCaseAndIdNotAndSoftDeleteFalse(String nome, Long id);

    /**
     * Busca centros com estatísticas agregadas.
     * TODO: Implementar quando relacionamentos estiverem completos
     * 
     * @return Lista de centros com estatísticas
     */
    // @Query("SELECT c.id, c.nome, c.morada, c.telefone, c.email, " +
    //        "c.coordenadorId, coord.nome as coordenadorNome, c.ativo, " +
    //        "c.createdAt, c.updatedAt, " +
    //        "COUNT(DISTINCT s.id) as totalSalas, " +
    //        "COUNT(DISTINCT t.id) as totalTurmas, " +
    //        "COUNT(DISTINCT tc.catecumeno.id) as totalCatecumenos " +
    //        "FROM Centro c " +
    //        "LEFT JOIN c.coordenador coord " +
    //        "LEFT JOIN c.salas s ON s.ativa = true AND s.softDelete = false " +
    //        "LEFT JOIN Turma t ON t.centro = c AND t.ativa = true AND t.softDelete = false " +
    //        "LEFT JOIN TurmaCatecumeno tc ON tc.turma = t AND tc.ativo = true " +
    //        "WHERE c.softDelete = false " +
    //        "GROUP BY c.id, c.nome, c.morada, c.telefone, c.email, " +
    //        "c.coordenadorId, coord.nome, c.ativo, c.createdAt, c.updatedAt " +
    //        "ORDER BY c.nome")
    // List<Object[]> findCentrosWithStatistics();

    /**
     * Busca centros por nome contendo texto (busca parcial).
     * 
     * @param nome Texto a buscar no nome
     * @return Lista de centros encontrados
     */
    @Query("SELECT c FROM Centro c WHERE c.softDelete = false " +
           "AND c.ativo = true " +
           "AND LOWER(c.nome) LIKE LOWER(CONCAT('%', :nome, '%')) " +
           "ORDER BY c.nome")
    List<Centro> findByNomeContainingIgnoreCase(@Param("nome") String nome);
}