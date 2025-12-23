package com.upnbiblioteca.service;

import com.upnbiblioteca.model.PrestamoHistorial;
import com.upnbiblioteca.model.Prestamo;
import com.upnbiblioteca.model.Libro;
import com.upnbiblioteca.repository.PrestamoHistorialRepository;
import com.upnbiblioteca.repository.PrestamoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PrestamoService {

    @Autowired
    private PrestamoRepository prestamoRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PrestamoHistorialRepository historialRepository;

    @Autowired
    private LibroService libroService;

    public List<Prestamo> obtenerTodosLosPrestamos() {
        return prestamoRepository.findAll();
    }

    public List<Prestamo> obtenerPrestamosRecientes() {
        return prestamoRepository.findAllByOrderByIdDesc();
    }

    public List<PrestamoHistorial> obtenerHistorialPrestamos() {
        return historialRepository.findAllByOrderByIdDesc();
    }

    public List<Prestamo> obtenerPrestamosPorUsuario(String username) {
        return prestamoRepository.findByUsuarioUsername(username);
    }

    public Prestamo obtenerPrestamoPorId(Long id) {
        return prestamoRepository.findById(id).orElse(null);
    }

    // --- GUARDA EL PRESTAMO Y ACTUALIZA DISPONIBILIDAD ---
    public void guardarPrestamo(Prestamo prestamo) {

        // Guardar préstamo
        prestamoRepository.save(prestamo);

        // Actualizar libro como no disponible
        Libro libro = prestamo.getLibro();
        if (libro != null) {
            libro.setDisponible(false);
            libroService.guardarLibro(libro);
        }

        // Guardar historial
        PrestamoHistorial historial = new PrestamoHistorial();
        historial.setLibro(prestamo.getLibro());
        historial.setUsuario(prestamo.getUsuario());
        historial.setFechaPrestamo(prestamo.getFechaPrestamo());
        historial.setFechaDevolucion(prestamo.getFechaDevolucion());
        historial.setRenovado(prestamo.getRenovado());
        historialRepository.save(historial);

        // Enviar correo de forma asíncrona
        enviarCorreoConfirmacionAsync(prestamo);
    }

    @Async
    public void enviarCorreoConfirmacionAsync(Prestamo prestamo) {
        try {
            String usuarioEmail = prestamo.getUsuario().getEmail();
            String usuarioNombre = prestamo.getUsuario().getNombre();
            String tituloLibro = prestamo.getLibro().getTitulo();

            String asuntoUsuario = "📚 Confirmación de Préstamo - Biblioteca UPN";

            String mensajeUsuario =
                    "<div style='font-family: Arial, sans-serif; padding:10px; display:flex; justify-content:center; background:none;'>"
                            + "<div style='max-width:600px; width:100%; background:#F2F2F2; border-radius:10px; overflow:hidden; box-shadow:0 3px 10px rgba(0,0,0,0.1);'>"
                            + "<div style='background:#1F2A33; color:#FFFFFF; padding:12px; text-align:center;'>"
                            + "  <h1 style='margin:0; font-size:1.3em; font-weight:bold;'>Confirmación de Préstamo</h1>"
                            + "</div>"
                            + "<div style='padding:18px; background:#F2F2F2; color:#333;'>"
                            + "  <p style='font-size:1em; line-height:1.4; margin-bottom:15px;'>"
                            + "    Hola <strong style='color:#1F2A33;'>" + usuarioNombre + "</strong>,<br>"
                            + "    Tu préstamo fue registrado correctamente. Aquí tienes los detalles:"
                            + "  </p>"
                            + "  <table style='width:100%; border-collapse:collapse; background:#E0E0E0; border-radius:6px; overflow:hidden; font-size:0.9em;'>"
                            + "    <tr>"
                            + "      <th style='padding:8px; text-align:left; background:#C7C7C7; color:#1F2A33;'>📖 Libro</th>"
                            + "      <td style='padding:8px; color:#111;'>" + tituloLibro + "</td>"
                            + "    </tr>"
                            + "    <tr style='background:#F5F5F5;'>"
                            + "      <th style='padding:8px; text-align:left; background:#C7C7C7; color:#1F2A33;'>📅 Fecha préstamo</th>"
                            + "      <td style='padding:8px; color:#111;'>" + prestamo.getFechaPrestamo() + "</td>"
                            + "    </tr>"
                            + "    <tr>"
                            + "      <th style='padding:8px; text-align:left; background:#C7C7C7; color:#1F2A33;'>📅 Fecha devolución</th>"
                            + "      <td style='padding:8px; color:#111;'>" + prestamo.getFechaDevolucion() + "</td>"
                            + "    </tr>"
                            + "  </table>"
                            + "  <p style='margin-top:12px; margin-bottom:18px; color:#444; font-style:italic; font-size:0.9em;'>"
                            + "    Recuerda devolver el libro en la fecha indicada."
                            + "  </p>"
                            + "</div>"
                            + "<div style='text-align:center; padding:15px; background:#E9E9E9;'>"
                            + "  <p style='margin:0; font-weight:bold; color:#1F2A33; font-size:1em;'>"
                            + "    Gracias por usar el sistema de biblioteca UPN."
                            + "  </p>"
                            + "  <p style='margin-top:6px; font-size:0.75em; color:#555;'>Este es un mensaje automático, por favor no responder.</p>"
                            + "</div>"
                            + "</div>"
                            + "</div>";

            emailService.enviarCorreo(usuarioEmail, asuntoUsuario, mensajeUsuario);
        } catch (Exception e) {
            System.err.println("Error enviando correo: " + e.getMessage());
        }
    }

    public void eliminarPrestamoPorId(Long id) {
        Prestamo prestamo = prestamoRepository.findById(id).orElse(null);
        if (prestamo != null) {
            Libro libro = prestamo.getLibro();
            if (libro != null) {
                libro.setDisponible(true);
                libroService.guardarLibro(libro);
            }
            prestamoRepository.delete(prestamo);
        }
    }

    public void solicitarRenovacion(Long id) {
        Prestamo prestamo = obtenerPrestamoPorId(id);
        if (prestamo != null) {
            prestamo.setFechaDevolucion(prestamo.getFechaDevolucion().plusDays(7));
            guardarPrestamo(prestamo);
        }
    }
}
