package pe.edu.upeu.bomerp.asistencia.justificacion.service;

import java.io.IOException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import pe.edu.upeu.bomerp.archivos.service.ArchivoStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class JustificacionService {

    private final JdbcTemplate jdbc;
    private final ArchivoStorageService archivoStorageService;

    @Value("${bomerp.documentos.dir:../Documentos}")
    private String documentosDir;

    public JustificacionService(JdbcTemplate jdbc, ArchivoStorageService archivoStorageService) {
        this.jdbc = jdbc;
        this.archivoStorageService = archivoStorageService;
    }

    public record Registro(long id, String codigoEstudiante, LocalDate fecha, String motivo,
                           String archivoNombre, String estado, String revisadoPor,
                           LocalDateTime fechaRevision, String comentario,
                           LocalDateTime fechaRegistro) {}

    private static final String COLS =
            "ID, CODIGO_ESTUDIANTE, FECHA, MOTIVO, ARCHIVO_NOMBRE, ESTADO, REVISADO_POR, FECHA_REVISION, COMENTARIO, FECHA_REGISTRO";

    private Registro mapear(java.sql.ResultSet rs) throws java.sql.SQLException {
        java.sql.Timestamp rev = rs.getTimestamp("FECHA_REVISION");
        java.sql.Timestamp reg = rs.getTimestamp("FECHA_REGISTRO");
        return new Registro(
            rs.getLong("ID"), rs.getString("CODIGO_ESTUDIANTE"),
            rs.getDate("FECHA").toLocalDate(), rs.getString("MOTIVO"),
            rs.getString("ARCHIVO_NOMBRE"), rs.getString("ESTADO"),
            rs.getString("REVISADO_POR"),
            rev == null ? null : rev.toLocalDateTime(),
            rs.getString("COMENTARIO"),
            reg == null ? null : reg.toLocalDateTime());
    }

    @Transactional(readOnly = true)
    public List<Registro> listar() {
        return listar(null);
    }

    @Transactional(readOnly = true)
    public List<Registro> listar(Long docenteId) {
        if (docenteId == null) {
            return jdbc.query("SELECT " + COLS + " FROM BOM_CATALOGO.JUSTIFICACIONES ORDER BY FECHA_REGISTRO DESC",
                    (rs, n) -> mapear(rs));
        }
        return jdbc.query("SELECT " + COLS + " FROM BOM_CATALOGO.JUSTIFICACIONES j WHERE EXISTS (SELECT 1 FROM BOM_CATALOGO.ESTUDIANTES e JOIN BOM_CATALOGO.PRACTICAS p ON p.ESTUDIANTE_ID = e.ID WHERE e.CODIGO = j.CODIGO_ESTUDIANTE AND p.DOCENTE_ID = ?) ORDER BY FECHA_REGISTRO DESC",
                (rs, n) -> mapear(rs), docenteId);
    }

    @Transactional(readOnly = true)
    public List<Registro> listarPorEstudiante(String codigo) {
        return jdbc.query("SELECT " + COLS + " FROM BOM_CATALOGO.JUSTIFICACIONES WHERE CODIGO_ESTUDIANTE = ? ORDER BY FECHA_REGISTRO DESC",
                (rs, n) -> mapear(rs), codigo);
    }

    @Transactional
    public void crear(String codigo, String fechaStr, String motivo, MultipartFile archivo) throws IOException {
        Integer activas = jdbc.queryForObject(
            "SELECT COUNT(*) FROM BOM_CATALOGO.PRACTICAS p JOIN BOM_CATALOGO.ESTUDIANTES e ON e.ID = p.ESTUDIANTE_ID WHERE e.CODIGO = ? AND p.ESTADO = 'EN_CURSO'",
            Integer.class, codigo);
        if (activas == null || activas == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El estudiante no tiene una practica en curso");
        }
        if (motivo == null || motivo.isBlank() || motivo.length() > 500) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El motivo es obligatorio (máx 500 caracteres)");
        }
        LocalDate fecha;
        try { fecha = LocalDate.parse(fechaStr); }
        catch (Exception e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Fecha inválida"); }

        String nombreArchivo = null;
        if (archivo != null && !archivo.isEmpty()) {
            if (archivo.getSize() > 10_000_000) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El archivo no debe superar 10 MB");
            }
            nombreArchivo = archivoStorageService.guardar(archivo, documentosDir);
        }

        jdbc.update("INSERT INTO BOM_CATALOGO.JUSTIFICACIONES " +
                "(CODIGO_ESTUDIANTE, FECHA, MOTIVO, ARCHIVO_NOMBRE, ESTADO) " +
                "VALUES (?, ?, ?, ?, 'PENDIENTE')",
                codigo, java.sql.Date.valueOf(fecha), motivo.trim(), nombreArchivo);
    }

    @Transactional
    public void revisar(long id, String estado, String revisor, String comentario) {
        int filas = jdbc.update(
                "UPDATE BOM_CATALOGO.JUSTIFICACIONES SET ESTADO = ?, REVISADO_POR = ?, FECHA_REVISION = ?, COMENTARIO = ? " +
                "WHERE ID = ? AND ESTADO = 'PENDIENTE'",
                estado, revisor, java.sql.Timestamp.valueOf(LocalDateTime.now()),
                comentario, id);
        if (filas == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La justificación no existe o ya fue revisada");
        }
    }
}
