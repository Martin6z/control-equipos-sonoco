package com.sonoco.control_equipos.controller;

import com.sonoco.control_equipos.service.ExcelImportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/admin/importar")
public class ImportacionExcelController {

    private final ExcelImportService excelImportService;

    public ImportacionExcelController(
            ExcelImportService excelImportService) {

        this.excelImportService = excelImportService;
    }

    @GetMapping
    public String mostrarFormulario() {

        return "importar-excel";
    }

    @PostMapping
    public String importarExcel(
            @RequestParam("archivo") MultipartFile archivo,
            Model model) {

        try {

            if (archivo == null || archivo.isEmpty()) {

                model.addAttribute(
                        "error",
                        "Debe seleccionar un archivo Excel."
                );

                return "importar-excel";
            }

            String nombreArchivo = archivo.getOriginalFilename();

            if (nombreArchivo == null ||
                    !(
                        nombreArchivo.toLowerCase().endsWith(".xlsx") ||
                        nombreArchivo.toLowerCase().endsWith(".xls") ||
                        nombreArchivo.toLowerCase().endsWith(".xlsm")
                    )) {

                model.addAttribute(
                        "error",
                        "El archivo debe ser Excel (.xlsx, .xls o .xlsm)."
                );

                return "importar-excel";
            }

            int cantidad = excelImportService
                    .importarEquipos(archivo);

            model.addAttribute(
                    "mensaje",
                    "Importación completada correctamente. " +
                    cantidad +
                    " equipos procesados."
            );

        } catch (Exception e) {

            model.addAttribute(
                    "error",
                    "Error al importar el archivo: " +
                    e.getMessage()
            );
        }

        return "importar-excel";
    }
}