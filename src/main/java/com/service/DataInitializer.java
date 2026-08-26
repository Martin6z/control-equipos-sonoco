package com.sonoco.control_equipos.service;

import com.sonoco.control_equipos.model.Usuario;
import com.sonoco.control_equipos.model.Equipo;
import com.sonoco.control_equipos.model.EquipoExterno;
import com.sonoco.control_equipos.repository.UsuarioRepository;
import com.sonoco.control_equipos.repository.EquipoRepository;
import com.sonoco.control_equipos.repository.EquipoExternoRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner inicializarUsuarios(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            // Crear administrador
            if (usuarioRepository.findByUsername("admin").isEmpty()) {

                Usuario admin = new Usuario();

                admin.setUsername("admin");
                admin.setPassword(
                        passwordEncoder.encode("admin123")
                );
                admin.setRol("ADMIN");
                admin.setActivo(true);

                usuarioRepository.save(admin);

                System.out.println(
                        "Usuario administrador creado correctamente."
                );
            }

            // Crear usuario de portería
            if (usuarioRepository.findByUsername("porteria").isEmpty()) {

                Usuario porteria = new Usuario();

                porteria.setUsername("porteria");
                porteria.setPassword(
                        passwordEncoder.encode("porteria123")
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