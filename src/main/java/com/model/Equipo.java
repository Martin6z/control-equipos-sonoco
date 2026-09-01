package com.sonoco.control_equipos.model;

import jakarta.persistence.*;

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

    /*
     * Autorización individual para una salida.
     *
     * Valores utilizados actualmente:
     * PENDIENTE
     * APROBADO
     */
    private String autorizacion;

    /*
     * Privilegio permanente de salida.
     *
     * TRUE:
     * El equipo puede salir sin necesitar una
     * autorización individual cada vez.
     *
     * FALSE:
     * El equipo necesita autorización normal
     * para poder salir.
     */
    @Column(nullable = false)
    private boolean privilegioSalida = false;

    @Column(nullable = false)
    private String estado;


    public Equipo() {
    }


    // ============================================================
    // ID
    // ============================================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }


    // ============================================================
    // CÓDIGO INTERNO
    // ============================================================

    public String getCodigoInterno() {
        return codigoInterno;
    }

    public void setCodigoInterno(String codigoInterno) {
        this.codigoInterno = codigoInterno;
    }


    // ============================================================
    // SERIAL
    // ============================================================

    public String getSerial() {
        return serial;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }


    // ============================================================
    // AF
    // ============================================================

    public String getAf() {
        return af;
    }

    public void setAf(String af) {
        this.af = af;
    }


    // ============================================================
    // DEPARTAMENTO
    // ============================================================

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }


    // ============================================================
    // USUARIO / RESPONSABLE
    // ============================================================

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }


    // ============================================================
    // AUTORIZACIÓN INDIVIDUAL
    // ============================================================

    public String getAutorizacion() {
        return autorizacion;
    }

    public void setAutorizacion(String autorizacion) {
        this.autorizacion = autorizacion;
    }


    // ============================================================
    // PRIVILEGIO PERMANENTE DE SALIDA
    // ============================================================

    public boolean isPrivilegioSalida() {
        return privilegioSalida;
    }

    public void setPrivilegioSalida(boolean privilegioSalida) {
        this.privilegioSalida = privilegioSalida;
    }


    // ============================================================
    // ESTADO
    // ============================================================

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}