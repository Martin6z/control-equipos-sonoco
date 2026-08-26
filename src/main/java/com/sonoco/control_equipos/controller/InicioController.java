package com.sonoco.control_equipos.controller;

import com.sonoco.control_equipos.repository.EquipoRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

    private final EquipoRepository equipoRepository;

    public InicioController(EquipoRepository equipoRepository) {
        this.equipoRepository = equipoRepository;
    }

    @GetMapping("/")
    public String inicio(
            Authentication authentication,
            Model model) {

        // ============================================
        // ADMIN
        // ============================================

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {

            // Total de equipos
            model.addAttribute(
                    "totalEquipos",
                    equipoRepository.count()
            );

            // Equipos dentro
            model.addAttribute(
                    "equiposDentro",
                    equipoRepository.countByEstadoIgnoreCase("DENTRO")
            );

            // Equipos fuera
            model.addAttribute(
                    "equiposFuera",
                    equipoRepository.countByEstadoIgnoreCase("FUERA")
            );

            // Autorizaciones pendientes
            model.addAttribute(
                    "autorizacionesPendientes",
                    equipoRepository.countByAutorizacionIgnoreCase("PENDIENTE")
            );

            return "admin";
        }


        // ============================================
        // PORTERÍA
        // ============================================

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_PORTERIA"))) {

            return "porteria";
        }


        return "login";
    }


    @GetMapping("/login")
    public String login() {

        return "login";
    }
}