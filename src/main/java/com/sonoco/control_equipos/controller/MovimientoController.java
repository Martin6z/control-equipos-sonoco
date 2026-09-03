package com.sonoco.control_equipos.controller;

import com.sonoco.control_equipos.model.Equipo;
import com.sonoco.control_equipos.model.EquipoExterno;
import com.sonoco.control_equipos.model.Movimiento;
import com.sonoco.control_equipos.service.MovimientoService;
import com.sonoco.control_equipos.service.ReportePdfService;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin/movimientos")
public class MovimientoController {

    private final MovimientoService movimientoService;
    private final ReportePdfService reportePdfService;

    public MovimientoController(
            MovimientoService movimientoService,
            ReportePdfService reportePdfService) {

        this.movimientoService = movimientoService;
        this.reportePdfService = reportePdfService;
    }

    // =========================================================
    // LISTADO PRINCIPAL
    // =========================================================

    @GetMapping
    public String listarMovimientos(Model model) {

        prepararBase(model, "", false);

        return "movimientos";
    }

    // =========================================================
    // BÚSQUEDA DE MOVIMIENTOS
    // =========================================================

    @GetMapping("/buscar")
    public String buscarMovimientos(
            @RequestParam(name = "valor", required = false, defaultValue = "") String valor,
            @RequestParam(name = "tipo", required = false, defaultValue = "") String tipo,
            @RequestParam(name = "id", required = false) Long id,
            @RequestParam(name = "pagina", defaultValue = "0") int pagina,
            Model model) {

        String texto = valor == null ? "" : valor.trim();

        if (pagina < 0) {
            pagina = 0;
        }

        // -----------------------------------------------------
        // SIN BÚSQUEDA
        // -----------------------------------------------------

        if (texto.isEmpty()) {

            prepararBase(model, "", false);

            return "movimientos";
        }

        // -----------------------------------------------------
        // BUSCAR RESULTADOS
        // -----------------------------------------------------

        List<MovimientoService.ResultadoBusqueda> resultados =
                movimientoService.buscarResultados(texto);

        // -----------------------------------------------------
        // SI SOLO EXISTE UN RESULTADO,
        // SELECCIONARLO AUTOMÁTICAMENTE
        // -----------------------------------------------------

        if (id == null && resultados.size() == 1) {

            MovimientoService.ResultadoBusqueda unico =
                    resultados.get(0);

            tipo = unico.getTipo();
            id = unico.getId();
        }

        // -----------------------------------------------------
        // MOSTRAR RESULTADOS SIN MEZCLAR HISTORIALES
        // -----------------------------------------------------

        if (id == null || tipo == null || tipo.isBlank()) {

            prepararBase(model, texto, true);

            model.addAttribute(
                    "resultados",
                    resultados
            );

            return "movimientos";
        }

        // -----------------------------------------------------
        // ENCONTRAR RESULTADO SELECCIONADO
        // -----------------------------------------------------

        MovimientoService.ResultadoBusqueda seleccionado =
                movimientoService.encontrarResultado(
                        resultados,
                        tipo,
                        id
                );

        if (seleccionado == null) {

            prepararBase(model, texto, true);

            model.addAttribute(
                    "resultados",
                    resultados
            );

            return "movimientos";
        }

        // -----------------------------------------------------
        // OBTENER HISTORIAL EXACTO
        // -----------------------------------------------------

        List<Movimiento> todos =
                movimientoService.obtenerMovimientosExactos(
                        seleccionado
                );

        // -----------------------------------------------------
        // ORDENAR
        // -----------------------------------------------------

        movimientoService.ordenar(todos);

        // -----------------------------------------------------
        // PAGINACIÓN
        // -----------------------------------------------------

        MovimientoService.ResultadoPaginacion paginacion =
                movimientoService.paginar(
                        todos,
                        pagina
                );

        pagina = paginacion.getPaginaActual();

        List<Movimiento> paginaMovimientos =
                paginacion.getMovimientos();

        int total =
                paginacion.getTotal();

        int totalPaginas =
                paginacion.getTotalPaginas();

        int desde =
                paginacion.getDesde();

        int hasta =
                paginacion.getHasta();

        // -----------------------------------------------------
        // INFORMACIÓN PRINCIPAL
        // -----------------------------------------------------

        model.addAttribute(
                "valorBuscado",
                texto
        );

        model.addAttribute(
                "busquedaRealizada",
                true
        );

        model.addAttribute(
                "resultados",
                resultados
        );

        model.addAttribute(
                "resultadoSeleccionado",
                seleccionado
        );

        // -----------------------------------------------------
        // EQUIPO SONOCO
        // -----------------------------------------------------

        model.addAttribute(
                "equipoEncontrado",
                "SONOCO".equalsIgnoreCase(
                        seleccionado.getTipo()
                )
                        ? seleccionado.getEquipo()
                        : null
        );

        // -----------------------------------------------------
        // EQUIPO EXTERNO
        // -----------------------------------------------------

        model.addAttribute(
                "equipoExternoEncontrado",
                "EXTERNO".equalsIgnoreCase(
                        seleccionado.getTipo()
                )
                        ? seleccionado.getExterno()
                        : null
        );

        // -----------------------------------------------------
        // MOVIMIENTOS
        // -----------------------------------------------------

        model.addAttribute(
                "movimientos",
                paginaMovimientos
        );

        model.addAttribute(
                "totalMovimientos",
                total
        );

        model.addAttribute(
                "ultimoMovimiento",
                todos.isEmpty()
                        ? null
                        : todos.get(0)
        );

        model.addAttribute(
                "estadoActual",
                movimientoService.obtenerEstadoActual(
                        todos.isEmpty()
                                ? null
                                : todos.get(0)
                )
        );

        // -----------------------------------------------------
        // PAGINACIÓN
        // -----------------------------------------------------

        model.addAttribute(
                "paginaActual",
                pagina
        );

        model.addAttribute(
                "totalPaginas",
                totalPaginas
        );

        model.addAttribute(
                "desdeMovimiento",
                desde
        );

        model.addAttribute(
                "hastaMovimiento",
                hasta
        );

        // -----------------------------------------------------
        // ORIGEN DE LOS MOVIMIENTOS
        // -----------------------------------------------------

        MovimientoService.OrigenesMovimientos origenes =
                movimientoService.obtenerOrigenes(
                        paginaMovimientos
                );

        model.addAttribute(
                "serialesSonoco",
                origenes.getSerialesSonoco()
        );

        model.addAttribute(
                "serialesExternos",
                origenes.getSerialesExternos()
        );

        return "movimientos";
    }

