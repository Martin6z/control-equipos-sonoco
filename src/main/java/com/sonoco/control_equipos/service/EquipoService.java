package com.sonoco.control_equipos.service;

import com.sonoco.control_equipos.model.Equipo;
import com.sonoco.control_equipos.model.Movimiento;
import com.sonoco.control_equipos.repository.EquipoRepository;
import com.sonoco.control_equipos.repository.MovimientoRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class EquipoService {

    private final EquipoRepository equipoRepository;
    private final MovimientoRepository movimientoRepository;
    private final CodigoInternoService codigoInternoService;

    public EquipoService(
            EquipoRepository equipoRepository,
            MovimientoRepository movimientoRepository,
            CodigoInternoService codigoInternoService) {

        this.equipoRepository = equipoRepository;
        this.movimientoRepository = movimientoRepository;
        this.codigoInternoService = codigoInternoService;
    }

    // ============================================================
    // OBTENER EQUIPO
    // ============================================================

    public Equipo obtenerPorId(Long id) {

        return equipoRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Equipo no encontrado: " + id
                        )
                );
    }

    // ============================================================
    // GUARDAR EQUIPO
    // ============================================================

    @Transactional
    public Equipo guardarEquipo(Equipo equipo) {

        if (equipo.getEstado() == null ||
                equipo.getEstado().isBlank()) {

            equipo.setEstado("DENTRO");
        }

        if (equipo.getAutorizacion() == null ||
                equipo.getAutorizacion().isBlank()) {

            equipo.setAutorizacion("PENDIENTE");
        }

        equipo.setFechaActualizacion(LocalDateTime.now());

        equipo = equipoRepository.save(equipo);

        codigoInternoService.asegurarCodigo(equipo);

        return equipoRepository.save(equipo);
    }

    // ============================================================
    // APROBAR SALIDA INDIVIDUAL
    // ============================================================

    @Transactional
    public void aprobarSalida(Long id) {

        Equipo equipo = obtenerPorId(id);

        if ("DENTRO".equalsIgnoreCase(equipo.getEstado())) {

            equipo.setAutorizacion("APROBADO");
            equipo.setFechaActualizacion(LocalDateTime.now());

            equipoRepository.save(equipo);
        }
    }

    // ============================================================
    // REVOCAR AUTORIZACIÓN INDIVIDUAL
    // ============================================================

    @Transactional
    public void revocarAutorizacion(Long id) {

        Equipo equipo = obtenerPorId(id);

        equipo.setAutorizacion("PENDIENTE");
        equipo.setFechaActualizacion(LocalDateTime.now());

        equipoRepository.save(equipo);
    }

    // ============================================================
    // CONCEDER PRIVILEGIO PERMANENTE
    // ============================================================

    @Transactional
    public void concederPrivilegio(Long id) {

        Equipo equipo = obtenerPorId(id);

        equipo.setPrivilegioSalida(true);
        equipo.setFechaActualizacion(LocalDateTime.now());

        equipoRepository.save(equipo);
    }

    // ============================================================
    // REVOCAR PRIVILEGIO PERMANENTE
    // ============================================================

    @Transactional
    public void revocarPrivilegio(Long id) {

        Equipo equipo = obtenerPorId(id);

        equipo.setPrivilegioSalida(false);
        equipo.setFechaActualizacion(LocalDateTime.now());

        equipoRepository.save(equipo);
    }

    // ============================================================
    // ELIMINAR EQUIPO
    // ============================================================

    @Transactional
    public void eliminarEquipo(Long id) {

        equipoRepository.deleteById(id);
    }

    // ============================================================
    // BUSCAR DESDE PORTERÍA
    // ============================================================

    public Equipo buscarPorSerialOCodigo(String valor) {

        String codigoBuscado =
                valor == null ? "" : valor.trim();

        if (codigoBuscado.isEmpty()) {
            return null;
        }

        return equipoRepository
                .findBySerial(codigoBuscado)
                .orElseGet(() ->
                        equipoRepository
                                .findByCodigoInterno(codigoBuscado)
                                .orElse(null)
                );
    }

    // ============================================================
    // REGISTRAR SALIDA
    // ============================================================

    @Transactional
    public ResultadoMovimiento registrarSalida(
            Long id,
            Authentication authentication) {

        Equipo equipo = obtenerPorId(id);

        // --------------------------------------------------------
        // VERIFICAR QUE EL EQUIPO ESTÉ DENTRO
        // --------------------------------------------------------

        if (!"DENTRO".equalsIgnoreCase(equipo.getEstado())) {

            return ResultadoMovimiento.error(
                    equipo,
                    "El equipo ya se encuentra FUERA."
            );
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
        // VERIFICAR PRIVILEGIO PERMANENTE
        // --------------------------------------------------------

        boolean tienePrivilegio =
                equipo.isPrivilegioSalida();

        // --------------------------------------------------------
        // VALIDAR PERMISO DE SALIDA
        // --------------------------------------------------------

        if (!tieneAutorizacion && !tienePrivilegio) {

            return ResultadoMovimiento.error(
                    equipo,
                    "SALIDA BLOQUEADA: el equipo no tiene autorización aprobada ni privilegio de salida."
            );
        }

        // --------------------------------------------------------
        // REGISTRAR SALIDA
        // --------------------------------------------------------

        equipo.setEstado("FUERA");

        /*
         * La autorización individual se consume
         * después de realizar la salida.
         *
         * El privilegio permanente NO se modifica.
         */
        equipo.setAutorizacion("PENDIENTE");

        equipo.setFechaActualizacion(LocalDateTime.now());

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

        String mensaje;

        if (tienePrivilegio && !tieneAutorizacion) {

            mensaje =
                    "Salida registrada correctamente. " +
                    "El equipo tiene privilegio de salida permanente.";

        } else {

            mensaje =
                    "Salida registrada correctamente.";
        }

        return ResultadoMovimiento.exito(
                equipo,
                mensaje
        );
    }

    // ============================================================
    // REGISTRAR ENTRADA
    // ============================================================

    @Transactional
    public ResultadoMovimiento registrarEntrada(
            Long id,
            Authentication authentication) {

        Equipo equipo = obtenerPorId(id);

        // --------------------------------------------------------
        // VERIFICAR QUE EL EQUIPO ESTÉ FUERA
        // --------------------------------------------------------

        if (!"FUERA".equalsIgnoreCase(equipo.getEstado())) {

            return ResultadoMovimiento.error(
                    equipo,
                    "El equipo ya se encuentra DENTRO."
            );
        }

        // --------------------------------------------------------
        // REGISTRAR ENTRADA
        // --------------------------------------------------------

        equipo.setEstado("DENTRO");
        equipo.setFechaActualizacion(LocalDateTime.now());

        equipoRepository.save(equipo);

        // --------------------------------------------------------
        // REGISTRAR MOVIMIENTO
        // --------------------------------------------------------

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

        return ResultadoMovimiento.exito(
                equipo,
                "Entrada registrada correctamente."
        );
    }

    // ============================================================
    // RESULTADO DE UNA OPERACIÓN DE MOVIMIENTO
    // ============================================================

    public static class ResultadoMovimiento {

        private final Equipo equipo;
        private final String mensaje;
        private final boolean exito;

        private ResultadoMovimiento(
                Equipo equipo,
                String mensaje,
                boolean exito) {

            this.equipo = equipo;
            this.mensaje = mensaje;
            this.exito = exito;
        }

        public static ResultadoMovimiento exito(
                Equipo equipo,
                String mensaje) {

            return new ResultadoMovimiento(
                    equipo,
                    mensaje,
                    true
            );
        }

        public static ResultadoMovimiento error(
                Equipo equipo,
                String mensaje) {

            return new ResultadoMovimiento(
                    equipo,
                    mensaje,
                    false
            );
        }

        public Equipo getEquipo() {
            return equipo;
        }

        public String getMensaje() {
            return mensaje;
        }

        public boolean isExito() {
            return exito;
        }
    }
}