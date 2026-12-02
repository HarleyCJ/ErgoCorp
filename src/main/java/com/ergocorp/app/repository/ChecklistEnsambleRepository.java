package com.ergocorp.app.repository;

import com.ergocorp.app.model.ChecklistEnsamble;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChecklistEnsambleRepository extends JpaRepository<ChecklistEnsamble, Long> {

    List<ChecklistEnsamble> findBySolicitudIdOrderByIdAsc(Long solicitudId);

    Optional<ChecklistEnsamble> findByIdAndSolicitudId(Long id, Long solicitudId);

    long countByCompletadoTrue();
}
