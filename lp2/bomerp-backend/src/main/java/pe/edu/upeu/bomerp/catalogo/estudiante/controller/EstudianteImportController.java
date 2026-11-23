package pe.edu.upeu.bomerp.catalogo.estudiante.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/estudiantes")
@RequiredArgsConstructor
public class EstudianteImportController {
    private final JdbcTemplate jdbc;

    @PostMapping(value = "/importar", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public List<String> importar(@RequestParam MultipartFile archivo) throws Exception {
        List<String> resultados = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(archivo.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first) { first = false; continue; } // header
                if (line.isBlank()) continue;
                String[] cols = line.split(",", -1);
                if (cols.length < 6) { resultados.add("Fila invalida: " + line); continue; }
                String codigo = cols[0].trim();
                String nombres = cols[1].trim();
                String apellidos = cols[2].trim();
                String documento = cols[3].trim();
                String correo = cols[4].trim();
                String carreraCodigo = cols[5].trim();
                Integer ciclo = cols.length > 6 && !cols[6].isBlank() ? Integer.parseInt(cols[6].trim()) : null;
                Long carreraId = null;
                List<Long> ids = jdbc.query("SELECT ID FROM BOM_CATALOGO.CARRERAS WHERE CODIGO=?", (rs, n) -> rs.getLong(1), carreraCodigo);
                if (!ids.isEmpty()) carreraId = ids.get(0);
                jdbc.update("INSERT INTO BOM_CATALOGO.ESTUDIANTES (CODIGO, NOMBRE, APELLIDOS, DOCUMENTO_IDENTIDAD, EMAIL, CARRERA_ID, CICLO_ACTUAL, ESTADO) VALUES (?,?,?,?,?,?,?, 'ACTIVO')",
                    codigo, nombres, apellidos, documento, correo, carreraId, ciclo);
                resultados.add("Importado: " + codigo);
            }
        } catch (Exception e) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Error importando CSV: " + e.getMessage());
        }
        return resultados;
    }
}