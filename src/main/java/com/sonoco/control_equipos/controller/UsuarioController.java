package com.sonoco.control_equipos.controller;

import com.sonoco.control_equipos.model.Usuario;
import com.sonoco.control_equipos.repository.UsuarioRepository;
import org.springframework.dao.DataIntegrityViolationException;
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

    @GetMapping
    public String listarUsuarios(Model model) {
        model.addAttribute("usuarios", usuarioRepository.findAll());
        return "usuarios";
    }

    @GetMapping("/nuevo")
    public String nuevoUsuario(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "usuario-form";
    }

    @PostMapping("/guardar")
    public String guardarUsuario(
            @ModelAttribute Usuario usuario,
            Model model) {

        /*
         * Verificar si el nombre de usuario ya existe
         * antes de intentar guardarlo en la base de datos.
         */
        if (usuarioRepository.findByUsername(usuario.getUsername()).isPresent()) {

            model.addAttribute(
                    "error",
                    "El nombre de usuario ya está registrado."
            );

            return "usuario-form";
        }

        /*
         * Codificar la contraseña antes de almacenarla.
         */
        usuario.setPassword(
                passwordEncoder.encode(usuario.getPassword())
        );

        /*
         * Los usuarios nuevos se crean activos.
         */
        usuario.setActivo(true);

        try {

            usuarioRepository.save(usuario);

        } catch (DataIntegrityViolationException e) {

            /*
             * Protección adicional por si otro usuario se registra
             * con el mismo username al mismo tiempo.
             */
            model.addAttribute(
                    "error",
                    "El nombre de usuario ya está registrado."
            );

            return "usuario-form";
        }

        return "redirect:/admin/usuarios";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarUsuario(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {

        Usuario usuario = usuarioRepository
                .findById(id)
                .orElse(null);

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

        /*
         * No permitir que un usuario elimine su propia cuenta.
         * Esto evita que el usuario quede conectado a una cuenta
         * que ya no existe en la base de datos.
         */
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

        /*
         * SONOCO permite tener múltiples administradores.
         * Por eso no se bloquea la eliminación de un ADMIN
         * solamente porque sea el último administrador.
         */

        usuarioRepository.delete(usuario);

        return "redirect:/admin/usuarios";
    }
}