package com.catequese.repository;

import com.catequese.entity.AnoLetivo;
import com.catequese.entity.Catecumeno;
import com.catequese.entity.Centro;
import com.catequese.entity.Etapa;
import com.catequese.entity.Matricula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository para operações de dados da entidade Matricula.
 * 
 * @author Sistema Catequese
 */
@Repository
public interface MatriculaRepository extends JpaRepository<Matricula, Long>, 
                                           JpaSpecificationExecutor<Matricula>,
                                           QuerydslPredicateExecutor<Matricula> {

    /**
     * Verifica se existe matrícula para catecúmeno no ano letivo.
     */
    boolean existsByCatecumenoAndAnoLetivoAndSoftDeleteFalse(Catecumeno catecumeno, AnoLetivo anoLetivo);

    /**
     * Busca matrículas por centro e ano letivo.
     */
    List<Matricula> findByCentroAndAnoLetivoAndSoftDeleteFalse(Centro centro, AnoLetivo anoLetivo);

    /**
     * Busca matrículas por etapa e ano letivo.
     */
    List<Matricula> findByEtapaAndAnoLetivoAndSoftDeleteFalse(Etapa etapa, AnoLetivo anoLetivo);

    /**
     * Busca matrículas por catecúmeno.
     */
    List<Matricula> findByCatecumenoAndSoftDeleteFalseOrderByDataMatriculaDesc(Catecumeno catecumeno);

    /**
     * Busca matrículas por estado.
     */
    List<Matricula> findByEstadoAndSoftDeleteFalse(Matricula.EstadoMatricula estado);

    /**
     * Busca matrículas ativas por centro.
     */
    @Query("SELECT m FROM Matricula m WHERE m.centro = :centro " +
           "AND m.estado IN ('CONFIRMADA', 'ATIVA') " +
           "AND m.softDelete = false " +
           "ORDER BY m.catecumeno.nome")
    List<Matricula> findMatriculasAtivasByCentro(@Param("centro") Centro centro);

    /**
     * Conta matrículas por etapa e ano letivo.
     */
    @Query("SELECT COUNT(m) FROM Matricula m WHERE m.etapa = :etapa " +
           "AND m.anoLetivo = :anoLetivo " +
           "AND m.softDelete = false")
    Long countByEtapaAndAnoLetivo(@Param("etapa") Etapa etapa, @Param("anoLetivo") AnoLetivo anoLetivo);

    /**
     * Busca estatísticas de matrículas por centro.
     */
    @Query("SELECT m.centro.id, m.centro.nome, " +
           "COUNT(m) as total, " +
           "SUM(CASE WHEN m.estado = 'PENDENTE' THEN 1 ELSE 0 END) as pendentes, " +
           "SUM(CASE WHEN m.estado = 'CONFIRMADA' THEN 1 ELSE 0 END) as confirmadas, " +
           "SUM(CASE WHEN m.estado = 'ATIVA' THEN 1 ELSE 0 END) as ativas, " +
           "SUM(CASE WHEN m.estado = 'CONCLUIDA' THEN 1 ELSE 0 END) as concluidas " +
           "FROM Matricula m " +
           "WHERE m.anoLetivo = :anoLetivo AND m.softDelete = false " +
           "GROUP BY m.centro.id, m.centro.nome " +
           "ORDER BY m.centro.nome")
    List<Object[]> findEstatisticasPorCentro(@Param("anoLetivo") AnoLetivo anoLetivo);
}