    // =========================================================
    // GENERAR REPORTE PDF
    // =========================================================

    @GetMapping("/reporte")
    public ResponseEntity<byte[]> generarReporte(
            @RequestParam String tipo,
            @RequestParam Long id) {

        try {

            // -------------------------------------------------
            // REPORTE SONOCO
            // -------------------------------------------------

            if ("SONOCO".equalsIgnoreCase(tipo)) {

                Equipo equipo =
                        movimientoService.obtenerEquipo(id);

                if (equipo == null) {
                    return ResponseEntity
                            .notFound()
                            .build();
                }

                MovimientoService.ResultadoBusqueda resultado =
                        MovimientoService.ResultadoBusqueda.sonoco(
                                equipo
                        );

                List<Movimiento> movimientos =
                        movimientoService.obtenerMovimientosExactos(
                                resultado
                        );

                movimientoService.ordenar(movimientos);

                byte[] pdf =
                        reportePdfService.generarReporteSonoco(
                                equipo,
                                movimientos
                        );

                String nombreArchivo =
                        "Reporte_"
                                + movimientoService.limpiarNombre(
                                        equipo.getUsuario()
                                )
                                + "_"
                                + equipo.getId()
                                + ".pdf";

                return respuestaPdf(
                        pdf,
                        nombreArchivo
                );
            }

            // -------------------------------------------------
            // REPORTE EQUIPO EXTERNO
            // -------------------------------------------------

            if ("EXTERNO".equalsIgnoreCase(tipo)) {

                EquipoExterno equipo =
                        movimientoService.obtenerEquipoExterno(id);

                if (equipo == null) {
                    return ResponseEntity
                            .notFound()
                            .build();
                }

                MovimientoService.ResultadoBusqueda resultado =
                        MovimientoService.ResultadoBusqueda.externo(
                                equipo
                        );

                List<Movimiento> movimientos =
                        movimientoService.obtenerMovimientosExactos(
                                resultado
                        );

                movimientoService.ordenar(movimientos);

                byte[] pdf =
                        reportePdfService.generarReporteExterno(
                                equipo,
                                movimientos
                        );

                String nombreArchivo =
                        "Reporte_Externo_"
                                + movimientoService.limpiarNombre(
                                        equipo.getNombrePersona()
                                )
                                + "_"
                                + equipo.getId()
                                + ".pdf";

                return respuestaPdf(
                        pdf,
                        nombreArchivo
                );
            }

            return ResponseEntity
                    .badRequest()
                    .build();

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .internalServerError()
                    .build();
        }
    }

    // =========================================================
    // RESPUESTA PDF
    // =========================================================

    private ResponseEntity<byte[]> respuestaPdf(
            byte[] pdf,
            String nombre) {

        HttpHeaders headers =
                new HttpHeaders();

        headers.setContentType(
                MediaType.APPLICATION_PDF
        );

        headers.setContentDisposition(
                ContentDisposition
                        .attachment()
                        .filename(nombre)
                        .build()
        );

        return ResponseEntity
                .ok()
                .headers(headers)
                .body(pdf);
    }

    // =========================================================
    // PREPARAR MODELO BASE
    // =========================================================

    private void prepararBase(
            Model model,
            String texto,
            boolean realizada) {

        model.addAttribute(
                "valorBuscado",
                texto
        );

        model.addAttribute(
                "busquedaRealizada",
                realizada
        );

        model.addAttribute(
                "resultados",
                new ArrayList<
                        MovimientoService.ResultadoBusqueda
                        >()
        );

        model.addAttribute(
                "resultadoSeleccionado",
                null
        );

        model.addAttribute(
                "equipoEncontrado",
                null
        );

        model.addAttribute(
                "equipoExternoEncontrado",
                null
        );

        model.addAttribute(
                "movimientos",
                new ArrayList<Movimiento>()
        );

        model.addAttribute(
                "totalMovimientos",
                0
        );

        model.addAttribute(
                "ultimoMovimiento",
                null
        );

        model.addAttribute(
                "estadoActual",
                "SIN MOVIMIENTOS"
        );

        model.addAttribute(
                "paginaActual",
                0
        );

        model.addAttribute(
                "totalPaginas",
                0
        );

        model.addAttribute(
                "desdeMovimiento",
                0
        );

        model.addAttribute(
                "hastaMovimiento",
                0
        );

        model.addAttribute(
                "serialesSonoco",
                new java.util.HashSet<String>()
        );

        model.addAttribute(
                "serialesExternos",
                new java.util.HashSet<String>()
        );
    }
}