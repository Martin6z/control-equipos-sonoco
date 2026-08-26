package com.sonoco.control_equipos.controller;

import com.sonoco.control_equipos.model.Equipo;
import com.sonoco.control_equipos.model.Movimiento;
import com.sonoco.control_equipos.repository.EquipoRepository;
import com.sonoco.control_equipos.repository.MovimientoRepository;
import com.sonoco.control_equipos.service.CodigoInternoService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/admin/equipos")
public class EquipoController {

    private final EquipoRepository equipoRepository;
    private final MovimientoRepository movimientoRepository;
    private final CodigoInternoService codigoInternoService;

    public EquipoController(
            EquipoRepository equipoRepository,
            MovimientoRepository movimientoRepository,
            CodigoInternoService codigoInternoService) {

        this.equipoRepository = equipoRepository;
        this.movimientoRepository = movimientoRepository;
        this.codigoInternoService = codigoInternoService;
    }


    // ============================================================
    // ADMIN - LISTADO Y BUSCADOR
    // ============================================================

    @GetMapping
    public String listarEquipos(
            @RequestParam(required = false) String buscar,
            Model model) {

        List<Equipo> equipos;

        if (buscar != null && !buscar.trim().isEmpty()) {

            String texto = buscar.trim();

            equipos = equipoRepository
                    .findBySerialContainingIgnoreCaseOrAfContainingIgnoreCaseOrUsuarioContainingIgnoreCaseOrCodigoInternoContainingIgnoreCase(
                            texto,
                            texto,
                            texto,
                            texto
                    );

        } else {

            equipos = equipoRepository.findAll();
        }


        model.addAttribute("equipos", equipos);

        model.addAttribute(
                "totalEquipos",
                equipoRepository.count()
        );

        model.addAttribute(
                "equiposDentro",
                equipoRepository.countByEstadoIgnoreCase("DENTRO")
        );

        model.addAttribute(
                "equiposFuera",
                equipoRepository.countByEstadoIgnoreCase("FUERA")
        );

        model.addAttribute(
                "pendientes",
                equipoRepository.countByAutorizacionIgnoreCase("PENDIENTE")
        );

        model.addAttribute(
                "aprobadas",
                equipoRepository.countByAutorizacionIgnoreCase("APROBADO")
        );

        model.addAttribute(
                "buscar",
                buscar == null ? "" : buscar
        );

        return "equipos";
    }


    // ============================================================
    // NUEVO EQUIPO
    // ============================================================

    @GetMapping("/nuevo")
    public String nuevoEquipo(Model model) {

        Equipo equipo = new Equipo();

        equipo.setEstado("DENTRO");
        equipo.setAutorizacion("PENDIENTE");

        model.addAttribute("equipo", equipo);

        return "equipo-form";
    }


    // ============================================================
    // EDITAR EQUIPO
    // ============================================================

