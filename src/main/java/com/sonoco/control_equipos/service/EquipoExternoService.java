package com.sonoco.control_equipos.service;

import com.sonoco.control_equipos.model.EquipoExterno;
import com.sonoco.control_equipos.model.Movimiento;
import com.sonoco.control_equipos.repository.EquipoExternoRepository;
import com.sonoco.control_equipos.repository.MovimientoRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EquipoExternoService {

    private final EquipoExternoRepository equipoExternoRepository;
    private final MovimientoRepository movimientoRepository;
    private final CodigoInternoService codigoInternoService;

    public EquipoExternoService(
            EquipoExternoRepository equipoExternoRepository,
            MovimientoRepository movimientoRepository,
            CodigoInternoService codigoInternoService) {

        this.equipoExternoRepository = equipoExternoRepository;
        this.movimientoRepository = movimientoRepository;
        this.codigoInternoService = codigoInternoService;
    }

    // =========================================================
    // LISTAR EQUIPOS TEMPORALES DENTRO
    // =========================================================

    @Transactional(readOnly = true)
    public List<EquipoExterno> listarDentro() {

        return equipoExternoRepository.findByEstado("DENTRO");
    }

    // =========================================================
    // REGISTRAR INGRESO
    // =========================================================

    @Transactional
    public void registrarIngreso(
            EquipoExterno equipo,
            Authentication authentication) {

        LocalDateTime ahora = LocalDateTime.now();

        // -----------------------------------------------------
        // DATOS DEL INGRESO
        // -----------------------------------------------------

        equipo.setFechaEntrada(ahora);
        equipo.setFechaSalida(null);
        equipo.setEstado("DENTRO");

        equipo.setUsuarioPorteria(
                authentication.getName()
        );

        // -----------------------------------------------------
        // GUARDAR EQUIPO
        // -----------------------------------------------------

        equipo = equipoExternoRepository.save(equipo);

        // -----------------------------------------------------
        // GENERAR CÓDIGO INTERNO
        // -----------------------------------------------------

        codigoInternoService.asegurarCodigoExterno(equipo);

        equipoExternoRepository.save(equipo);

        // -----------------------------------------------------
        // REGISTRAR MOVIMIENTO DE INGRESO
        // -----------------------------------------------------

        Movimiento movimiento =
                new Movimiento(
                        equipo.getId(),
                        equipo.getSerial(),
                        equipo.getNombrePersona(),
                        "INGRESO",
                        authentication.getName(),
                        ahora
                );

        movimientoRepository.save(movimiento);
    }

    // =========================================================
    // REGISTRAR SALIDA
    // =========================================================

    @Transactional
    public void registrarSalida(
            Long id,
            Authentication authentication) {

        EquipoExterno equipo =
                equipoExternoRepository
                        .findById(id)
                        .orElseThrow(
                                () -> new IllegalArgumentException(
                                        "Equipo externo no encontrado: " + id
                                )
                        );

        // -----------------------------------------------------
        // VALIDAR ESTADO ACTUAL
        // -----------------------------------------------------

        if (!"DENTRO".equalsIgnoreCase(equipo.getEstado())) {

            throw new IllegalStateException(
                    "El equipo externo ya se encuentra FUERA."
            );
        }

        LocalDateTime ahora =
                LocalDateTime.now();

        // -----------------------------------------------------
        // REGISTRAR SALIDA
        // -----------------------------------------------------

        equipo.setFechaSalida(ahora);
        equipo.setEstado("FUERA");

        equipoExternoRepository.save(equipo);

        // -----------------------------------------------------
        // REGISTRAR MOVIMIENTO DE SALIDA
        // -----------------------------------------------------

        Movimiento movimiento =
                new Movimiento(
                        equipo.getId(),
                        equipo.getSerial(),
                        equipo.getNombrePersona(),
                        "SALIDA",
                        authentication.getName(),
                        ahora
                );

        movimientoRepository.save(movimiento);
    }
}