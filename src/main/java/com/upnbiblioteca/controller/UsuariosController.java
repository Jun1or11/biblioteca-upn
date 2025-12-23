package com.upnbiblioteca.controller;

import com.upnbiblioteca.model.Usuario;
import com.upnbiblioteca.service.UsuarioService;
import com.upnbiblioteca.service.ApiPeruService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/usuarios")
public class UsuariosController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ApiPeruService apiPeruService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping
    public String listarUsuarios(Model model) {
        List<Usuario> usuarios = usuarioService.obtenerTodosLosUsuarios();
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("usuarioForm", new Usuario());
        return "usuarios";
    }
    @GetMapping("/api/email/{email}")
    @ResponseBody
    public Map<String, Boolean> checkEmail(@PathVariable String email) {
        boolean exists = usuarioService.existsByEmail(email);
        return Map.of("usado", exists);
    }


    @GetMapping("/api/username/{username}")
    @ResponseBody
    public Map<String, Boolean> checkUsername(@PathVariable String username) {
        boolean exists = usuarioService.existsByUsername(username);
        return Map.of("exists", exists);
    }


    @PostMapping("/guardar")
    public String guardarUsuario(@ModelAttribute("usuarioForm") Usuario usuario, RedirectAttributes redirectAttributes) {
        try {
            if (usuario.getId() == null) {
            	// Validar username duplicado
            	if (usuarioService.existsByUsername(usuario.getUsername())) {
            	    redirectAttributes.addFlashAttribute("error", "El nombre de usuario ya está en uso.");
            	    return "redirect:/usuarios";
            	}

            	// Validar email duplicado
            	if (usuarioService.existsByEmail(usuario.getEmail())) {
            	    redirectAttributes.addFlashAttribute("error", "El correo ya está en uso.");
            	    return "redirect:/usuarios";
            	}

            	// Crear usuario nuevo
            	usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
            	usuarioService.save(usuario);
            	redirectAttributes.addFlashAttribute("success", "Usuario creado correctamente.");

            } else {
                // Aquí va la edición de usuario existente
                Usuario existente = usuarioService.findById(usuario.getId());
                if (existente == null) {
                    redirectAttributes.addFlashAttribute("error", "El usuario que intentas editar no existe.");
                    return "redirect:/usuarios";
                }

                // ← ESTE ES EL LUGAR PARA ACTUALIZAR EL USERNAME Y DEMÁS
             // Validar username
                if (!usuario.getUsername().equals(existente.getUsername()) &&
                    usuarioService.existsByUsername(usuario.getUsername())) {
                    redirectAttributes.addFlashAttribute("error", "El nombre de usuario ya existe.");
                    return "redirect:/usuarios";
                }

                // Validar email
                if (!usuario.getEmail().equals(existente.getEmail()) &&
                    usuarioService.existsByEmail(usuario.getEmail())) {
                    redirectAttributes.addFlashAttribute("error", "El correo ya está en uso.");
                    return "redirect:/usuarios";
                }


                existente.setNombre(usuario.getNombre());
                existente.setEmail(usuario.getEmail());
                existente.setDni(usuario.getDni());
                existente.setUsername(usuario.getUsername()); // <-- Aquí agregas username

                String rol = usuario.getRol();
                if ("ROLE_ADMIN".equals(rol) || "ROLE_USER".equals(rol)) {
                    existente.setRol(rol);
                }

                if (usuario.getPassword() != null && !usuario.getPassword().isEmpty()) {
                    existente.setPassword(passwordEncoder.encode(usuario.getPassword()));
                }

                usuarioService.save(existente);
                redirectAttributes.addFlashAttribute("success", "Usuario actualizado correctamente.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al guardar el usuario.");
        }
        return "redirect:/usuarios";
    }


    @GetMapping("/editar/{id}")
    public String editarUsuario(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioService.findById(id);
        if (usuario == null) {
            redirectAttributes.addFlashAttribute("error", "Usuario no encontrado");
            return "redirect:/usuarios";
        }
        model.addAttribute("usuarioForm", usuario);
        model.addAttribute("usuarios", usuarioService.obtenerTodosLosUsuarios());
        return "usuarios";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarUsuario(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            usuarioService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Usuario eliminado correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "No se puede eliminar el usuario. Puede tener préstamos asociados.");
        }
        return "redirect:/usuarios";
    }

    // ✅ Nuevo endpoint para consultar DNI
    @GetMapping("/api/dni/{dni}")
    @ResponseBody
    public Object obtenerDatosPorDni(@PathVariable String dni) {
        try {
            var resultado = apiPeruService.consultarPorDni(dni);

            if (resultado.isEmpty()) {
                return Map.of("success", false, "message", "No se encontraron datos para el DNI ingresado.");
            }

            var datos = resultado.get();
            boolean inscrito = usuarioService.findByDni(dni).isPresent();

            return Map.of(
                "success", true,
                "nombreCompleto", datos.getNombre_completo(),
                "inscritoUPN", inscrito
            );
        } catch (Exception e) {
            return Map.of("success", false, "message", "Error al consultar el DNI.");
        }
    }
}
