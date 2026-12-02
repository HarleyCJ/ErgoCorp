package com.ergocorp.app.repository;

import com.ergocorp.app.model.Pieza;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface PiezaRepository extends JpaRepository<Pieza, Long> {

    Optional<Pieza> findByCodigo(String codigo);

    Optional<Pieza> findByNombre(String nombre);

    long countByStockLessThan(Integer stock);

    long countByStockGreaterThan(Integer stock);

    @Modifying
    @Transactional
    @Query("update Pieza p set p.version = 0 where p.version is null")
    void inicializarVersiones();
}
