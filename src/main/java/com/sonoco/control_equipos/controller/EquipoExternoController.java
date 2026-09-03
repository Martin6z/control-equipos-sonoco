package com.sonoco.control_equipos.controller;

import com.sonoco.control_equipos.model.EquipoExterno;
import com.sonoco.control_equipos.service.EquipoExternoService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
@RequestMapping("/porteria/equipos-temporales")
public class EquipoExternoController {

    private final EquipoExternoService equipoExternoService;

    public EquipoExternoController(
            EquipoExternoService equipoExternoService) {

        this.equipoExternoService = equipoExternoService;
    }

    // =========================================================
    // LISTAR EQUIPOS TEMPORALES DENTRO
    // =========================================================

    @GetMapping
    public String listar(Model model) {

        model.addAttribute(
                "equipos",
                equipoExternoService.listarDentro()
        );

        return "equipos-temporales";
    }

    // =========================================================
    // FORMULARIO NUEVO EQUIPO TEMPORAL
    // =========================================================

    @GetMapping("/nuevo")
    public String nuevo(Model model) {

        model.addAttribute(
                "equipo",
                new EquipoExterno()
        );

        return "equipo-temporal-form";
    }

    // =========================================================
    // REGISTRAR INGRESO
    // =========================================================

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute EquipoExterno equipo,
            Authentication authentication) {

        equipoExternoService.registrarIngreso(
                equipo,
                authentication
        );

        return "redirect:/porteria/equipos-temporales";
    }

    // =========================================================
    // REGISTRAR SALIDA
    // =========================================================

    @PostMapping("/salida/{id}")
    public String registrarSalida(
            @PathVariable Long id,
            Authentication authentication) {

        equipoExternoService.registrarSalida(
                id,
                authentication
        );

        return "redirect:/porteria/equipos-temporales";
    }
}