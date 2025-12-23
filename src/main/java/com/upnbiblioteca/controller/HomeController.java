package com.upnbiblioteca.controller;

import com.upnbiblioteca.model.Libro;
import com.upnbiblioteca.model.Prestamo; // ✅ Importante: Importar el modelo Prestamo
import com.upnbiblioteca.model.Usuario;
import com.upnbiblioteca.service.LibroService;
import com.upnbiblioteca.service.UsuarioService;
import com.upnbiblioteca.service.PrestamoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class HomeController {

    @Autowired
    private LibroService libroService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PrestamoService prestamoService;

    // ------------------------------------
    //  HOME PUBLICO Y REDIRECCIÓN POR ROL
    // ------------------------------------
    @GetMapping("/")
    public String root(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // Si YA está logueado → redirigir por ROL
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            Usuario usuario = usuarioService.findByUsername(auth.getName());

            if (usuario != null) {
                if ("ROLE_ADMIN".equals(usuario.getRol())) {
                    return "redirect:/admin/dashboard";
                } else {
                    return "redirect:/usuario/dashboard";
                }
            }
        }

        // Visitante → Home público
        prepararDatosPublicos(model);
        return "home";
    }

    // ------------------------------
    // DASHBOARD DEL ADMIN
    // ------------------------------
    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {

        // 1. Obtener datos básicos
        List<Libro> libros = libroService.obtenerTodosLosLibros();
        List<Usuario> usuarios = usuarioService.obtenerTodosLosUsuarios();
        
        // ✅ 2. OBTENER LA LISTA DE PRÉSTAMOS RECIENTES (Esto faltaba)
        List<Prestamo> historialPrestamos = prestamoService.obtenerPrestamosRecientes();

        // 3. Enviar datos al HTML
        model.addAttribute("libros", libros);
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("prestamos", historialPrestamos); // ✅ Esto hace que salga en "Actividad Reciente"

        // 4. Calcular Estadísticas
        model.addAttribute("totalLibros", libros.size());
        model.addAttribute("usuariosActivos", usuarios.size());
        model.addAttribute("librosDisponibles", libros.stream().filter(Libro::isDisponible).count());
        
        // Contar préstamos activos (aquellos que no tienen fecha de devolución real o están marcados como no disponibles)
        // Usamos la lista de libros prestados para ser consistentes con tu lógica anterior
        model.addAttribute("prestamosActivos", libros.stream().filter(l -> !l.isDisponible()).count());

        return "index"; // Dashboard Admin
    }

    // ------------------------------
    // HOME PÚBLICO
    // ------------------------------
    private void prepararDatosPublicos(Model model) {
        List<Libro> todosLosLibros = libroService.obtenerTodosLosLibros();

        model.addAttribute("totalLibros", todosLosLibros.size());
        model.addAttribute("librosDisponibles",
                todosLosLibros.stream().filter(Libro::isDisponible).count());

        // Últimos 6 libros disponibles
        List<Libro> recomendados = todosLosLibros.stream()
                .filter(Libro::isDisponible)
                .sorted(Comparator.comparing(Libro::getId).reversed())
                .limit(6)
                .collect(Collectors.toList());

        model.addAttribute("librosRecomendados", recomendados);
    }
}