package com.sonoco.control_equipos;

import org.apache.poi.util.IOUtils;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ControlEquiposApplication {

    public static void main(String[] args) {

        // Aumentar el límite de seguridad de Apache POI
        // para archivos Excel con registros internos grandes.
        IOUtils.setByteArrayMaxOverride(200_000_000);

        SpringApplication.run(
                ControlEquiposApplication.class,
                args
        );
    }
}