package com.ergocorp.app.controller;

import com.ergocorp.app.model.Rol;
import com.ergocorp.app.model.Usuario;
import com.ergocorp.app.repository.UsuarioRepository;
import java.util.Objects;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/usuarios")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUsuarioController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUsuarioController(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String listar(Model model, Authentication authentication) {
        prepararModelo(model, authentication);
        return "admin-usuarios";
    }

    @PostMapping("/crear")
    public String crear(@RequestParam String nombre,
                        @RequestParam String correo,
                        @RequestParam String password,
                        @RequestParam Rol rol,
                        RedirectAttributes redirectAttributes) {
        String nombreLimpio = nombre == null ? "" : nombre.trim();
        String correoLimpio = correo == null ? "" : correo.trim().toLowerCase();

        if (nombreLimpio.isBlank() || correoLimpio.isBlank() || password == null || password.isBlank() || rol == null) {
            redirectAttributes.addFlashAttribute("error", "Completa nombre, correo, contraseña y rol.");
            return "redirect:/admin/usuarios";
        }
        if (!correoLimpio.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            redirectAttributes.addFlashAttribute("error", "El correo corporativo no tiene un formato válido.");
            return "redirect:/admin/usuarios";
        }
        if (password.length() < 6) {
            redirectAttributes.addFlashAttribute("error", "La contraseña debe tener al menos 6 caracteres.");
            return "redirect:/admin/usuarios";
        }
        if (usuarioRepository.findByEmail(correoLimpio).isPresent()) {
            redirectAttributes.addFlashAttribute("error", "Ya existe un usuario con el correo " + correoLimpio + ".");
            return "redirect:/admin/usuarios";
        }

        Usuario usuario = new Usuario(nombreLimpio, correoLimpio, passwordEncoder.encode(password), rol);
        usuario.setActivo(true);
        usuarioRepository.save(usuario);
        redirectAttributes.addFlashAttribute("ok", "Usuario " + usuario.getNombre() + " creado correctamente.");
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/{id}/estado")
    public String alternarEstado(@PathVariable Long id,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioRepository.findById(id).orElse(null);
        if (usuario == null) {
            redirectAttributes.addFlashAttribute("error", "El usuario ya no existe.");
            return "redirect:/admin/usuarios";
        }
        if (usuario.isActivo() && Objects.equals(usuario.getEmail(), authentication.getName())) {
            redirectAttributes.addFlashAttribute("error", "No puedes desactivar tu propia cuenta de administrador.");
            return "redirect:/admin/usuarios";
        }

        usuario.setActivo(!usuario.isActivo());
        usuarioRepository.save(usuario);
        redirectAttributes.addFlashAttribute("ok",
                usuario.isActivo()
                        ? "Usuario " + usuario.getNombre() + " activado correctamente."
                        : "Usuario " + usuario.getNombre() + " desactivado. Ya no podrá iniciar sesión.");
        return "redirect:/admin/usuarios";
    }

    private void prepararModelo(Model model, Authentication authentication) {
        Usuario actual = usuarioRepository.findByEmail(authentication.getName()).orElse(null);
        model.addAttribute("usuario", actual);
        model.addAttribute("rol", actual == null ? null : actual.getRol());
        model.addAttribute("usuarios", usuarioRepository.findAll());
        model.addAttribute("roles", Rol.values());
        model.addAttribute("vista", "usuarios");
        model.addAttribute("moduloTitulo", "Gestión de Usuarios");
        model.addAttribute("moduloDescripcion", "Altas y estados de acceso por perfil corporativo.");
    }
}
