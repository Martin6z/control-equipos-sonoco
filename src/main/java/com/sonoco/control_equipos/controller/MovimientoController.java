package com.sonoco.control_equipos.controller;

import com.sonoco.control_equipos.model.Equipo;
import com.sonoco.control_equipos.model.EquipoExterno;
import com.sonoco.control_equipos.model.Movimiento;
import com.sonoco.control_equipos.repository.EquipoExternoRepository;
import com.sonoco.control_equipos.repository.EquipoRepository;
import com.sonoco.control_equipos.repository.MovimientoRepository;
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

import java.text.Normalizer;
import java.util.*;

@Controller
@RequestMapping("/admin/movimientos")
public class MovimientoController {

    private static final int MOVIMIENTOS_POR_PAGINA = 20;

    private final MovimientoRepository movimientoRepository;
    private final EquipoRepository equipoRepository;
    private final EquipoExternoRepository equipoExternoRepository;
    private final ReportePdfService reportePdfService;

    public MovimientoController(MovimientoRepository movimientoRepository,
                                EquipoRepository equipoRepository,
                                EquipoExternoRepository equipoExternoRepository,
                                ReportePdfService reportePdfService) {
        this.movimientoRepository = movimientoRepository;
        this.equipoRepository = equipoRepository;
        this.equipoExternoRepository = equipoExternoRepository;
        this.reportePdfService = reportePdfService;
    }

    @GetMapping
    public String listarMovimientos(Model model) {
        prepararBase(model, "", false);
        return "movimientos";
    }

    @GetMapping("/buscar")
    public String buscarMovimientos(
            @RequestParam(name = "valor", required = false, defaultValue = "") String valor,
            @RequestParam(name = "tipo", required = false, defaultValue = "") String tipo,
            @RequestParam(name = "id", required = false) Long id,
            @RequestParam(name = "pagina", defaultValue = "0") int pagina,
            Model model) {

        String texto = valor == null ? "" : valor.trim();
        if (pagina < 0) pagina = 0;

        if (texto.isEmpty()) {
            prepararBase(model, "", false);
            return "movimientos";
        }

        List<Resultado> resultados = buscarResultados(texto);

        // Si hay un único resultado, se abre directamente para mantener la experiencia sencilla.
        if (id == null && resultados.size() == 1) {
            Resultado unico = resultados.get(0);
            tipo = unico.tipo;
            id = unico.id;
        }

        // Sin selección: mostrar todos los resultados y NO mezclar historiales.
        if (id == null || tipo.isBlank()) {
            prepararBase(model, texto, true);
            model.addAttribute("resultados", resultados);
            return "movimientos";
        }

        Resultado seleccionado = encontrarResultado(resultados, tipo, id);
        if (seleccionado == null) {
            prepararBase(model, texto, true);
            model.addAttribute("resultados", resultados);
            return "movimientos";
        }

        List<Movimiento> todos = obtenerMovimientosExactos(seleccionado);
        ordenar(todos);

        int total = todos.size();
        int totalPaginas = (int) Math.ceil((double) total / MOVIMIENTOS_POR_PAGINA);
        if (totalPaginas > 0 && pagina >= totalPaginas) pagina = totalPaginas - 1;

        int inicio = pagina * MOVIMIENTOS_POR_PAGINA;
        int fin = Math.min(inicio + MOVIMIENTOS_POR_PAGINA, total);
        List<Movimiento> paginaMovimientos = inicio < fin
                ? new ArrayList<>(todos.subList(inicio, fin))
                : new ArrayList<>();

        model.addAttribute("valorBuscado", texto);
        model.addAttribute("busquedaRealizada", true);
        model.addAttribute("resultados", resultados);
        model.addAttribute("resultadoSeleccionado", seleccionado);
        model.addAttribute("equipoEncontrado", seleccionado.tipo.equals("SONOCO") ? seleccionado.equipo : null);
        model.addAttribute("equipoExternoEncontrado", seleccionado.tipo.equals("EXTERNO") ? seleccionado.externo : null);
        model.addAttribute("movimientos", paginaMovimientos);
        model.addAttribute("totalMovimientos", total);
        model.addAttribute("ultimoMovimiento", todos.isEmpty() ? null : todos.get(0));
        model.addAttribute("estadoActual", obtenerEstadoActual(todos.isEmpty() ? null : todos.get(0)));
        model.addAttribute("paginaActual", pagina);
        model.addAttribute("totalPaginas", totalPaginas);
        model.addAttribute("desdeMovimiento", total == 0 ? 0 : inicio + 1);
        model.addAttribute("hastaMovimiento", fin);
        prepararOrigenesPagina(paginaMovimientos, model);
        return "movimientos";
    }

