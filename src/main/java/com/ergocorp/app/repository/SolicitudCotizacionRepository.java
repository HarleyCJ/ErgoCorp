package com.ergocorp.app.repository;

import com.ergocorp.app.model.SolicitudCotizacion;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolicitudCotizacionRepository extends JpaRepository<SolicitudCotizacion, Long> {

    Optional<SolicitudCotizacion> findTopByOrderByIdDesc();

    List<SolicitudCotizacion> findByEstadoOrderByIdAsc(String estado);

    List<SolicitudCotizacion> findByEstadoInOrderByIdAsc(Collection<String> estados);

    long countByEstado(String estado);
}
