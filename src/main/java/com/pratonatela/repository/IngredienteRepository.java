package com.pratonatela.repository;

import com.pratonatela.model.Ingrediente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface IngredienteRepository extends JpaRepository<Ingrediente, Long> {
    List<Ingrediente> findByAtivoTrue();
    boolean existsByGostoIdAndAtivoTrue(Long gostoId);
}
