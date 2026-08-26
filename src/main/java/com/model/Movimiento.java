package com.sonoco.control_equipos.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimientos")
public class Movimiento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column private Long equipoId;
    @Column private Long equipoExternoId;

    @Column(nullable = false) private String serial;
    @Column private String nombrePersonaExterna;
    @Column(nullable = false) private String tipo;
    @Column(nullable = false) private String usuarioPorteria;
    @Column(nullable = false) private LocalDateTime fechaHora;

    public Movimiento() {}

    public Movimiento(String serial, String tipo, String usuarioPorteria, LocalDateTime fechaHora) {
        this.serial = serial; this.tipo = tipo; this.usuarioPorteria = usuarioPorteria; this.fechaHora = fechaHora;
    }

    public Movimiento(String serial, String nombrePersonaExterna, String tipo, String usuarioPorteria, LocalDateTime fechaHora) {
        this.serial = serial; this.nombrePersonaExterna = nombrePersonaExterna; this.tipo = tipo; this.usuarioPorteria = usuarioPorteria; this.fechaHora = fechaHora;
    }

    public Movimiento(Long equipoId, String serial, String tipo, String usuarioPorteria, LocalDateTime fechaHora) {
        this.equipoId = equipoId; this.serial = serial; this.tipo = tipo; this.usuarioPorteria = usuarioPorteria; this.fechaHora = fechaHora;
    }

    public Movimiento(Long equipoExternoId, String serial, String nombrePersonaExterna, String tipo, String usuarioPorteria, LocalDateTime fechaHora) {
        this.equipoExternoId = equipoExternoId; this.serial = serial; this.nombrePersonaExterna = nombrePersonaExterna; this.tipo = tipo; this.usuarioPorteria = usuarioPorteria; this.fechaHora = fechaHora;
    }

    public Long getId() { return id; }
    public Long getEquipoId() { return equipoId; }
    public void setEquipoId(Long equipoId) { this.equipoId = equipoId; }
    public Long getEquipoExternoId() { return equipoExternoId; }
    public void setEquipoExternoId(Long equipoExternoId) { this.equipoExternoId = equipoExternoId; }
    public String getSerial() { return serial; }
    public void setSerial(String serial) { this.serial = serial; }
    public String getNombrePersonaExterna() { return nombrePersonaExterna; }
    public void setNombrePersonaExterna(String nombrePersonaExterna) { this.nombrePersonaExterna = nombrePersonaExterna; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getUsuarioPorteria() { return usuarioPorteria; }
    public void setUsuarioPorteria(String usuarioPorteria) { this.usuarioPorteria = usuarioPorteria; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
}
