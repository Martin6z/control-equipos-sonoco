package com.sonoco.control_equipos.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "equipos")
public class Equipo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String serial;

    @Column(unique = true, length = 30)
    private String codigoInterno;

    @Column(unique = true)
    private String af;

    private String departamento;

    private String usuario;

    private String autorizacion;

    @Column(nullable = false)
    private boolean privilegioSalida = false;

    @Column(nullable = false)
    private String estado;

    /*
     * Fecha de la última modificación importante del equipo.
     *
     * Puede ser NULL para los equipos que ya existían
     * antes de incorporar este campo al sistema.
     */
    @Column
    private LocalDateTime fechaActualizacion;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public Equipo() {
    }

    // =========================================================
    // GETTERS Y SETTERS
    // =========================================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSerial() {
        return serial;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

    public String getCodigoInterno() {
        return codigoInterno;
    }

    public void setCodigoInterno(String codigoInterno) {
        this.codigoInterno = codigoInterno;
    }

    public String getAf() {
        return af;
    }

    public void setAf(String af) {
        this.af = af;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getAutorizacion() {
        return autorizacion;
    }

    public void setAutorizacion(String autorizacion) {
        this.autorizacion = autorizacion;
    }

    public boolean isPrivilegioSalida() {
        return privilegioSalida;
    }

    public void setPrivilegioSalida(boolean privilegioSalida) {
        this.privilegioSalida = privilegioSalida;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
}