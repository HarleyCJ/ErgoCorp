package com.ergocorp.app.repository;

import com.ergocorp.app.model.BitacoraOperacion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BitacoraOperacionRepository extends JpaRepository<BitacoraOperacion, Long> {

    List<BitacoraOperacion> findAllByOrderByFechaHoraDesc();
}
