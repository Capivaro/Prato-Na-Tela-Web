package com.pratonatela.repository;

import com.pratonatela.model.Gosto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface GostoRepository extends JpaRepository<Gosto, Long> {
    List<Gosto> findByAtivoTrue();
    boolean existsByNomeIgnoreCase(String nome);
}