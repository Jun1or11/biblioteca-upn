package com.upnbiblioteca.controller;

import com.upnbiblioteca.model.Libro;
import com.upnbiblioteca.service.LibroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/libros")
public class LibroController {

    @Autowired
    private LibroService libroService;

    @GetMapping("/buscar")
    public String buscarLibros(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        List<Libro> libros;
        if (keyword != null && !keyword.isBlank()) {
            libros = libroService.buscarPorTituloOAutor(keyword);
        } else {
            libros = libroService.obtenerTodosLosLibros();
        }
        model.addAttribute("libros", libros);
        model.addAttribute("keyword", keyword);
        model.addAttribute("libroForm", new Libro());
        return "buscar-libros";
    }

    @PostMapping("/guardar")
    public String guardarLibro(@ModelAttribute("libroForm") Libro libro,
                               RedirectAttributes redirectAttributes) {
        try {
            libroService.guardarLibro(libro);
            redirectAttributes.addFlashAttribute("success", libro.getId() == null ?
                    "Libro creado correctamente." :
                    "Libro actualizado correctamente.");

        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al guardar el libro.");
        }

        return "redirect:/libros/buscar";
    }


    @GetMapping("/detalle/{id}")
    public String verDetalleLibro(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        Libro libro = libroService.obtenerLibroPorId(id);
        if (libro == null) {
            redirectAttributes.addFlashAttribute("error", "Libro no encontrado");
            return "redirect:/libros/buscar";
        }
        model.addAttribute("libro", libro);
        return "detalle-libro"; // Nueva vista para mostrar los detalles
    }
    
    @GetMapping("/editar/{id}")
    public String editarLibro(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        Libro libro = libroService.obtenerLibroPorId(id);
        if (libro == null) {
            redirectAttributes.addFlashAttribute("error", "Libro no encontrado");
            return "redirect:/libros/buscar";
        }

        // Agrega libroForm para el formulario
        model.addAttribute("libroForm", libro);

        // Agrega lista de libros para la tabla
        List<Libro> libros = libroService.obtenerTodosLosLibros();
        model.addAttribute("libros", libros);

        // Mantener la keyword vacía o puedes agregarla si viene de un filtro
        model.addAttribute("keyword", "");

        return "buscar-libros"; // Vista correcta
    }


    @GetMapping("/eliminar/{id}")
    public String eliminarLibro(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        libroService.eliminarLibroPorId(id);
        redirectAttributes.addFlashAttribute("success", "Libro eliminado correctamente");
        return "redirect:/libros/buscar";
    }
  
}
