package com.upnbiblioteca.controller;

import com.upnbiblioteca.model.PrestamoHistorial;
import com.upnbiblioteca.repository.PrestamoHistorialRepository;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;
import java.util.List;

@Controller
public class ReportesExportController {

    @Autowired
    private PrestamoHistorialRepository historialRepository;

    // --------------------
    // EXPORTAR EXCEL HISTÓRICO
    // --------------------
    @GetMapping("/reportes/excel")
    public void exportExcel(HttpServletResponse response) throws IOException {

        response.setContentType("application/vnd.ms-excel");
        response.setHeader("Content-Disposition", "attachment; filename=reportes_prestamos_historicos.xls");

        var out = response.getOutputStream();

        // Cabecera con nueva columna "Renovado"
        out.write("Libro\tUsuario\tFecha Prestamo\tFecha Devolución\tRenovado\n".getBytes());

        // Obtener todos los registros históricos
        List<PrestamoHistorial> lista = historialRepository.findAll();

        for (PrestamoHistorial p : lista) {
            String linea =
                    p.getLibro().getTitulo() + "\t" +
                    p.getUsuario().getNombre() + "\t" +
                    p.getFechaPrestamo() + "\t" +
                    (p.getFechaDevolucion() != null ? p.getFechaDevolucion() : "") + "\t" +
                    (p.getRenovado() == 1 ? "Fue renovado" : "No fue renovado") + "\n";

            out.write(linea.getBytes());
        }

        out.flush();
        out.close();
    }
}
