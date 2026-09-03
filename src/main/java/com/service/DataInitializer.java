package com.sonoco.control_equipos.service;

import com.sonoco.control_equipos.model.Usuario;
import com.sonoco.control_equipos.model.Equipo;
import com.sonoco.control_equipos.model.EquipoExterno;
import com.sonoco.control_equipos.repository.UsuarioRepository;
import com.sonoco.control_equipos.repository.EquipoRepository;
import com.sonoco.control_equipos.repository.EquipoExternoRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Value("${app.initial-admin-password:}")
    private String initialAdminPassword;

    @Value("${app.initial-porteria-password:}")
    private String initialPorteriaPassword;

    @Bean
    CommandLineRunner inicializarUsuarios(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            // Crear administrador únicamente si no existe
            if (usuarioRepository.findByUsername("admin").isEmpty()) {

                if (initialAdminPassword == null || initialAdminPassword.isBlank()) {
                    throw new IllegalStateException(
                            "No se ha configurado app.initial-admin-password."
                    );
                }

                Usuario admin = new Usuario();

                admin.setUsername("admin");
                admin.setPassword(
                        passwordEncoder.encode(initialAdminPassword)
                );
                admin.setRol("ADMIN");
                admin.setActivo(true);

                usuarioRepository.save(admin);

                System.out.println(
                        "Usuario administrador creado correctamente."
                );
            }

            // Crear usuario de portería únicamente si no existe
            if (usuarioRepository.findByUsername("porteria").isEmpty()) {

                if (initialPorteriaPassword == null || initialPorteriaPassword.isBlank()) {
                    throw new IllegalStateException(
                            "No se ha configurado app.initial-porteria-password."
                    );
                }

                Usuario porteria = new Usuario();

                porteria.setUsername("porteria");
                porteria.setPassword(
                        passwordEncoder.encode(initialPorteriaPassword)
                );
                porteria.setRol("PORTERIA");
                porteria.setActivo(true);

                usuarioRepository.save(porteria);

                System.out.println(
                        "Usuario de portería creado correctamente."
                );
            }
        };
    }

    /**
     * Completa los códigos internos de registros antiguos que todavía
     * no tenían este campo. No cambia códigos que ya existan.
     */
    @Bean
    CommandLineRunner inicializarCodigosInternos(
            EquipoRepository equipoRepository,
            EquipoExternoRepository equipoExternoRepository,
            CodigoInternoService codigoInternoService) {

        return args -> {

            for (Equipo equipo : equipoRepository.findAll()) {

                if (equipo.getCodigoInterno() == null
                        || equipo.getCodigoInterno().isBlank()) {

                    codigoInternoService.asegurarCodigo(equipo);
                    equipoRepository.save(equipo);
                }
            }

            for (EquipoExterno equipo : equipoExternoRepository.findAll()) {

                if (equipo.getCodigoInterno() == null
                        || equipo.getCodigoInterno().isBlank()) {

                    codigoInternoService.asegurarCodigoExterno(equipo);
                    equipoExternoRepository.save(equipo);
                }
            }

            System.out.println(
                    "Códigos internos verificados correctamente."
            );
        };
    }
}