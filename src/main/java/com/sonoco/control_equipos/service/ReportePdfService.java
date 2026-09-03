package com.sonoco.control_equipos.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

import com.sonoco.control_equipos.model.Equipo;
import com.sonoco.control_equipos.model.EquipoExterno;
import com.sonoco.control_equipos.model.Movimiento;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ReportePdfService {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");


    // ============================================================
    // GENERAR REPORTE SONOCO
    // ============================================================

    public byte[] generarReporteSonoco(
            Equipo equipo,
            List<Movimiento> movimientos) throws Exception {

        ByteArrayOutputStream salida =
                new ByteArrayOutputStream();


        Document documento =
                new Document(
                        PageSize.A4,
                        40,
                        40,
                        55,
                        45
                );


        PdfWriter writer =
                PdfWriter.getInstance(
                        documento,
                        salida
                );


        // Pie de página

        writer.setPageEvent(
                new PieDePagina()
        );


        documento.open();


        // ========================================================
        // FUENTES
        // ========================================================

        Font titulo =
                new Font(
                        Font.HELVETICA,
                        18,
                        Font.BOLD
                );


        Font subtitulo =
                new Font(
                        Font.HELVETICA,
                        11,
                        Font.NORMAL
                );


        Font encabezado =
                new Font(
                        Font.HELVETICA,
                        10,
                        Font.BOLD
                );


        Font normal =
                new Font(
                        Font.HELVETICA,
                        9,
                        Font.NORMAL
                );


        Font pequeno =
                new Font(
                        Font.HELVETICA,
                        8,
                        Font.NORMAL
                );


        // ========================================================
        // ENCABEZADO
        // ========================================================

        agregarEncabezado(
                documento,
                titulo,
                subtitulo
        );


        documento.add(
                new Paragraph(
                        "REPORTE DE TRAZABILIDAD DE EQUIPO",
                        encabezado
                )
        );


        documento.add(
                new Paragraph(
                        " "
                )
        );


        // ========================================================
        // INFORMACIÓN DEL EQUIPO
        // ========================================================

        documento.add(
                crearTituloSeccion(
                        "INFORMACIÓN DEL EQUIPO"
                )
        );


        PdfPTable informacion =
                new PdfPTable(2);

        informacion.setWidthPercentage(100);

        informacion.setWidths(
                new float[]{35, 65}
        );


        agregarCampo(
                informacion,
                "Usuario responsable",
                valor(equipo.getUsuario()),
                encabezado,
                normal
        );


        agregarCampo(
                informacion,
                "Serial",
                valor(equipo.getSerial()),
                encabezado,
                normal
        );


        agregarCampo(
                informacion,
                "Activo fijo (AF)",
                valor(equipo.getAf()),
                encabezado,
                normal
        );


        agregarCampo(
                informacion,
                "Departamento",
                valor(equipo.getDepartamento()),
                encabezado,
                normal
        );


        String estado =
                obtenerEstado(
                        movimientos
                );


        agregarCampo(
                informacion,
                "Estado actual",
                estado,
                encabezado,
                normal
        );


        documento.add(
                informacion
        );


        documento.add(
                new Paragraph(" ")
        );


        // ========================================================
        // RESUMEN
        // ========================================================

        documento.add(
                crearTituloSeccion(
                        "RESUMEN DE ACTIVIDAD"
                )
        );


        PdfPTable resumen =
                new PdfPTable(3);

        resumen.setWidthPercentage(100);

        resumen.setWidths(
                new float[]{33, 34, 33}
        );


        agregarResumen(
                resumen,
                "TOTAL DE MOVIMIENTOS",
                String.valueOf(
                        movimientos.size()
                ),
                encabezado,
                normal
        );


        Movimiento ultimo =
                movimientos.isEmpty()
                        ? null
                        : movimientos.get(0);


        String ultimoMovimiento =
                ultimo == null
                        ? "Sin movimientos"
                        : ultimo.getTipo();


        agregarResumen(
                resumen,
                "ÚLTIMA OPERACIÓN",
                ultimoMovimiento,
                encabezado,
                normal
        );


        String fechaUltimo =
                ultimo == null
                        ? "Sin movimientos"
                        : formatearFecha(
                                ultimo.getFechaHora()
                        );


        agregarResumen(
                resumen,
                "FECHA ÚLTIMO MOVIMIENTO",
                fechaUltimo,
                encabezado,
                normal
        );


        documento.add(
                resumen
        );


        documento.add(
                new Paragraph(" ")
        );


        // ========================================================
        // HISTORIAL
        // ========================================================

        documento.add(
                crearTituloSeccion(
                        "HISTORIAL COMPLETO DE MOVIMIENTOS"
                )
        );


        if (movimientos.isEmpty()) {

            Paragraph sinMovimientos =
                    new Paragraph(
                            "No existen movimientos registrados para este equipo.",
                            normal
                    );

            documento.add(
                    sinMovimientos
            );

        } else {

            PdfPTable tabla =
                    new PdfPTable(5);

            tabla.setWidthPercentage(100);

            tabla.setWidths(
                    new float[]{
                            7,
                            23,
                            18,
                            30,
                            22
                    }
            );


            agregarCeldaCabecera(
                    tabla,
                    "#",
                    encabezado
            );


            agregarCeldaCabecera(
                    tabla,
                    "Fecha",
                    encabezado
            );


            agregarCeldaCabecera(
                    tabla,
                    "Hora",
                    encabezado
            );


            agregarCeldaCabecera(
                    tabla,
                    "Movimiento",
                    encabezado
            );


            agregarCeldaCabecera(
                    tabla,
                    "Usuario de Portería",
                    encabezado
            );


            int numero = 1;


            for (Movimiento movimiento :
                    movimientos) {


                LocalDateTime fechaHora =
                        movimiento.getFechaHora();


                String fecha =
                        fechaHora == null
                                ? ""
                                : fechaHora.format(
                                        DateTimeFormatter.ofPattern(
                                                "dd/MM/yyyy"
                                        )
                                );


                String hora =
                        fechaHora == null
                                ? ""
                                : fechaHora.format(
                                        DateTimeFormatter.ofPattern(
                                                "HH:mm:ss"
                                        )
                                );


                agregarCelda(
                        tabla,
                        String.valueOf(numero),
                        pequeno
                );


                agregarCelda(
                        tabla,
                        fecha,
                        pequeno
                );


                agregarCelda(
                        tabla,
                        hora,
                        pequeno
                );


                agregarCelda(
                        tabla,
                        valor(movimiento.getTipo()),
                        pequeno
                );


                agregarCelda(
                        tabla,
                        valor(
                                movimiento
                                        .getUsuarioPorteria()
                        ),
                        pequeno
                );


                numero++;
            }


            documento.add(
                    tabla
            );
        }


        documento.add(
                new Paragraph(" ")
        );


        // ========================================================
        // TRAZABILIDAD
        // ========================================================

        documento.add(
                crearTituloSeccion(
                        "CONTROL Y TRAZABILIDAD"
                )
        );


        Paragraph textoTrazabilidad =
                new Paragraph(
                        "Este documento contiene el historial registrado "
                                + "en el Sistema de Control de Equipos de "
                                + "SONOCO para el equipo identificado "
                                + "anteriormente.",
                        normal
                );


        textoTrazabilidad.setLeading(
                14
        );


        documento.add(
                textoTrazabilidad
        );


        documento.add(
                new Paragraph(" ")
        );


        agregarCampoTexto(
                documento,
                "Fecha de generación",
                formatearFecha(
                        LocalDateTime.now()
                ),
                normal
        );


        agregarCampoTexto(
                documento,
                "Sistema",
                "Control de Entradas y Salidas de Equipos",
                normal
        );


        documento.close();


        return salida.toByteArray();
    }


    // ============================================================
    // GENERAR REPORTE EQUIPO EXTERNO
    // ============================================================

    public byte[] generarReporteExterno(
            EquipoExterno equipo,
            List<Movimiento> movimientos) throws Exception {


        ByteArrayOutputStream salida =
                new ByteArrayOutputStream();


        Document documento =
                new Document(
                        PageSize.A4,
                        40,
                        40,
                        55,
                        45
                );


        PdfWriter writer =
                PdfWriter.getInstance(
                        documento,
                        salida
                );


        writer.setPageEvent(
                new PieDePagina()
        );


        documento.open();


        Font titulo =
                new Font(
                        Font.HELVETICA,
                        18,
                        Font.BOLD
                );


        Font subtitulo =
                new Font(
                        Font.HELVETICA,
                        11
                );


        Font encabezado =
                new Font(
                        Font.HELVETICA,
                        10,
                        Font.BOLD
                );


        Font normal =
                new Font(
                        Font.HELVETICA,
                        9
                );


        Font pequeno =
                new Font(
                        Font.HELVETICA,
                        8
                );


        // ========================================================
        // ENCABEZADO
        // ========================================================

        agregarEncabezado(
                documento,
                titulo,
                subtitulo
        );


        documento.add(
                new Paragraph(
                        "REPORTE DE TRAZABILIDAD DE EQUIPO EXTERNO",
                        encabezado
                )
        );


        documento.add(
                new Paragraph(" ")
        );


        // ========================================================
        // INFORMACIÓN
        // ========================================================

        documento.add(
                crearTituloSeccion(
                        "INFORMACIÓN DEL EQUIPO"
                )
        );


        PdfPTable informacion =
                new PdfPTable(2);

        informacion.setWidthPercentage(100);

        informacion.setWidths(
                new float[]{35, 65}
        );


        agregarCampo(
                informacion,
                "Persona",
                valor(
                        equipo.getNombrePersona()
                ),
                encabezado,
                normal
        );


        agregarCampo(
                informacion,
                "Documento",
                valor(
                        equipo.getDocumento()
                ),
                encabezado,
                normal
        );


        agregarCampo(
                informacion,
                "Empresa",
                valor(
                        equipo.getEmpresa()
                ),
                encabezado,
                normal
        );


        agregarCampo(
                informacion,
                "Tipo de equipo",
                valor(
                        equipo.getTipoEquipo()
                ),
                encabezado,
                normal
        );


        agregarCampo(
                informacion,
                "Marca",
                valor(
                        equipo.getMarca()
                ),
                encabezado,
                normal
        );


        agregarCampo(
                informacion,
                "Modelo",
                valor(
                        equipo.getModelo()
                ),
                encabezado,
                normal
        );


        String serialReporte =
                obtenerSerialReporteExterno(equipo);


        agregarCampo(
                informacion,
                "Código / Serial",
                serialReporte,
                encabezado,
                normal
        );


        agregarCampo(
                informacion,
                "Estado actual",
                valor(
                        equipo.getEstado()
                ),
                encabezado,
                normal
        );


        documento.add(
                informacion
        );


        documento.add(
                new Paragraph(" ")
        );


        // ========================================================
        // RESUMEN
        // ========================================================

        documento.add(
                crearTituloSeccion(
                        "RESUMEN DE ACTIVIDAD"
                )
        );


        PdfPTable resumen =
                new PdfPTable(3);

        resumen.setWidthPercentage(100);


        agregarResumen(
                resumen,
                "TOTAL DE MOVIMIENTOS",
                String.valueOf(
                        movimientos.size()
                ),
                encabezado,
                normal
        );


        Movimiento ultimo =
                movimientos.isEmpty()
                        ? null
                        : movimientos.get(0);


        agregarResumen(
                resumen,
                "ÚLTIMA OPERACIÓN",
                ultimo == null
                        ? "Sin movimientos"
                        : valor(
                                ultimo.getTipo()
                        ),
                encabezado,
                normal
        );


        agregarResumen(
                resumen,
                "ESTADO",
                valor(
                        equipo.getEstado()
                ),
                encabezado,
                normal
        );


        documento.add(
                resumen
        );


        documento.add(
                new Paragraph(" ")
        );


        // ========================================================
        // HISTORIAL
        // ========================================================

        documento.add(
                crearTituloSeccion(
                        "HISTORIAL COMPLETO DE MOVIMIENTOS"
                )
        );


        if (movimientos.isEmpty()) {

            documento.add(
                    new Paragraph(
                            "No existen movimientos registrados para este equipo.",
                            normal
                    )
            );

        } else {

            PdfPTable tabla =
                    new PdfPTable(5);

            tabla.setWidthPercentage(100);

            tabla.setWidths(
                    new float[]{
                            7,
                            23,
                            18,
                            30,
                            22
                    }
            );


            agregarCeldaCabecera(
                    tabla,
                    "#",
                    encabezado
            );


            agregarCeldaCabecera(
                    tabla,
                    "Fecha",
                    encabezado
            );


            agregarCeldaCabecera(
                    tabla,
                    "Hora",
                    encabezado
            );


            agregarCeldaCabecera(
                    tabla,
                    "Movimiento",
                    encabezado
            );


            agregarCeldaCabecera(
                    tabla,
                    "Usuario de Portería",
                    encabezado
            );


            int numero = 1;


            for (Movimiento movimiento :
                    movimientos) {


                LocalDateTime fechaHora =
                        movimiento.getFechaHora();


                String fecha =
                        fechaHora == null
                                ? ""
                                : fechaHora.format(
                                        DateTimeFormatter.ofPattern(
                                                "dd/MM/yyyy"
                                        )
                                );


                String hora =
                        fechaHora == null
                                ? ""
                                : fechaHora.format(
                                        DateTimeFormatter.ofPattern(
                                                "HH:mm:ss"
                                        )
                                );


                agregarCelda(
                        tabla,
                        String.valueOf(numero),
                        pequeno
                );


                agregarCelda(
                        tabla,
                        fecha,
                        pequeno
                );


                agregarCelda(
                        tabla,
                        hora,
                        pequeno
                );


                agregarCelda(
                        tabla,
                        valor(
                                movimiento.getTipo()
                        ),
                        pequeno
                );


                agregarCelda(
                        tabla,
                        valor(
                                movimiento
                                        .getUsuarioPorteria()
                        ),
                        pequeno
                );


                numero++;
            }


            documento.add(
                    tabla
            );
        }


        documento.add(
                new Paragraph(" ")
        );


        // ========================================================
        // CONTROL
        // ========================================================

        documento.add(
                crearTituloSeccion(
                        "CONTROL Y TRAZABILIDAD"
                )
        );


        documento.add(
                new Paragraph(
                        "Este documento contiene el historial "
                                + "registrado en el Sistema de "
                                + "Control de Equipos de SONOCO.",
                        normal
                )
        );


        documento.add(
                new Paragraph(" ")
        );


        agregarCampoTexto(
                documento,
                "Fecha de generación",
                formatearFecha(
                        LocalDateTime.now()
                ),
                normal
        );


        agregarCampoTexto(
                documento,
                "Sistema",
                "Control de Entradas y Salidas de Equipos",
                normal
        );


        documento.close();


        return salida.toByteArray();
    }


    // ============================================================
    // ENCABEZADO
    // ============================================================

    private void agregarEncabezado(
            Document documento,
            Font titulo,
            Font subtitulo) throws Exception {


        PdfPTable encabezado =
                new PdfPTable(2);

        encabezado.setWidthPercentage(100);

        encabezado.setWidths(
                new float[]{25, 75}
        );


        // ========================================================
        // LOGO
        // ========================================================

        PdfPCell celdaLogo =
                new PdfPCell();


        celdaLogo.setBorder(
                Rectangle.NO_BORDER
        );


        try {

            ClassPathResource recurso =
                    new ClassPathResource(
                            "static/images/logo-sonoco.png"
                    );


            if (recurso.exists()) {

                InputStream inputStream =
                        recurso.getInputStream();


                byte[] bytes =
                        inputStream.readAllBytes();


                Image logo =
                        Image.getInstance(
                                bytes
                        );


                logo.scaleToFit(
                        100,
                        55
                );


                celdaLogo.addElement(
                        logo
                );


                inputStream.close();
            }

        } catch (Exception ignored) {

            celdaLogo.addElement(
                    new Paragraph(
                            "SONOCO",
                            titulo
                    )
            );
        }


        encabezado.addCell(
                celdaLogo
        );


        // ========================================================
        // TEXTO
        // ========================================================

        PdfPCell celdaTexto =
                new PdfPCell();


        celdaTexto.setBorder(
                Rectangle.NO_BORDER
        );


        Paragraph empresa =
                new Paragraph(
                        "SONOCO",
                        titulo
                );


        Paragraph sistema =
                new Paragraph(
                        "SISTEMA DE CONTROL DE EQUIPOS",
                        subtitulo
                );


        celdaTexto.addElement(
                empresa
        );


        celdaTexto.addElement(
                sistema
        );


        encabezado.addCell(
                celdaTexto
        );


        documento.add(
                encabezado
        );


        documento.add(
                new Paragraph(" ")
        );
    }


    // ============================================================
    // TÍTULO DE SECCIÓN
    // ============================================================

    private Paragraph crearTituloSeccion(
            String texto) {


        Font fuente =
                new Font(
                        Font.HELVETICA,
                        11,
                        Font.BOLD
                );


        Paragraph titulo =
                new Paragraph(
                        texto,
                        fuente
                );


        titulo.setSpacingBefore(
                5
        );


        titulo.setSpacingAfter(
                8
        );


        return titulo;
    }


    // ============================================================
    // CAMPO
    // ============================================================

    private void agregarCampo(
            PdfPTable tabla,
            String nombre,
            String valor,
            Font fuenteNombre,
            Font fuenteValor) {


        PdfPCell celdaNombre =
                new PdfPCell(
                        new Phrase(
                                nombre,
                                fuenteNombre
                        )
                );


        celdaNombre.setPadding(
                7
        );


        PdfPCell celdaValor =
                new PdfPCell(
                        new Phrase(
                                valor,
                                fuenteValor
                        )
                );


        celdaValor.setPadding(
                7
        );


        tabla.addCell(
                celdaNombre
        );


        tabla.addCell(
                celdaValor
        );
    }


    // ============================================================
    // RESUMEN
    // ============================================================

    private void agregarResumen(
            PdfPTable tabla,
            String titulo,
            String valor,
            Font fuenteTitulo,
            Font fuenteValor) {


        PdfPCell celda =
                new PdfPCell();


        celda.setPadding(
                10
        );


        Paragraph encabezado =
                new Paragraph(
                        titulo,
                        fuenteTitulo
                );


        Paragraph contenido =
                new Paragraph(
                        valor,
                        fuenteValor
                );


        celda.addElement(
                encabezado
        );


        celda.addElement(
                contenido
        );


        tabla.addCell(
                celda
        );
    }


    // ============================================================
    // CELDA CABECERA
    // ============================================================

    private void agregarCeldaCabecera(
            PdfPTable tabla,
            String texto,
            Font fuente) {


        PdfPCell celda =
                new PdfPCell(
                        new Phrase(
                                texto,
                                fuente
                        )
                );


        celda.setPadding(
                7
        );


        celda.setHorizontalAlignment(
                Element.ALIGN_CENTER
        );


        tabla.addCell(
                celda
        );
    }


    // ============================================================
    // CELDA NORMAL
    // ============================================================

    private void agregarCelda(
            PdfPTable tabla,
            String texto,
            Font fuente) {


        PdfPCell celda =
                new PdfPCell(
                        new Phrase(
                                texto,
                                fuente
                        )
                );


        celda.setPadding(
                6
        );


        tabla.addCell(
                celda
        );
    }


    // ============================================================
    // CAMPO DE TEXTO
    // ============================================================

    private void agregarCampoTexto(
            Document documento,
            String nombre,
            String valor,
            Font fuente) {


        Paragraph parrafo =
                new Paragraph();


        parrafo.add(
                new Chunk(
                        nombre + ": ",
                        new Font(
                                Font.HELVETICA,
                                9,
                                Font.BOLD
                        )
                )
        );


        parrafo.add(
                new Chunk(
                        valor,
                        fuente
                )
        );


        documento.add(
                parrafo
        );
    }


    // ============================================================
    // ESTADO
    // ============================================================

    private String obtenerEstado(
            List<Movimiento> movimientos) {


        if (movimientos == null
                || movimientos.isEmpty()) {

            return "SIN MOVIMIENTOS";
        }


        Movimiento ultimo =
                movimientos.get(0);


        if ("SALIDA".equalsIgnoreCase(
                ultimo.getTipo())) {

            return "FUERA";
        }


        if ("ENTRADA".equalsIgnoreCase(
                ultimo.getTipo())
                ||
                "INGRESO".equalsIgnoreCase(
                        ultimo.getTipo())) {

            return "DENTRO";
        }


        return valor(
                ultimo.getTipo()
        );
    }


    // ============================================================
    // SERIAL / CÓDIGO DE EQUIPO EXTERNO
    // ============================================================

    private String obtenerSerialReporteExterno(
            EquipoExterno equipo) {

        String serial = equipo.getSerial();

        if (serial != null && !serial.trim().isEmpty()) {
            return serial;
        }

        /*
         * Algunos equipos externos no tienen serial físico.
         * En ese caso intentamos utilizar el ID de la entidad
         * para generar un código interno legible, sin depender
         * directamente de getId() y así mantener compatibilidad
         * con la entidad actual.
         */
        try {

            java.lang.reflect.Method metodoId =
                    equipo.getClass().getMethod("getId");

            Object id =
                    metodoId.invoke(equipo);

            if (id != null) {

                try {
                    long numero =
                            Long.parseLong(id.toString());

                    return String.format(
                            "EXT-%06d",
                            numero
                    );

                } catch (NumberFormatException ignored) {
                    return "EXT-" + id;
                }
            }

        } catch (Exception ignored) {
            // Si no existe ID disponible, se conserva el valor seguro.
        }

        return "No registrado";
    }


    // ============================================================
    // FECHA
    // ============================================================

    private String formatearFecha(
            LocalDateTime fecha) {


        if (fecha == null) {

            return "";
        }


        return fecha.format(
                FORMATO_FECHA
        );
    }


    // ============================================================
    // VALOR SEGURO
    // ============================================================

    private String valor(
            String texto) {


        if (texto == null
                || texto.trim().isEmpty()) {

            return "No registrado";
        }


        return texto;
    }


    // ============================================================
    // PIE DE PÁGINA
    // ============================================================

    private static class PieDePagina
            extends PdfPageEventHelper {


        private final Font fuente =
                new Font(
                        Font.HELVETICA,
                        7,
                        Font.NORMAL
                );


        @Override
        public void onEndPage(
                PdfWriter writer,
                Document document) {


            PdfPTable pie =
                    new PdfPTable(2);


            try {

                pie.setWidths(
                        new float[]{70, 30}
                );

            } catch (DocumentException ignored) {
            }


            pie.setTotalWidth(
                    document.right()
                            - document.left()
            );


            PdfPCell izquierda =
                    new PdfPCell(
                            new Phrase(
                                    "SONOCO - Sistema de Control de Equipos",
                                    fuente
                            )
                    );


            izquierda.setBorder(
                    Rectangle.NO_BORDER
            );


            PdfPCell derecha =
                    new PdfPCell(
                            new Phrase(
                                    "Página "
                                            + writer.getPageNumber(),
                                    fuente
                            )
                    );


            derecha.setBorder(
                    Rectangle.NO_BORDER
            );


            derecha.setHorizontalAlignment(
                    Element.ALIGN_RIGHT
            );


            pie.addCell(
                    izquierda
            );


            pie.addCell(
                    derecha
            );


            pie.writeSelectedRows(
                    0,
                    -1,
                    document.left(),
                    document.bottom() - 10,
                    writer.getDirectContent()
            );
        }
    }
}