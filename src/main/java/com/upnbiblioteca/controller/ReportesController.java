package com.upnbiblioteca.controller;

import com.upnbiblioteca.service.LibroService;
import com.upnbiblioteca.service.PrestamoService;
import com.upnbiblioteca.service.UsuarioService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/reportes")
public class ReportesController {

    @Autowired
    private LibroService libroService;

    @Autowired
    private PrestamoService prestamoService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private JavaMailSender mailSender;

    @GetMapping
    public String reportes(Model model) {
        model.addAttribute("totalLibros", libroService.obtenerTodosLosLibros().size());
        model.addAttribute("totalPrestamos", prestamoService.obtenerTodosLosPrestamos().size());
        model.addAttribute("totalUsuarios", usuarioService.obtenerTodosLosUsuarios().size());
        model.addAttribute("prestamosHistorial", prestamoService.obtenerHistorialPrestamos());
        model.addAttribute("libros", libroService.obtenerTodosLosLibros());
        model.addAttribute("prestamos", prestamoService.obtenerTodosLosPrestamos());

        return "reportes";
    }
    
    

    @PostMapping("/enviarCorreo")
    public String enviarCorreo(
            @RequestParam("emailDestino") String emailDestino,
            @RequestParam("asunto") String asunto,
            @RequestParam("mensaje") String mensaje,
            @RequestParam("libroTitulo") String libroTitulo,
            @RequestParam("libroAutor") String libroAutor,
            @RequestParam("usuarioNombre") String usuarioNombre,
            @RequestParam("fechaPrestamo") String fechaPrestamo,
            @RequestParam("fechaDevolucion") String fechaDevolucion,
            @RequestParam("estado") String estado,
            Model model) {

        try {
            MimeMessage mail = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mail, true);
            helper.setTo(emailDestino);
            helper.setSubject(asunto);

            // Definir color según estado
            String estadoColor;
            switch (estado.toLowerCase()) {
                case "vencido":
                    estadoColor = "#dc3545"; // rojo
                    break;
                case "activo":
                    estadoColor = "#198754"; // verde
                    break;
                case "pendiente":
                default:
                    estadoColor = "#ffc107"; // amarillo
                    break;
            }

            String htmlContent =
                    "<div style='font-family: Arial, sans-serif; padding:10px; display:flex; justify-content:center; background:none;'>"
                  + "<div style='max-width:600px; width:100%; background:#F2F2F2; border-radius:10px; overflow:hidden; box-shadow:0 3px 10px rgba(0,0,0,0.1);'>"

                  // TÍTULO
                  + "<div style='background:#1F2A33; color:#FFFFFF; padding:12px; text-align:center;'>"
                  + "  <h1 style='margin:0; font-size:1.3em; font-weight:bold;'>" + asunto + "</h1>"
                  + "</div>"

                  // CUERPO
                  + "<div style='padding:18px; background:#F2F2F2; color:#333;'>"
                  + "  <p style='font-size:1em; line-height:1.4; margin-bottom:15px;'>"
                  + "    Hola <strong style='color:#1F2A33;'>" + usuarioNombre + "</strong>,<br>"
                  + "    Aquí tienes el reporte de tu préstamo:"
                  + "  </p>"

                  // TABLA DATOS
                  + "  <table style='width:100%; border-collapse:collapse; background:#E0E0E0; border-radius:6px; overflow:hidden; font-size:0.9em;'>"

                  + "    <tr>"
                  + "      <th style='padding:8px; text-align:left; background:#C7C7C7; color:#1F2A33;'>📖 Libro</th>"
                  + "      <td style='padding:8px; color:#111;'>" + libroTitulo + " (" + libroAutor + ")</td>"
                  + "    </tr>"

                  + "    <tr style='background:#F5F5F5;'>"
                  + "      <th style='padding:8px; text-align:left; background:#C7C7C7; color:#1F2A33;'>👤 Usuario</th>"
                  + "      <td style='padding:8px; color:#111;'>" + usuarioNombre + "</td>"
                  + "    </tr>"

                  + "    <tr>"
                  + "      <th style='padding:8px; text-align:left; background:#C7C7C7; color:#1F2A33;'>📅 Fecha préstamo</th>"
                  + "      <td style='padding:8px; color:#111;'>" + fechaPrestamo + "</td>"
                  + "    </tr>"

                  + "    <tr style='background:#F5F5F5;'>"
                  + "      <th style='padding:8px; text-align:left; background:#C7C7C7; color:#1F2A33;'>📅 Fecha devolución</th>"
                  + "      <td style='padding:8px; color:#111;'>" + fechaDevolucion + "</td>"
                  + "    </tr>"

                  + "    <tr>"
                  + "      <th style='padding:8px; text-align:left; background:#C7C7C7; color:#1F2A33;'>📌 Estado</th>"
                  + "      <td style='padding:8px; color:" + estadoColor + "; font-weight:bold;'>" + estado + "</td>"
                  + "    </tr>"

                  + "  </table>"

                  // MENSAJE
                  + "  <p style='margin-top:12px; margin-bottom:18px; color:#444; font-style:italic; font-size:0.9em;'>"
                  + "    Mensaje del administrador: <strong>" + mensaje + "</strong>"
                  + "  </p>"
                  + "</div>"

                  // FOOTER
                  + "<div style='text-align:center; padding:15px; background:#E9E9E9;'>"
                  + "  <p style='margin:0; font-weight:bold; color:#1F2A33; font-size:1em;'>Biblioteca UPN</p>"
                  + "  <p style='margin-top:6px; font-size:0.75em; color:#555;'>Mensaje automático, no responder.</p>"
                  + "</div>"

                  + "</div>"
                  + "</div>";

            helper.setText(htmlContent, true);


            mailSender.send(mail);
            model.addAttribute("exito", "Correo enviado correctamente a " + emailDestino);

        } catch (MessagingException e) {
            e.printStackTrace();
            model.addAttribute("error", "Error al enviar correo a " + emailDestino);
        }

        return "redirect:/reportes";
    }
}

