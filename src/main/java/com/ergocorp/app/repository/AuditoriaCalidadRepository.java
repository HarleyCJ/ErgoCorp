package com.ergocorp.app.repository;

import com.ergocorp.app.model.AuditoriaCalidad;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditoriaCalidadRepository extends JpaRepository<AuditoriaCalidad, Long> {

    List<AuditoriaCalidad> findAllByOrderByFechaDesc();

    List<AuditoriaCalidad> findBySolicitudIdOrderByFechaDesc(Long solicitudId);

    long countByDecision(String decision);

    long countByResultado(String resultado);
}
