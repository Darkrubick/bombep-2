package pe.edu.upeu.bomerp.archivos;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/v1/archivos")
@PreAuthorize("isAuthenticated()")
public class ArchivoController {

    @Value("${bomerp.documentos.dir:./storage/uploads}")
    private String baseDir;

    @GetMapping("/**")
    public ResponseEntity<Resource> servir(jakarta.servlet.http.HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length() + "/api/v1/archivos/".length());
        if (path.isBlank() || path.contains("..")) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Ruta invalida");
        }
        Path file = Paths.get(baseDir).toAbsolutePath().normalize().resolve(path).normalize();
        if (!file.startsWith(Paths.get(baseDir).toAbsolutePath().normalize())) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN, "Acceso denegado");
        }
        if (!Files.exists(file) || Files.isDirectory(file)) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Archivo no encontrado");
        }
        Resource resource = new FileSystemResource(file);
        String contentType = null;
        try { contentType = Files.probeContentType(file); } catch (Exception ignored) {}
        if (contentType == null) contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getFileName() + "\"")
            .contentType(MediaType.parseMediaType(contentType))
            .body(resource);
    }
}