    private List<Resultado> buscarResultados(String texto) {
        String q = normalizar(texto);
        List<Resultado> resultados = new ArrayList<>();

        for (Equipo equipo : equipoRepository.findAll()) {
            if (coincide(q, equipo.getUsuario(), equipo.getCodigoInterno(), equipo.getSerial(), equipo.getAf(), equipo.getDepartamento())) {
                resultados.add(Resultado.sonoco(equipo));
            }
        }

        for (EquipoExterno externo : equipoExternoRepository.findAll()) {
            if (coincide(q, externo.getNombrePersona(), externo.getDocumento(), externo.getEmpresa(),
                    externo.getTipoEquipo(), externo.getMarca(), externo.getModelo(), externo.getCodigoInterno(), externo.getSerial(), externo.getDescripcion())) {
                resultados.add(Resultado.externo(externo));
            }
        }

        return resultados;
    }

    private Resultado encontrarResultado(List<Resultado> resultados, String tipo, Long id) {
        for (Resultado r : resultados) {
            if (r.tipo.equalsIgnoreCase(tipo) && r.id.equals(id)) return r;
        }
        return null;
    }

    private List<Movimiento> obtenerMovimientosExactos(Resultado resultado) {
        if (resultado.tipo.equals("SONOCO")) {
            List<Movimiento> vinculados = movimientoRepository.findByEquipoIdOrderByFechaHoraDesc(resultado.id);
            if (!vinculados.isEmpty()) return new ArrayList<>(vinculados);

            // Compatibilidad con movimientos Sonoco antiguos sin equipoId.
            if (resultado.equipo != null && resultado.equipo.getSerial() != null) {
                return movimientosLegacySonoco(resultado.equipo.getSerial());
            }
            return new ArrayList<>();
        }

        List<Movimiento> vinculados = movimientoRepository.findByEquipoExternoIdOrderByFechaHoraDesc(resultado.id);
        if (!vinculados.isEmpty()) return new ArrayList<>(vinculados);

        // Compatibilidad segura con históricos externos: solo usamos serial si identifica un único registro.
        EquipoExterno e = resultado.externo;
        if (e != null && e.getSerial() != null && !e.getSerial().trim().isEmpty()) {
            List<EquipoExterno> mismosSerial = equipoExternoRepository.findBySerial(e.getSerial().trim());
            if (mismosSerial.size() == 1) return movimientosLegacySerial(e.getSerial().trim());
        }

        // Si el nombre identifica un único equipo externo, también podemos recuperar históricos.
        if (e != null && e.getNombrePersona() != null && !e.getNombrePersona().trim().isEmpty()) {
            long cantidad = equipoExternoRepository.findByNombrePersonaContainingIgnoreCase(e.getNombrePersona().trim()).size();
            if (cantidad == 1) {
                return new ArrayList<>(movimientoRepository.findByNombrePersonaExternaIgnoreCaseOrderByFechaHoraDesc(e.getNombrePersona().trim()));
            }
        }

        return new ArrayList<>();
    }

    private List<Movimiento> movimientosLegacySonoco(String serial) {
        List<Movimiento> resultado = new ArrayList<>();
        for (Movimiento m : movimientoRepository.findBySerialOrderByFechaHoraDesc(serial)) {
            if (m.getEquipoId() == null && m.getEquipoExternoId() == null) resultado.add(m);
        }
        return resultado;
    }

    private List<Movimiento> movimientosLegacySerial(String serial) {
        List<Movimiento> resultado = new ArrayList<>();
        for (Movimiento m : movimientoRepository.findBySerialOrderByFechaHoraDesc(serial)) {
            if (m.getEquipoId() == null && m.getEquipoExternoId() == null) resultado.add(m);
        }
        return resultado;
    }

