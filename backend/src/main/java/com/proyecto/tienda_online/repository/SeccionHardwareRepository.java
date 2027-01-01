package com.proyecto.tienda_online.repository;

import com.proyecto.tienda_online.model.SeccionHardware;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeccionHardwareRepository extends JpaRepository<SeccionHardware, Long> {
    boolean existsByNombreIgnoreCase(String nombre);
}
