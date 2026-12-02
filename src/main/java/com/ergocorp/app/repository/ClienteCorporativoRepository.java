package com.ergocorp.app.repository;

import com.ergocorp.app.model.ClienteCorporativo;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteCorporativoRepository extends JpaRepository<ClienteCorporativo, Long> {

    Optional<ClienteCorporativo> findByNit(String nit);
}
