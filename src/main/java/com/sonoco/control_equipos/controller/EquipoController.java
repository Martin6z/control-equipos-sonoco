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
        equipo.setPrivilegioSalida(false);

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
    // APROBAR SALIDA INDIVIDUAL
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
    // REVOCAR AUTORIZACIÓN INDIVIDUAL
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
    // CONCEDER PRIVILEGIO PERMANENTE
    // ============================================================

    @PostMapping("/conceder-privilegio/{id}")
    public String concederPrivilegio(
            @PathVariable Long id) {

        Equipo equipo = equipoRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Equipo no encontrado: " + id
                        )
                );

        equipo.setPrivilegioSalida(true);

        equipoRepository.save(equipo);

        return "redirect:/admin/equipos";
    }

    // ============================================================
    // REVOCAR PRIVILEGIO PERMANENTE
    // ============================================================

    @PostMapping("/revocar-privilegio/{id}")
    public String revocarPrivilegio(
            @PathVariable Long id) {

        Equipo equipo = equipoRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Equipo no encontrado: " + id
                        )
                );

        equipo.setPrivilegioSalida(false);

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

        String codigoBuscado =
                serial == null ? "" : serial.trim();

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

        // --------------------------------------------------------
        // VERIFICAR QUE EL EQUIPO ESTÉ DENTRO
        // --------------------------------------------------------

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

        // --------------------------------------------------------
        // VERIFICAR AUTORIZACIÓN INDIVIDUAL
        // --------------------------------------------------------

        boolean tieneAutorizacion =
                equipo.getAutorizacion() != null
                        && "APROBADO".equalsIgnoreCase(
                        equipo.getAutorizacion().trim()
                );

        // --------------------------------------------------------
        // VERIFICAR PRIVILEGIO PERMANENTE DEL EQUIPO
        // --------------------------------------------------------

        boolean tienePrivilegio =
                equipo.isPrivilegioSalida();

        // --------------------------------------------------------
        // PERMITIR SALIDA SI:
        //
        // 1. Tiene autorización individual
        //             O
        // 2. Tiene privilegio permanente
        // --------------------------------------------------------

        if (!tieneAutorizacion && !tienePrivilegio) {

            model.addAttribute(
                    "mensaje",
                    "SALIDA BLOQUEADA: el equipo no tiene autorización aprobada ni privilegio de salida."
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

        // --------------------------------------------------------
        // REGISTRAR SALIDA
        // --------------------------------------------------------

        equipo.setEstado("FUERA");

        /*
         * La autorización individual se consume después
         * de realizar la salida.
         *
         * El privilegio permanente NO se modifica.
         *
         * Por lo tanto, un equipo privilegiado podrá
         * volver a salir en el futuro sin nueva autorización.
         */
        equipo.setAutorizacion("PENDIENTE");

        equipoRepository.save(equipo);

        // --------------------------------------------------------
        // REGISTRAR MOVIMIENTO
        // --------------------------------------------------------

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

        // --------------------------------------------------------
        // MENSAJE
        // --------------------------------------------------------

        if (tienePrivilegio && !tieneAutorizacion) {

            model.addAttribute(
                    "mensaje",
                    "Salida registrada correctamente. El equipo tiene privilegio de salida permanente."
            );

        } else {

            model.addAttribute(
                    "mensaje",
                    "Salida registrada correctamente."
            );
        }

        model.addAttribute(
                "tipoMensaje",
                "exito"
        );

        model.addAttribute(
                "serialBuscado",
                equipo.getSerial()
        );

        // Después de una salida exitosa volvemos al escáner limpio.
        return "redirect:/admin/equipos/porteria";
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

        // Después de una entrada exitosa volvemos al escáner limpio.
        return "redirect:/admin/equipos/porteria";
    }
}