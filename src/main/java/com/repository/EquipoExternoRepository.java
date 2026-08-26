package com.sonoco.control_equipos.repository;

import com.sonoco.control_equipos.model.EquipoExterno;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EquipoExternoRepository
        extends JpaRepository<EquipoExterno, Long> {

    List<EquipoExterno> findByEstado(String estado);

    List<EquipoExterno> findBySerial(String serial);


    // ============================================================
    // BÚSQUEDA POR CÓDIGO INTERNO
    // ============================================================

    List<EquipoExterno> findByCodigoInterno(String codigoInterno);

    List<EquipoExterno> findByDocumento(String documento);

    List<EquipoExterno> findByNombrePersonaContainingIgnoreCase(
            String nombrePersona
    );

    List<EquipoExterno> findByEmpresaContainingIgnoreCase(
            String empresa
    );

    List<EquipoExterno> findByTipoEquipoContainingIgnoreCase(
            String tipoEquipo
    );

    List<EquipoExterno> findByMarcaContainingIgnoreCase(
            String marca
    );

    List<EquipoExterno> findByModeloContainingIgnoreCase(
            String modelo
    );

    List<EquipoExterno>
    findByNombrePersonaContainingIgnoreCaseOrDocumentoContainingIgnoreCaseOrEmpresaContainingIgnoreCaseOrTipoEquipoContainingIgnoreCaseOrMarcaContainingIgnoreCaseOrModeloContainingIgnoreCaseOrSerialContainingIgnoreCase(
            String nombrePersona,
            String documento,
            String empresa,
            String tipoEquipo,
            String marca,
            String modelo,
            String serial
    );
}