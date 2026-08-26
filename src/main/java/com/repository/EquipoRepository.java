package com.sonoco.control_equipos.repository;

import com.sonoco.control_equipos.model.Equipo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EquipoRepository extends JpaRepository<Equipo, Long> {

    // ============================================================
    // BÚSQUEDA EXACTA POR SERIAL
    // ============================================================

    Optional<Equipo> findBySerial(String serial);



    // ============================================================
    // BÚSQUEDA POR CÓDIGO INTERNO
    // ============================================================

    Optional<Equipo> findByCodigoInterno(String codigoInterno);

    // ============================================================
    // BÚSQUEDA POR SERIAL
    // ============================================================

    List<Equipo> findBySerialContainingIgnoreCase(
            String serial
    );


    // ============================================================
    // BÚSQUEDA POR AF
    // ============================================================

    List<Equipo> findByAfContainingIgnoreCase(
            String af
    );


    // ============================================================
    // BÚSQUEDA POR USUARIO
    // ============================================================

    List<Equipo> findByUsuarioContainingIgnoreCase(
            String usuario
    );


    // ============================================================
    // BÚSQUEDA POR DEPARTAMENTO
    // ============================================================

    List<Equipo> findByDepartamentoContainingIgnoreCase(
            String departamento
    );


    // ============================================================
    // MÉTODO ANTERIOR
    // SE MANTIENE PORQUE EquipoController LO UTILIZA
    // ============================================================

    List<Equipo> findBySerialContainingIgnoreCaseOrAfContainingIgnoreCaseOrUsuarioContainingIgnoreCaseOrCodigoInternoContainingIgnoreCase(
            String serial,
            String af,
            String usuario,
            String codigoInterno
    );


    // ============================================================
    // CONTADORES
    // ============================================================

    long countByEstadoIgnoreCase(String estado);

    long countByAutorizacionIgnoreCase(String autorizacion);
}