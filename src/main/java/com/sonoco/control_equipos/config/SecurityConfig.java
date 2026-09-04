package com.sonoco.control_equipos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {

        return PasswordEncoderFactories
                .createDelegatingPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http

            // =====================================================
            // CSRF
            // =====================================================
            // Protección CSRF habilitada para formularios POST.
            // Los formularios Thymeleaf incorporarán automáticamente
            // el token CSRF.
            // =====================================================

            .csrf(csrf -> {
            })

            // =====================================================
            // AUTORIZACIONES
            // =====================================================

            .authorizeHttpRequests(auth -> auth

                // ---------------------------------------------
                // PÁGINAS Y RECURSOS PÚBLICOS
                // ---------------------------------------------

                .requestMatchers(
                        "/login",
                        "/css/**",
                        "/js/**",
                        "/images/**"
                ).permitAll()

                // ---------------------------------------------
                // PORTERÍA
                // ---------------------------------------------

                .requestMatchers(
                        "/admin/equipos/porteria",
                        "/admin/equipos/porteria/**"
                ).hasRole("PORTERIA")

                // ---------------------------------------------
                // ADMINISTRADOR
                // ---------------------------------------------

                .requestMatchers("/admin/**")
                .hasRole("ADMIN")

                // ---------------------------------------------
                // OTRAS RUTAS DE PORTERÍA
                // ---------------------------------------------

                .requestMatchers("/porteria/**")
                .hasRole("PORTERIA")

                // ---------------------------------------------
                // CUALQUIER OTRA RUTA
                // ---------------------------------------------

                .anyRequest()
                .authenticated()
            )

            // =====================================================
            // LOGIN
            // =====================================================

            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )

            // =====================================================
            // LOGOUT
            // =====================================================

            .logout(logout -> logout
                .logoutSuccessUrl("/login")
                .permitAll()
            );

        return http.build();
    }
}