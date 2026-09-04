package com.sonoco.control_equipos.controller;

import com.sonoco.control_equipos.model.Equipo;
import com.sonoco.control_equipos.repository.EquipoRepository;
import com.sonoco.control_equipos.service.EquipoService;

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
    private final EquipoService equipoService;

    public EquipoController(
            EquipoRepository equipoRepository,
            EquipoService equipoService) {

        this.equipoRepository = equipoRepository;
        this.equipoService = equipoService;
    }

    // =========================================================
    // LISTAR EQUIPOS
    // =========================================================

    @GetMapping
    public String listarEquipos(
            @RequestParam(required = false) String buscar,
            Model model) {

        List<Equipo> equipos;

        if (buscar != null && !buscar.trim().isEmpty()) {

            String texto = buscar.trim();

            equipos =
                    equipoRepository
                            .findBySerialContainingIgnoreCaseOrAfContainingIgnoreCaseOrUsuarioContainingIgnoreCaseOrCodigoInternoContainingIgnoreCase(
                                    texto,
                                    texto,
                                    texto,
                                    texto
                            );

        } else {

            equipos = equipoRepository.findAll();
        }

        // =========================================================
        // ORDEN DE EQUIPOS
        // =========================================================
        //
        // Los equipos modificados más recientemente aparecen
        // primero.
        //
        // Los registros antiguos que todavía tengan fecha null
        // quedan al final.
        //
        // Si dos equipos tienen exactamente la misma fecha,
        // se utiliza el ID más reciente como segundo criterio.
        // =========================================================

        equipos.sort((equipoA, equipoB) -> {

            LocalDateTime fechaA =
                    equipoA.getFechaActualizacion();

            LocalDateTime fechaB =
                    equipoB.getFechaActualizacion();

            // Los equipos sin fecha quedan al final.
            if (fechaA == null && fechaB == null) {

                Long idA = equipoA.getId();
                Long idB = equipoB.getId();

                if (idA == null && idB == null) {
                    return 0;
                }

                if (idA == null) {
                    return 1;
                }

                if (idB == null) {
                    return -1;
                }

                return idB.compareTo(idA);
            }

            if (fechaA == null) {
                return 1;
            }

            if (fechaB == null) {
                return -1;
            }

            int comparacionFecha =
                    fechaB.compareTo(fechaA);

            if (comparacionFecha != 0) {
                return comparacionFecha;
            }

            Long idA = equipoA.getId();
            Long idB = equipoB.getId();

            if (idA == null && idB == null) {
                return 0;
            }

            if (idA == null) {
                return 1;
            }

            if (idB == null) {
                return -1;
            }

            return idB.compareTo(idA);
        });

        model.addAttribute(
                "equipos",
                equipos
        );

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

    // =========================================================
    // NUEVO EQUIPO
    // =========================================================

    @GetMapping("/nuevo")
    public String nuevoEquipo(Model model) {

        Equipo equipo = new Equipo();

        equipo.setEstado("DENTRO");
        equipo.setAutorizacion("PENDIENTE");
        equipo.setPrivilegioSalida(false);

        model.addAttribute(
                "equipo",
                equipo
        );

        return "equipo-form";
    }

    // =========================================================
    // EDITAR EQUIPO
    // =========================================================

    @GetMapping("/editar/{id}")
    public String editarEquipo(
            @PathVariable Long id,
            Model model) {

        Equipo equipo =
                equipoService.obtenerPorId(id);

        model.addAttribute(
                "equipo",
                equipo
        );

        return "equipo-form";
    }

    // =========================================================
    // GUARDAR EQUIPO
    // =========================================================

    @PostMapping("/guardar")
    public String guardarEquipo(
            @ModelAttribute Equipo equipo) {

        equipoService.guardarEquipo(equipo);

        return "redirect:/admin/equipos";
    }

    // =========================================================
    // APROBAR SALIDA
    // =========================================================

    @PostMapping("/aprobar/{id}")
    public String aprobarSalida(
            @PathVariable Long id) {

        equipoService.aprobarSalida(id);

        return "redirect:/admin/equipos";
    }

    // =========================================================
    // REVOCAR AUTORIZACIÓN
    // =========================================================

    @PostMapping("/revocar/{id}")
    public String revocarAutorizacion(
            @PathVariable Long id) {

        equipoService.revocarAutorizacion(id);

        return "redirect:/admin/equipos";
    }

    // =========================================================
    // CONCEDER PRIVILEGIO PERMANENTE
    // =========================================================

    @PostMapping("/conceder-privilegio/{id}")
    public String concederPrivilegio(
            @PathVariable Long id) {

        equipoService.concederPrivilegio(id);

        return "redirect:/admin/equipos";
    }

    // =========================================================
    // REVOCAR PRIVILEGIO PERMANENTE
    // =========================================================

    @PostMapping("/revocar-privilegio/{id}")
    public String revocarPrivilegio(
            @PathVariable Long id) {

        equipoService.revocarPrivilegio(id);

        return "redirect:/admin/equipos";
    }

    // =========================================================
    // ELIMINAR EQUIPO
    // =========================================================

    @PostMapping("/eliminar/{id}")
    public String eliminarEquipo(
            @PathVariable Long id) {

        equipoService.eliminarEquipo(id);

        return "redirect:/admin/equipos";
    }

    // =========================================================
    // PORTERÍA
    // =========================================================

    @GetMapping("/porteria")
    public String porteria() {

        return "porteria";
    }

    // =========================================================
    // BUSCAR EQUIPO EN PORTERÍA
    // =========================================================

    @GetMapping("/porteria/buscar")
    public String buscarEquipoPorteria(
            @RequestParam String serial,
            Model model) {

        String codigoBuscado =
                serial == null
                        ? ""
                        : serial.trim();

        Equipo equipo =
                equipoService.buscarPorSerialOCodigo(
                        codigoBuscado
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

    // =========================================================
    // REGISTRAR SALIDA EN PORTERÍA
    // =========================================================

    @PostMapping("/porteria/salida/{id}")
    public String registrarSalida(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {

        EquipoService.ResultadoMovimiento resultado =
                equipoService.registrarSalida(
                        id,
                        authentication
                );

        if (!resultado.isExito()) {

            model.addAttribute(
                    "mensaje",
                    resultado.getMensaje()
            );

            model.addAttribute(
                    "tipoMensaje",
                    "error"
            );

            model.addAttribute(
                    "serialBuscado",
                    resultado.getEquipo().getSerial()
            );

            model.addAttribute(
                    "equipo",
                    resultado.getEquipo()
            );

            return "porteria";
        }

        return "redirect:/admin/equipos/porteria";
    }

    // =========================================================
    // REGISTRAR ENTRADA EN PORTERÍA
    // =========================================================

    @PostMapping("/porteria/entrada/{id}")
    public String registrarEntrada(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {

        EquipoService.ResultadoMovimiento resultado =
                equipoService.registrarEntrada(
                        id,
                        authentication
                );

        if (!resultado.isExito()) {

            model.addAttribute(
                    "mensaje",
                    resultado.getMensaje()
            );

            model.addAttribute(
                    "tipoMensaje",
                    "error"
            );

            model.addAttribute(
                    "serialBuscado",
                    resultado.getEquipo().getSerial()
            );

            model.addAttribute(
                    "equipo",
                    resultado.getEquipo()
            );

            return "porteria";
        }

        return "redirect:/admin/equipos/porteria";
    }
}