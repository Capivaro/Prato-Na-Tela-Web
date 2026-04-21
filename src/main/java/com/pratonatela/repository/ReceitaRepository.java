package com.pratonatela.repository;

import com.pratonatela.model.Receita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ReceitaRepository extends JpaRepository<Receita, Long> {
    List<Receita> findByAtivoTrue();

    boolean existsByTipoIdAndAtivoTrue(Long tipoId);

    @Query("SELECT r FROM Receita r WHERE r.ativo = true " +
           "AND (:tipoId IS NULL OR r.tipo.id = :tipoId) " +
           "AND (:gostoId IS NULL OR r.gosto.id = :gostoId) " +
           "AND (:notaMin IS NULL OR r.nota >= :notaMin) " +
           "AND (:precoMax IS NULL OR r.precoMedio <= :precoMax)")
    List<Receita> filtrar(@Param("tipoId") Long tipoId,
                          @Param("gostoId") Long gostoId,
                          @Param("notaMin") Double notaMin,
                          @Param("precoMax") Double precoMax);
}
