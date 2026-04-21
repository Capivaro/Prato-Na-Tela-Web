package com.pratonatela.repository;

import com.pratonatela.model.ReceitaIngrediente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ReceitaIngredienteRepository extends JpaRepository<ReceitaIngrediente, Long> {
    List<ReceitaIngrediente> findByReceitaId(Long receitaId);
    boolean existsByIngredienteId(Long ingredienteId);
    void deleteByReceitaId(Long receitaId);
}