    @GetMapping("/reporte")
    public ResponseEntity<byte[]> generarReporte(
            @RequestParam String tipo,
            @RequestParam Long id) {
        try {
            if ("SONOCO".equalsIgnoreCase(tipo)) {
                Optional<Equipo> opt = equipoRepository.findById(id);
                if (opt.isEmpty()) return ResponseEntity.notFound().build();

                Equipo equipo = opt.get();
                List<Movimiento> movimientos = obtenerMovimientosExactos(Resultado.sonoco(equipo));
                ordenar(movimientos);
                byte[] pdf = reportePdfService.generarReporteSonoco(equipo, movimientos);
                return respuestaPdf(pdf, "Reporte_" + limpiarNombre(equipo.getUsuario()) + "_" + equipo.getId() + ".pdf");
            }

            if ("EXTERNO".equalsIgnoreCase(tipo)) {
                Optional<EquipoExterno> opt = equipoExternoRepository.findById(id);
                if (opt.isEmpty()) return ResponseEntity.notFound().build();

                EquipoExterno equipo = opt.get();
                List<Movimiento> movimientos = obtenerMovimientosExactos(Resultado.externo(equipo));
                ordenar(movimientos);
                byte[] pdf = reportePdfService.generarReporteExterno(equipo, movimientos);
                return respuestaPdf(pdf, "Reporte_Externo_" + limpiarNombre(equipo.getNombrePersona()) + "_" + equipo.getId() + ".pdf");
            }

            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    private ResponseEntity<byte[]> respuestaPdf(byte[] pdf, String nombre) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment().filename(nombre).build());
        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    private void prepararBase(Model model, String texto, boolean realizada) {
        model.addAttribute("valorBuscado", texto);
        model.addAttribute("busquedaRealizada", realizada);
        model.addAttribute("resultados", new ArrayList<Resultado>());
        model.addAttribute("resultadoSeleccionado", null);
        model.addAttribute("equipoEncontrado", null);
        model.addAttribute("equipoExternoEncontrado", null);
        model.addAttribute("movimientos", new ArrayList<Movimiento>());
        model.addAttribute("totalMovimientos", 0);
        model.addAttribute("ultimoMovimiento", null);
        model.addAttribute("estadoActual", "SIN MOVIMIENTOS");
        model.addAttribute("paginaActual", 0);
        model.addAttribute("totalPaginas", 0);
        model.addAttribute("desdeMovimiento", 0);
        model.addAttribute("hastaMovimiento", 0);
    }

    private boolean coincide(String q, String... campos) {
        for (String campo : campos) {
            if (normalizar(campo).contains(q)) return true;
        }
        return false;
    }

    private String normalizar(String texto) {
        if (texto == null) return "";
        String limpio = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD);
        return limpio.replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    private void ordenar(List<Movimiento> movimientos) {
        movimientos.sort(Comparator.comparing(Movimiento::getFechaHora,
                Comparator.nullsLast(Comparator.reverseOrder())));
    }

    private String obtenerEstadoActual(Movimiento ultimo) {
        if (ultimo == null) return "SIN MOVIMIENTOS";
        if ("SALIDA".equalsIgnoreCase(ultimo.getTipo())) return "FUERA";
        if ("ENTRADA".equalsIgnoreCase(ultimo.getTipo()) || "INGRESO".equalsIgnoreCase(ultimo.getTipo())) return "DENTRO";
        return ultimo.getTipo();
    }

    private void prepararOrigenesPagina(List<Movimiento> movimientos, Model model) {
        Set<String> serialesSonoco = new HashSet<>();
        Set<String> serialesExternos = new HashSet<>();
        for (Movimiento m : movimientos) {
            if (m.getEquipoId() != null) serialesSonoco.add(m.getSerial());
            if (m.getEquipoExternoId() != null) serialesExternos.add(m.getSerial());
        }
        model.addAttribute("serialesSonoco", serialesSonoco);
        model.addAttribute("serialesExternos", serialesExternos);
    }

    private String limpiarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) return "Equipo";
        return nombre.trim().replaceAll("[^a-zA-Z0-9áéíóúÁÉÍÓÚñÑ _-]", "").replaceAll("\\s+", "_");
    }

    public static class Resultado {
        private final String tipo;
        private final Long id;
        private final Equipo equipo;
        private final EquipoExterno externo;

        private Resultado(String tipo, Long id, Equipo equipo, EquipoExterno externo) {
            this.tipo = tipo; this.id = id; this.equipo = equipo; this.externo = externo;
        }
        public static Resultado sonoco(Equipo e) { return new Resultado("SONOCO", e.getId(), e, null); }
        public static Resultado externo(EquipoExterno e) { return new Resultado("EXTERNO", e.getId(), null, e); }
        public String getTipo() { return tipo; }
        public Long getId() { return id; }
        public Equipo getEquipo() { return equipo; }
        public EquipoExterno getExterno() { return externo; }
        public String getNombre() { return equipo != null ? equipo.getUsuario() : externo.getNombrePersona(); }
        public String getEmpresa() { return externo != null ? externo.getEmpresa() : "SONOCO"; }
        public String getSerial() { return equipo != null ? equipo.getSerial() : externo.getSerial(); }
        public String getCodigoInterno() { return equipo != null ? equipo.getCodigoInterno() : externo.getCodigoInterno(); }
        public String getDescripcion() { return equipo != null ? "Equipo Sonoco" : externo.getTipoEquipo() + " | " + externo.getMarca() + " " + externo.getModelo(); }
    }
}
