package pe.edu.upeu.bomerp.pdf;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.upeu.bomerp.practicas.practica.service.PracticaService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/documentos/pdf")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class PdfController {
    private final PracticaService practicaService;
    @Value("${bomerp.documentos.dir:./storage/uploads}")
    private String baseDir;

    @PostMapping("/carta-presentacion/{practicaId}")
    public ResponseEntity<Map<String, String>> carta(@PathVariable Long practicaId) throws Exception {
        var p = practicaService.obtener(practicaId);
        String relPath = "pdf_generados/carta_" + practicaId + ".pdf";
        String nombre = baseDir + "/" + relPath;
        PdfUtil.generar("Carta de Presentacion", List.of(
            "Estudiante: " + p.estudianteNombre(),
            "Empresa: " + p.empresaNombre(),
            "Periodo: " + p.fechaInicio() + " - " + p.fechaFin(),
            "Horas requeridas: " + p.horasRequeridas()
        ), nombre);
        return ResponseEntity.ok(Map.of("archivoUrl", relPath, "nombre", "carta_" + practicaId + ".pdf"));
    }

    @PostMapping("/acta-cierre/{practicaId}")
    public ResponseEntity<Map<String, String>> acta(@PathVariable Long practicaId) throws Exception {
        var p = practicaService.obtener(practicaId);
        String relPath = "pdf_generados/acta_" + practicaId + ".pdf";
        String nombre = baseDir + "/" + relPath;
        PdfUtil.generar("Acta de Culminacion", List.of(
            "Estudiante: " + p.estudianteNombre(),
            "Empresa: " + p.empresaNombre(),
            "Estado: " + p.estado(),
            "Horas acumuladas: " + p.horasAcumuladas()
        ), nombre);
        return ResponseEntity.ok(Map.of("archivoUrl", relPath, "nombre", "acta_" + practicaId + ".pdf"));
    }

    @PostMapping("/constancia/{practicaId}")
    public ResponseEntity<Map<String, String>> constancia(@PathVariable Long practicaId) throws Exception {
        var p = practicaService.obtener(practicaId);
        String relPath = "pdf_generados/constancia_" + practicaId + ".pdf";
        String nombre = baseDir + "/" + relPath;
        PdfUtil.generar("Constancia de Culminacion", List.of(
            "Estudiante: " + p.estudianteNombre(),
            "Empresa: " + p.empresaNombre(),
            "Codigo de verificacion: VER-" + practicaId
        ), nombre);
        return ResponseEntity.ok(Map.of("archivoUrl", relPath, "nombre", "constancia_" + practicaId + ".pdf"));
    }
}