    @GetMapping("/editar/{id}")
    public String editarEquipo(
            @PathVariable Long id,
            Model model) {

        Equipo equipo = equipoRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Equipo no encontrado: " + id
                        )
                );

        model.addAttribute("equipo", equipo);

        return "equipo-form";
    }


    // ============================================================
    // GUARDAR EQUIPO
    // ============================================================

    @PostMapping("/guardar")
    public String guardarEquipo(
            @ModelAttribute Equipo equipo) {

        if (equipo.getEstado() == null ||
                equipo.getEstado().isBlank()) {

            equipo.setEstado("DENTRO");
        }


        if (equipo.getAutorizacion() == null ||
                equipo.getAutorizacion().isBlank()) {

            equipo.setAutorizacion("PENDIENTE");
        }


        equipoRepository.save(equipo);

        codigoInternoService.asegurarCodigo(equipo);
        equipoRepository.save(equipo);

        return "redirect:/admin/equipos";
    }


    // ============================================================
    // APROBAR SALIDA
    // ============================================================

    @PostMapping("/aprobar/{id}")
    public String aprobarSalida(
            @PathVariable Long id) {

        Equipo equipo = equipoRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Equipo no encontrado: " + id
                        )
                );


        if ("DENTRO".equalsIgnoreCase(equipo.getEstado())) {

            equipo.setAutorizacion("APROBADO");

            equipoRepository.save(equipo);
        }


        return "redirect:/admin/equipos";
    }


    // ============================================================
    // REVOCAR AUTORIZACIÓN
    // ============================================================

    @PostMapping("/revocar/{id}")
    public String revocarAutorizacion(
            @PathVariable Long id) {

        Equipo equipo = equipoRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Equipo no encontrado: " + id
                        )
                );


        equipo.setAutorizacion("PENDIENTE");

        equipoRepository.save(equipo);

        return "redirect:/admin/equipos";
    }


    // ============================================================
    // ELIMINAR
    // ============================================================

    @PostMapping("/eliminar/{id}")
    public String eliminarEquipo(
            @PathVariable Long id) {

        equipoRepository.deleteById(id);

        return "redirect:/admin/equipos";
    }


    // ============================================================
    // PORTERÍA
    // ============================================================

    @GetMapping("/porteria")
    public String porteria() {

        return "porteria";
    }


    // ============================================================
    // BUSCAR EQUIPO DESDE PORTERÍA
    // ============================================================

    @GetMapping("/porteria/buscar")
    public String buscarEquipoPorteria(
            @RequestParam String serial,
            Model model) {

        String codigoBuscado = serial == null ? "" : serial.trim();

        Equipo equipo = equipoRepository
                .findBySerial(codigoBuscado)
                .orElseGet(() ->
                        equipoRepository
                                .findByCodigoInterno(codigoBuscado)
                                .orElse(null)
                );

        model.addAttribute(
                "serialBuscado",
                codigoBuscado
        );

        model.addAttribute(
                "equipo",
                equipo
        );

        return "porteria";
    }


    // ============================================================
    // REGISTRAR SALIDA
    // ============================================================

    @PostMapping("/porteria/salida/{id}")
    public String registrarSalida(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {

        Equipo equipo = equipoRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Equipo no encontrado: " + id
                        )
                );


        if (!"DENTRO".equalsIgnoreCase(equipo.getEstado())) {

            model.addAttribute(
                    "mensaje",
                    "El equipo ya se encuentra FUERA."
            );

            model.addAttribute(
                    "tipoMensaje",
                    "error"
            );

            model.addAttribute(
                    "serialBuscado",
                    equipo.getSerial()
            );

            model.addAttribute(
                    "equipo",
                    equipo
            );

            return "porteria";
        }


        if (equipo.getAutorizacion() == null ||
                !"APROBADO".equalsIgnoreCase(
                        equipo.getAutorizacion().trim())) {

            model.addAttribute(
                    "mensaje",
                    "SALIDA BLOQUEADA: el equipo no tiene una autorización aprobada."
            );

            model.addAttribute(
                    "tipoMensaje",
                    "error"
            );

            model.addAttribute(
                    "serialBuscado",
                    equipo.getSerial()
            );

            model.addAttribute(
                    "equipo",
                    equipo
            );

            return "porteria";
        }


        equipo.setEstado("FUERA");

        equipo.setAutorizacion("PENDIENTE");

        equipoRepository.save(equipo);


        String usuarioPorteria =
                authentication.getName();


        Movimiento movimiento = new Movimiento(
                equipo.getId(),
                equipo.getSerial(),
                "SALIDA",
                usuarioPorteria,
                LocalDateTime.now()
        );


        movimientoRepository.save(movimiento);


        model.addAttribute(
                "mensaje",
                "Salida registrada correctamente."
        );

        model.addAttribute(
                "tipoMensaje",
                "exito"
        );

        model.addAttribute(
                "serialBuscado",
                equipo.getSerial()
        );

        model.addAttribute(
                "equipo",
                equipo
        );

        return "porteria";
    }


    // ============================================================
    // REGISTRAR ENTRADA
    // ============================================================

    @PostMapping("/porteria/entrada/{id}")
    public String registrarEntrada(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {

        Equipo equipo = equipoRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Equipo no encontrado: " + id
                        )
                );


        if (!"FUERA".equalsIgnoreCase(equipo.getEstado())) {

            model.addAttribute(
                    "mensaje",
                    "El equipo ya se encuentra DENTRO."
            );

            model.addAttribute(
                    "tipoMensaje",
                    "error"
            );

            model.addAttribute(
                    "serialBuscado",
                    equipo.getSerial()
            );

            model.addAttribute(
                    "equipo",
                    equipo
            );

            return "porteria";
        }


        equipo.setEstado("DENTRO");

        equipoRepository.save(equipo);


        String usuarioPorteria =
                authentication.getName();


        Movimiento movimiento = new Movimiento(
                equipo.getId(),
                equipo.getSerial(),
                "ENTRADA",
                usuarioPorteria,
                LocalDateTime.now()
        );


        movimientoRepository.save(movimiento);


        model.addAttribute(
                "mensaje",
                "Entrada registrada correctamente."
        );

        model.addAttribute(
                "tipoMensaje",
                "exito"
        );

        model.addAttribute(
                "serialBuscado",
                equipo.getSerial()
        );

        model.addAttribute(
                "equipo",
                equipo
        );

        return "porteria";
    }

}