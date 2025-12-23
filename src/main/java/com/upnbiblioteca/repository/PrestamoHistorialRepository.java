package com.upnbiblioteca.repository;

import com.upnbiblioteca.model.PrestamoHistorial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface PrestamoHistorialRepository extends JpaRepository<PrestamoHistorial, Long> {

    List<PrestamoHistorial> findAllByOrderByFechaRegistroDesc();
    
    List<PrestamoHistorial> findAllByOrderByIdDesc();

    List<PrestamoHistorial> findByUsuarioUsername(String username);
}
