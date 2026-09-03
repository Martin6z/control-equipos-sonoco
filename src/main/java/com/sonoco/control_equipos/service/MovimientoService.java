package com.sonoco.control_equipos.service;

import com.sonoco.control_equipos.model.Equipo;
import com.sonoco.control_equipos.model.EquipoExterno;
import com.sonoco.control_equipos.model.Movimiento;
import com.sonoco.control_equipos.repository.EquipoExternoRepository;
import com.sonoco.control_equipos.repository.EquipoRepository;
import com.sonoco.control_equipos.repository.MovimientoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class MovimientoService {

    private static final int MOVIMIENTOS_POR_PAGINA = 20;

    private final MovimientoRepository movimientoRepository;
    private final EquipoRepository equipoRepository;
    private final EquipoExternoRepository equipoExternoRepository;

    public MovimientoService(
            MovimientoRepository movimientoRepository,
            EquipoRepository equipoRepository,
            EquipoExternoRepository equipoExternoRepository) {

        this.movimientoRepository = movimientoRepository;
        this.equipoRepository = equipoRepository;
        this.equipoExternoRepository = equipoExternoRepository;
    }

    // ============================================================
    // CONSTANTE DE PAGINACIÓN
    // ============================================================

    public int getMovimientosPorPagina() {
        return MOVIMIENTOS_POR_PAGINA;
    }

    // ============================================================
    // OBTENER EQUIPO SONOCO
    // ============================================================

    public Equipo obtenerEquipo(Long id) {

        if (id == null) {
            return null;
        }

        return equipoRepository.findById(id).orElse(null);
    }

    // ============================================================
    // OBTENER EQUIPO EXTERNO
    // ============================================================

    public EquipoExterno obtenerEquipoExterno(Long id) {

        if (id == null) {
            return null;
        }

        return equipoExternoRepository.findById(id).orElse(null);
    }

    // ============================================================
    // BUSCAR RESULTADOS
    // ============================================================

    public List<ResultadoBusqueda> buscarResultados(String texto) {

        String q = normalizar(texto);

        List<ResultadoBusqueda> resultados = new ArrayList<>();

        if (q.isEmpty()) {
            return resultados;
        }

        // --------------------------------------------------------
        // EQUIPOS SONOCO
        // --------------------------------------------------------

        for (Equipo equipo : equipoRepository.findAll()) {

            if (coincide(
                    q,
                    equipo.getUsuario(),
                    equipo.getCodigoInterno(),
                    equipo.getSerial(),
                    equipo.getAf(),
                    equipo.getDepartamento())) {

                resultados.add(
                        ResultadoBusqueda.sonoco(equipo)
                );
            }
        }

        // --------------------------------------------------------
        // EQUIPOS EXTERNOS
        // --------------------------------------------------------

        for (EquipoExterno externo : equipoExternoRepository.findAll()) {

            if (coincide(
                    q,
                    externo.getNombrePersona(),
                    externo.getDocumento(),
                    externo.getEmpresa(),
                    externo.getTipoEquipo(),
                    externo.getMarca(),
                    externo.getModelo(),
                    externo.getCodigoInterno(),
                    externo.getSerial(),
                    externo.getDescripcion())) {

                resultados.add(
                        ResultadoBusqueda.externo(externo)
                );
            }
        }

        return resultados;
    }

    // ============================================================
    // ENCONTRAR RESULTADO EXACTO
    // ============================================================

    public ResultadoBusqueda encontrarResultado(
            List<ResultadoBusqueda> resultados,
            String tipo,
            Long id) {

        if (resultados == null ||
                tipo == null ||
                id == null) {

            return null;
        }

        for (ResultadoBusqueda resultado : resultados) {

            if (resultado.getTipo().equalsIgnoreCase(tipo)
                    && resultado.getId().equals(id)) {

                return resultado;
            }
        }

        return null;
    }

    // ============================================================
    // OBTENER MOVIMIENTOS EXACTOS
    // ============================================================

    public List<Movimiento> obtenerMovimientosExactos(
            ResultadoBusqueda resultado) {

        if (resultado == null) {
            return new ArrayList<>();
        }

        // --------------------------------------------------------
        // EQUIPO SONOCO
        // --------------------------------------------------------

        if ("SONOCO".equalsIgnoreCase(resultado.getTipo())) {

            List<Movimiento> vinculados =
                    movimientoRepository
                            .findByEquipoIdOrderByFechaHoraDesc(
                                    resultado.getId()
                            );

            if (!vinculados.isEmpty()) {
                return new ArrayList<>(vinculados);
            }

            /*
             * Compatibilidad con movimientos Sonoco antiguos
             * que todavía no tienen equipoId.
             */
            if (resultado.getEquipo() != null
                    && resultado.getEquipo().getSerial() != null
                    && !resultado.getEquipo().getSerial()
                    .trim()
                    .isEmpty()) {

                return movimientosLegacySonoco(
                        resultado.getEquipo().getSerial()
                );
            }

            return new ArrayList<>();
        }

        // --------------------------------------------------------
        // EQUIPO EXTERNO
        // --------------------------------------------------------

        List<Movimiento> vinculados =
                movimientoRepository
                        .findByEquipoExternoIdOrderByFechaHoraDesc(
                                resultado.getId()
                        );

        if (!vinculados.isEmpty()) {
            return new ArrayList<>(vinculados);
        }

        EquipoExterno externo =
                resultado.getExterno();

        /*
         * Compatibilidad segura con históricos externos:
         * solamente utilizamos serial cuando identifica
         * un único equipo externo.
         */
        if (externo != null
                && externo.getSerial() != null
                && !externo.getSerial().trim().isEmpty()) {

            String serial =
                    externo.getSerial().trim();

            List<EquipoExterno> mismosSerial =
                    equipoExternoRepository.findBySerial(serial);

            if (mismosSerial.size() == 1) {

                return movimientosLegacySerial(serial);
            }
        }

        /*
         * Si el nombre identifica un único equipo externo,
         * también recuperamos los movimientos históricos.
         */
        if (externo != null
                && externo.getNombrePersona() != null
                && !externo.getNombrePersona().trim().isEmpty()) {

            String nombre =
                    externo.getNombrePersona().trim();

            long cantidad =
                    equipoExternoRepository
                            .findByNombrePersonaContainingIgnoreCase(
                                    nombre
                            )
                            .size();

            if (cantidad == 1) {

                return new ArrayList<>(
                        movimientoRepository
                                .findByNombrePersonaExternaIgnoreCaseOrderByFechaHoraDesc(
                                        nombre
                                )
                );
            }
        }

        return new ArrayList<>();
    }

    // ============================================================
    // MOVIMIENTOS LEGACY SONOCO
    // ============================================================

    private List<Movimiento> movimientosLegacySonoco(
            String serial) {

        List<Movimiento> resultado =
                new ArrayList<>();

        for (Movimiento movimiento :
                movimientoRepository
                        .findBySerialOrderByFechaHoraDesc(serial)) {

            if (movimiento.getEquipoId() == null
                    && movimiento.getEquipoExternoId() == null) {

                resultado.add(movimiento);
            }
        }

        return resultado;
    }

    // ============================================================
    // MOVIMIENTOS LEGACY POR SERIAL
    // ============================================================

    private List<Movimiento> movimientosLegacySerial(
            String serial) {

        List<Movimiento> resultado =
                new ArrayList<>();

        for (Movimiento movimiento :
                movimientoRepository
                        .findBySerialOrderByFechaHoraDesc(serial)) {

            if (movimiento.getEquipoId() == null
                    && movimiento.getEquipoExternoId() == null) {

                resultado.add(movimiento);
            }
        }

        return resultado;
    }

    // ============================================================
    // ORDENAR MOVIMIENTOS
    // ============================================================

    public void ordenar(List<Movimiento> movimientos) {

        if (movimientos == null || movimientos.isEmpty()) {
            return;
        }

        movimientos.sort((movimientoA, movimientoB) -> {

            LocalDateTime fechaA =
                    movimientoA.getFechaHora();

            LocalDateTime fechaB =
                    movimientoB.getFechaHora();

            if (fechaA == null && fechaB == null) {
                return 0;
            }

            if (fechaA == null) {
                return 1;
            }

            if (fechaB == null) {
                return -1;
            }

            return fechaB.compareTo(fechaA);
        });
    }

    // ============================================================
    // PAGINAR MOVIMIENTOS
    // ============================================================

    public ResultadoPaginacion paginar(
            List<Movimiento> movimientos,
            int pagina) {

        if (movimientos == null) {
            movimientos = new ArrayList<>();
        }

        if (pagina < 0) {
            pagina = 0;
        }

        int total =
                movimientos.size();

        int totalPaginas =
                (int) Math.ceil(
                        (double) total
                                / MOVIMIENTOS_POR_PAGINA
                );

        if (totalPaginas > 0
                && pagina >= totalPaginas) {

            pagina = totalPaginas - 1;
        }

        int inicio =
                pagina * MOVIMIENTOS_POR_PAGINA;

        int fin =
                Math.min(
                        inicio + MOVIMIENTOS_POR_PAGINA,
                        total
                );

        List<Movimiento> paginaMovimientos =
                inicio < fin
                        ? new ArrayList<>(
                                movimientos.subList(
                                        inicio,
                                        fin
                                )
                        )
                        : new ArrayList<>();

        return new ResultadoPaginacion(
                paginaMovimientos,
                total,
                pagina,
                totalPaginas,
                total == 0 ? 0 : inicio + 1,
                fin
        );
    }

    // ============================================================
    // OBTENER ESTADO ACTUAL
    // ============================================================

    public String obtenerEstadoActual(
            Movimiento ultimoMovimiento) {

        if (ultimoMovimiento == null) {
            return "SIN MOVIMIENTOS";
        }

        if ("SALIDA".equalsIgnoreCase(
                ultimoMovimiento.getTipo())) {

            return "FUERA";
        }

        if ("ENTRADA".equalsIgnoreCase(
                ultimoMovimiento.getTipo())
                || "INGRESO".equalsIgnoreCase(
                ultimoMovimiento.getTipo())) {

            return "DENTRO";
        }

        return ultimoMovimiento.getTipo();
    }

    // ============================================================
    // PREPARAR ORÍGENES
    // ============================================================

    public OrigenesMovimientos obtenerOrigenes(
            List<Movimiento> movimientos) {

        Set<String> serialesSonoco =
                new HashSet<>();

        Set<String> serialesExternos =
                new HashSet<>();

        if (movimientos != null) {

            for (Movimiento movimiento :
                    movimientos) {

                if (movimiento.getEquipoId() != null
                        && movimiento.getSerial() != null) {

                    serialesSonoco.add(
                            movimiento.getSerial()
                    );
                }

                if (movimiento.getEquipoExternoId() != null
                        && movimiento.getSerial() != null) {

                    serialesExternos.add(
                            movimiento.getSerial()
                    );
                }
            }
        }

        return new OrigenesMovimientos(
                serialesSonoco,
                serialesExternos
        );
    }

    // ============================================================
    // NORMALIZAR TEXTO
    // ============================================================

    public String normalizar(String texto) {

        if (texto == null) {
            return "";
        }

        String limpio =
                Normalizer.normalize(
                        texto.trim(),
                        Normalizer.Form.NFD
                );

        return limpio
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }

    // ============================================================
    // COMPROBAR COINCIDENCIA
    // ============================================================

    private boolean coincide(
            String consulta,
            String... campos) {

        if (consulta == null
                || consulta.isEmpty()) {

            return false;
        }

        for (String campo : campos) {

            if (normalizar(campo)
                    .contains(consulta)) {

                return true;
            }
        }

        return false;
    }

    // ============================================================
    // LIMPIAR NOMBRE PARA ARCHIVO
    // ============================================================

    public String limpiarNombre(String nombre) {

        if (nombre == null
                || nombre.trim().isEmpty()) {

            return "Equipo";
        }

        return nombre
                .trim()
                .replaceAll(
                        "[^a-zA-Z0-9áéíóúÁÉÍÓÚñÑ _-]",
                        ""
                )
                .replaceAll(
                        "\\s+",
                        "_"
                );
    }

    // ============================================================
    // RESULTADO DE BÚSQUEDA
    // ============================================================

    public static class ResultadoBusqueda {

        private final String tipo;
        private final Long id;
        private final Equipo equipo;
        private final EquipoExterno externo;

        private ResultadoBusqueda(
                String tipo,
                Long id,
                Equipo equipo,
                EquipoExterno externo) {

            this.tipo = tipo;
            this.id = id;
            this.equipo = equipo;
            this.externo = externo;
        }

        public static ResultadoBusqueda sonoco(
                Equipo equipo) {

            return new ResultadoBusqueda(
                    "SONOCO",
                    equipo.getId(),
                    equipo,
                    null
            );
        }

        public static ResultadoBusqueda externo(
                EquipoExterno externo) {

            return new ResultadoBusqueda(
                    "EXTERNO",
                    externo.getId(),
                    null,
                    externo
            );
        }

        public String getTipo() {
            return tipo;
        }

        public Long getId() {
            return id;
        }

        public Equipo getEquipo() {
            return equipo;
        }

        public EquipoExterno getExterno() {
            return externo;
        }

        public String getNombre() {

            if (equipo != null) {
                return equipo.getUsuario();
            }

            return externo != null
                    ? externo.getNombrePersona()
                    : "";
        }

        public String getEmpresa() {

            return externo != null
                    ? externo.getEmpresa()
                    : "SONOCO";
        }

        public String getSerial() {

            if (equipo != null) {
                return equipo.getSerial();
            }

            return externo != null
                    ? externo.getSerial()
                    : null;
        }

        public String getCodigoInterno() {

            if (equipo != null) {
                return equipo.getCodigoInterno();
            }

            return externo != null
                    ? externo.getCodigoInterno()
                    : null;
        }

        public String getDescripcion() {

            if (equipo != null) {
                return "Equipo Sonoco";
            }

            if (externo == null) {
                return "";
            }

            String tipoEquipo =
                    externo.getTipoEquipo() == null
                            ? ""
                            : externo.getTipoEquipo();

            String marca =
                    externo.getMarca() == null
                            ? ""
                            : externo.getMarca();

            String modelo =
                    externo.getModelo() == null
                            ? ""
                            : externo.getModelo();

            return tipoEquipo
                    + " | "
                    + marca
                    + " "
                    + modelo;
        }
    }

    // ============================================================
    // RESULTADO DE PAGINACIÓN
    // ============================================================

    public static class ResultadoPaginacion {

        private final List<Movimiento> movimientos;
        private final int total;
        private final int paginaActual;
        private final int totalPaginas;
        private final int desde;
        private final int hasta;

        public ResultadoPaginacion(
                List<Movimiento> movimientos,
                int total,
                int paginaActual,
                int totalPaginas,
                int desde,
                int hasta) {

            this.movimientos = movimientos;
            this.total = total;
            this.paginaActual = paginaActual;
            this.totalPaginas = totalPaginas;
            this.desde = desde;
            this.hasta = hasta;
        }

        public List<Movimiento> getMovimientos() {
            return movimientos;
        }

        public int getTotal() {
            return total;
        }

        public int getPaginaActual() {
            return paginaActual;
        }

        public int getTotalPaginas() {
            return totalPaginas;
        }

        public int getDesde() {
            return desde;
        }

        public int getHasta() {
            return hasta;
        }
    }

    // ============================================================
    // ORÍGENES DE MOVIMIENTOS
    // ============================================================

    public static class OrigenesMovimientos {

        private final Set<String> serialesSonoco;
        private final Set<String> serialesExternos;

        public OrigenesMovimientos(
                Set<String> serialesSonoco,
                Set<String> serialesExternos) {

            this.serialesSonoco = serialesSonoco;
            this.serialesExternos = serialesExternos;
        }

        public Set<String> getSerialesSonoco() {
            return serialesSonoco;
        }

        public Set<String> getSerialesExternos() {
            return serialesExternos;
        }
    }
}