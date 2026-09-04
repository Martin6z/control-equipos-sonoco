package com.sonoco.control_equipos.controller;

import com.sonoco.control_equipos.model.Usuario;
import com.sonoco.control_equipos.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/usuarios")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioController(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ============================================================
    // LISTAR USUARIOS
    // ============================================================

    @GetMapping
    public String listarUsuarios(Model model) {

        model.addAttribute(
                "usuarios",
                usuarioRepository.findAll()
        );

        return "usuarios";
    }

    // ============================================================
    // NUEVO USUARIO
    // ============================================================

    @GetMapping("/nuevo")
    public String nuevoUsuario(Model model) {

        model.addAttribute(
                "usuario",
                new Usuario()
        );

        return "usuario-form";
    }

    // ============================================================
    // GUARDAR USUARIO
    // ============================================================

    @PostMapping("/guardar")
    public String guardarUsuario(
            @ModelAttribute Usuario usuario) {

        usuario.setPassword(
                passwordEncoder.encode(
                        usuario.getPassword()
                )
        );

        usuario.setActivo(true);

        usuarioRepository.save(usuario);

        return "redirect:/admin/usuarios";
    }

    // ============================================================
    // ELIMINAR USUARIO
    // ============================================================

    @PostMapping("/eliminar/{id}")
    public String eliminarUsuario(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {

        Usuario usuario = usuarioRepository
                .findById(id)
                .orElse(null);

        // --------------------------------------------------------
        // USUARIO NO EXISTE
        // --------------------------------------------------------

        if (usuario == null) {

            model.addAttribute(
                    "error",
                    "El usuario seleccionado no existe."
            );

            model.addAttribute(
                    "usuarios",
                    usuarioRepository.findAll()
            );

            return "usuarios";
        }

        // --------------------------------------------------------
        // EVITAR ELIMINAR AL USUARIO ACTUAL
        // --------------------------------------------------------

        if (authentication != null &&
                authentication.getName().equals(usuario.getUsername())) {

            model.addAttribute(
                    "error",
                    "No puede eliminar el usuario con el que está conectado."
            );

            model.addAttribute(
                    "usuarios",
                    usuarioRepository.findAll()
            );

            return "usuarios";
        }

        // --------------------------------------------------------
        // PROTEGER AL ÚNICO ADMIN
        // --------------------------------------------------------

        if ("ADMIN".equalsIgnoreCase(usuario.getRol())) {

            long cantidadAdministradores =
                    usuarioRepository.findAll()
                            .stream()
                            .filter(u ->
                                    "ADMIN".equalsIgnoreCase(u.getRol())
                            )
                            .count();

            if (cantidadAdministradores <= 1) {

                model.addAttribute(
                        "error",
                        "No se puede eliminar el administrador principal del sistema."
                );

                model.addAttribute(
                        "usuarios",
                        usuarioRepository.findAll()
                );

                return "usuarios";
            }
        }

        // --------------------------------------------------------
        // ELIMINAR
        // --------------------------------------------------------

        usuarioRepository.delete(usuario);

        return "redirect:/admin/usuarios";
    }
}