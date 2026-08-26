package com.sonoco.control_equipos.controller;

import com.sonoco.control_equipos.model.EquipoExterno;
import com.sonoco.control_equipos.model.Movimiento;
import com.sonoco.control_equipos.repository.EquipoExternoRepository;
import com.sonoco.control_equipos.repository.MovimientoRepository;
import com.sonoco.control_equipos.service.CodigoInternoService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/porteria/equipos-temporales")
public class EquipoExternoController {

    private final EquipoExternoRepository equipoExternoRepository;

    private final MovimientoRepository movimientoRepository;
    private final CodigoInternoService codigoInternoService;

    public EquipoExternoController(
            EquipoExternoRepository equipoExternoRepository,
            MovimientoRepository movimientoRepository,
            CodigoInternoService codigoInternoService) {

        this.equipoExternoRepository = equipoExternoRepository;
        this.movimientoRepository = movimientoRepository;
        this.codigoInternoService = codigoInternoService;
    }

    // ============================================================
    // LISTAR EQUIPOS TEMPORALES DENTRO
    // ============================================================

    @GetMapping
    public String listar(Model model) {

        model.addAttribute(
                "equipos",
                equipoExternoRepository.findByEstado("DENTRO")
        );

        return "equipos-temporales";
    }

    // ============================================================
    // FORMULARIO NUEVO EQUIPO TEMPORAL
    // ============================================================

    @GetMapping("/nuevo")
    public String nuevo(Model model) {

        model.addAttribute(
                "equipo",
                new EquipoExterno()
        );

        return "equipo-temporal-form";
    }

    // ============================================================
    // REGISTRAR INGRESO
    // ============================================================

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute EquipoExterno equipo,
            Authentication authentication) {

        LocalDateTime ahora = LocalDateTime.now();

        // Datos del ingreso

        equipo.setFechaEntrada(ahora);

        equipo.setFechaSalida(null);

        equipo.setEstado("DENTRO");

        equipo.setUsuarioPorteria(
                authentication.getName()
        );

        // Guardar equipo temporal

        equipoExternoRepository.save(equipo);

        codigoInternoService.asegurarCodigoExterno(equipo);
        equipoExternoRepository.save(equipo);

        // ========================================================
        // REGISTRAR MOVIMIENTO DE INGRESO
        // ========================================================

        Movimiento movimiento = new Movimiento(
                equipo.getId(),
                equipo.getSerial(),
                equipo.getNombrePersona(),
                "INGRESO",
                authentication.getName(),
                ahora
        );

        movimientoRepository.save(movimiento);

        return "redirect:/porteria/equipos-temporales";
    }

    // ============================================================
    // REGISTRAR SALIDA
    // ============================================================

    @PostMapping("/salida/{id}")
    public String registrarSalida(
            @PathVariable Long id,
            Authentication authentication) {

        EquipoExterno equipo =
                equipoExternoRepository
                        .findById(id)
                        .orElseThrow();

        LocalDateTime ahora = LocalDateTime.now();

        // Registrar salida

        equipo.setFechaSalida(ahora);

        equipo.setEstado("FUERA");

        equipoExternoRepository.save(equipo);

        // ========================================================
        // REGISTRAR MOVIMIENTO DE SALIDA
        // ========================================================

        Movimiento movimiento = new Movimiento(
                equipo.getId(),
                equipo.getSerial(),
                equipo.getNombrePersona(),
                "SALIDA",
                authentication.getName(),
                ahora
        );

        movimientoRepository.save(movimiento);

        return "redirect:/porteria/equipos-temporales";
    }
}