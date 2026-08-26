package com.sonoco.control_equipos.service;

import com.sonoco.control_equipos.model.Equipo;
import com.sonoco.control_equipos.repository.EquipoRepository;

import org.apache.poi.openxml4j.opc.OPCPackage;
import org.apache.poi.xssf.eventusermodel.ReadOnlySharedStringsTable;
import org.apache.poi.xssf.eventusermodel.XSSFReader;
import org.apache.poi.xssf.eventusermodel.XSSFSheetXMLHandler;
import org.apache.poi.xssf.model.StylesTable;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import org.xml.sax.InputSource;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.XMLReaderFactory;

import java.io.InputStream;
import java.util.Iterator;

@Service
public class ExcelImportService {

    private final EquipoRepository equipoRepository;
        private final CodigoInternoService codigoInternoService;

    public ExcelImportService(
            EquipoRepository equipoRepository,
            CodigoInternoService codigoInternoService) {

        this.equipoRepository = equipoRepository;
        this.codigoInternoService = codigoInternoService;
    }

    public int importarEquipos(MultipartFile archivo) throws Exception {

        try (
                InputStream inputStream = archivo.getInputStream();
                OPCPackage paquete = OPCPackage.open(inputStream)
        ) {

            XSSFReader lector = new XSSFReader(paquete);

            StylesTable estilos = lector.getStylesTable();

            ReadOnlySharedStringsTable textos =
                    new ReadOnlySharedStringsTable(paquete);

            XSSFReader.SheetIterator hojas =
                    (XSSFReader.SheetIterator) lector.getSheetsData();

            while (hojas.hasNext()) {

                InputStream hojaStream = hojas.next();

                String nombreHoja = hojas.getSheetName();

                /*
                 * SOLO procesamos la hoja "Seriales".
                 *
                 * Las demás hojas/plantillas del archivo
                 * no se procesan.
                 */
                if (!"Seriales".equalsIgnoreCase(nombreHoja)) {

                    hojaStream.close();

                    continue;
                }

                ImportadorSerialesHandler handler =
                        new ImportadorSerialesHandler(
                                equipoRepository,
                                codigoInternoService
                        );

                XSSFSheetXMLHandler contenidoHoja =
                        new XSSFSheetXMLHandler(
                                estilos,
                                null,
                                textos,
                                handler,
                                new org.apache.poi.ss.usermodel.DataFormatter(),
                                false
                        );

                XMLReader lectorXML =
                        XMLReaderFactory.createXMLReader();

                lectorXML.setContentHandler(contenidoHoja);

                lectorXML.parse(
                        new InputSource(hojaStream)
                );

                hojaStream.close();

                return handler.getImportados();
            }

            throw new RuntimeException(
                    "No se encontró la hoja 'Seriales' en el archivo Excel."
            );
        }
    }

    /*
     * Procesa las filas de la hoja Seriales.
     */
    private static class ImportadorSerialesHandler
            implements XSSFSheetXMLHandler.SheetContentsHandler {

        private final EquipoRepository equipoRepository;
        private final CodigoInternoService codigoInternoService;

        private int importados = 0;

        private String serial;
        private String af;
        private String departamento;
        private String usuario;
        private String autorizacion;

        private int filaActual = -1;

        public ImportadorSerialesHandler(
                EquipoRepository equipoRepository,
                CodigoInternoService codigoInternoService) {

            this.equipoRepository = equipoRepository;
            this.codigoInternoService = codigoInternoService;
        }

        @Override
        public void startRow(int rowNum) {

            filaActual = rowNum;

            serial = "";
            af = "";
            departamento = "";
            usuario = "";
            autorizacion = "";
        }

        @Override
        public void endRow(int rowNum) {

            /*
             * La fila 0 contiene los encabezados.
             */
            if (filaActual == 0) {
                return;
            }

            /*
             * Si no existe serial, ignoramos la fila.
             */
            if (serial == null || serial.isBlank()) {
                return;
            }

            serial = serial.trim();
            af = limpiar(af);
            departamento = limpiar(departamento);
            usuario = limpiar(usuario);
            autorizacion = limpiar(autorizacion);

            /*
             * Si el equipo ya existe, lo actualizamos.
             * Si no existe, lo creamos.
             */
            Equipo equipo =
                    equipoRepository
                            .findBySerial(serial)
                            .orElseGet(Equipo::new);

            equipo.setSerial(serial);

            equipo.setAf(
                    af.isBlank() ? null : af
            );

            equipo.setDepartamento(
                    departamento.isBlank()
                            ? null
                            : departamento
            );

            equipo.setUsuario(
                    usuario.isBlank()
                            ? null
                            : usuario
            );

            equipo.setAutorizacion(
                    autorizacion.isBlank()
                            ? null
                            : autorizacion
            );

            /*
             * Los equipos importados comienzan dentro
             * de Sonoco.
             */
            if (equipo.getEstado() == null ||
                    equipo.getEstado().isBlank()) {

                equipo.setEstado("DENTRO");
            }

            equipoRepository.save(equipo);

            codigoInternoService.asegurarCodigo(equipo);
            equipoRepository.save(equipo);

            importados++;
        }

        @Override
        public void cell(
                String referencia,
                String valor,
                org.apache.poi.xssf.usermodel.XSSFComment comentario) {

            if (referencia == null) {
                return;
            }

            String columna = obtenerColumna(referencia);

            if (valor == null) {
                valor = "";
            }

            switch (columna) {

                case "A":
                    serial = valor;
                    break;

                case "B":
                    af = valor;
                    break;

                case "C":
                    departamento = valor;
                    break;

                case "D":
                    usuario = valor;
                    break;

                case "E":
                    autorizacion = valor;
                    break;

                default:
                    break;
            }
        }

        @Override
        public void headerFooter(
                String texto,
                boolean encabezado,
                String nombre) {
            // No necesitamos encabezados ni pies de página.
        }

        private String obtenerColumna(String referencia) {

            StringBuilder columna = new StringBuilder();

            for (int i = 0; i < referencia.length(); i++) {

                char caracter = referencia.charAt(i);

                if (Character.isLetter(caracter)) {
                    columna.append(caracter);
                } else {
                    break;
                }
            }

            return columna.toString();
        }

        private String limpiar(String texto) {

            if (texto == null) {
                return "";
            }

            return texto.trim();
        }

        public int getImportados() {
            return importados;
        }
    }
}