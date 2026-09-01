package com.sonoco.control_equipos.controller;

import com.sonoco.control_equipos.model.Usuario;
import com.sonoco.control_equipos.repository.UsuarioRepository;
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
            @PathVariable Long id) {

        usuarioRepository.deleteById(id);

        return "redirect:/admin/usuarios";
    }
}