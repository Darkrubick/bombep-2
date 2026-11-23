package pe.edu.upeu.bomerp.asistencia.service;

import java.io.IOException;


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
public class AsistenciaService {
    private final JdbcTemplate jdbc;
    private final pe.edu.upeu.bomerp.auditoria.service.AuditoriaService auditoriaService;
    private final pe.edu.upeu.bomerp.practicas.PracticaHorasApi practicaService;

    @Value("${bomerp.fotos.dir:../Fotos}")
    private String fotosDir;

    private final ArchivoStorageService archivoStorageService;

    public AsistenciaService(JdbcTemplate jdbc, pe.edu.upeu.bomerp.auditoria.service.AuditoriaService auditoriaService, pe.edu.upeu.bomerp.practicas.PracticaHorasApi practicaService, ArchivoStorageService archivoStorageService) {
        this.jdbc = jdbc;
        this.auditoriaService = auditoriaService;
        this.practicaService = practicaService;
        this.archivoStorageService = archivoStorageService;
    }

    public record Registro(long id, String codigo, String estudiante, String estado,
                           LocalDateTime fecha, String estadoAprobacion,
                           String revisadoPor, LocalDateTime fechaRevision) {}
    public record Foto(byte[] datos, String tipo) {}
    public record ReporteEstudiante(String codigo, String estudiante, long total,
                                    long presente, long tardanza, long ausente,
                                    long aprobadas, long pendientes, long rechazadas,
                                    double porcentajeAsistencia) {}

    private static final String SELECT_COLS =
            "ID, CODIGO, ESTUDIANTE, ESTADO, FECHA, ESTADO_APROBACION, REVISADO_POR, FECHA_REVISION";

    private Registro mapear(java.sql.ResultSet rs) throws java.sql.SQLException {
        java.sql.Timestamp rev = rs.getTimestamp("FECHA_REVISION");
        return new Registro(
                rs.getLong("ID"), rs.getString("CODIGO"), rs.getString("ESTUDIANTE"),
                rs.getString("ESTADO"), rs.getTimestamp("FECHA").toLocalDateTime(),
                rs.getString("ESTADO_APROBACION"), rs.getString("REVISADO_POR"),
                rev == null ? null : rev.toLocalDateTime());
    }

    @Transactional(readOnly = true)
    public List<Registro> listar() {
        return listar(null);
    }

    @Transactional(readOnly = true)
    public List<Registro> listar(Long docenteId) {
        if (docenteId == null) {
            return jdbc.query("SELECT " + SELECT_COLS + " FROM BOM_CATALOGO.ASISTENCIAS ORDER BY FECHA DESC, ID DESC",
                    (rs, n) -> mapear(rs));
        }
        return jdbc.query("SELECT " + SELECT_COLS + " FROM BOM_CATALOGO.ASISTENCIAS a WHERE EXISTS (SELECT 1 FROM BOM_CATALOGO.ESTUDIANTES e JOIN BOM_CATALOGO.PRACTICAS p ON p.ESTUDIANTE_ID = e.ID WHERE e.CODIGO = a.CODIGO AND p.DOCENTE_ID = ?) ORDER BY FECHA DESC, ID DESC",
                (rs, n) -> mapear(rs), docenteId);
    }

    @Transactional(readOnly = true)
    public List<Registro> listarPorCodigo(String codigo) {
        return jdbc.query("SELECT " + SELECT_COLS + " FROM BOM_CATALOGO.ASISTENCIAS WHERE CODIGO = ? ORDER BY FECHA DESC, ID DESC",
                (rs, n) -> mapear(rs), codigo);
    }

    @Transactional(readOnly = true)
    public List<ReporteEstudiante> reportePorEstudiante() {
        return reportePorEstudiante(null);
    }

    @Transactional(readOnly = true)
    public List<ReporteEstudiante> reportePorEstudiante(Long docenteId) {
        String filtro = (docenteId == null) ? "" :
            "WHERE EXISTS (SELECT 1 FROM BOM_CATALOGO.ESTUDIANTES e JOIN BOM_CATALOGO.PRACTICAS p ON p.ESTUDIANTE_ID = e.ID WHERE e.CODIGO = a.CODIGO AND p.DOCENTE_ID = ?) ";
        String sql = "SELECT CODIGO, " +
                "       MAX(ESTUDIANTE) AS ESTUDIANTE, " +
                "       COUNT(*) AS TOTAL, " +
                "       SUM(CASE WHEN ESTADO = 'PRESENTE' THEN 1 ELSE 0 END) AS PRESENTE, " +
                "       SUM(CASE WHEN ESTADO = 'TARDANZA' THEN 1 ELSE 0 END) AS TARDANZA, " +
                "       SUM(CASE WHEN ESTADO = 'AUSENTE'  THEN 1 ELSE 0 END) AS AUSENTE, " +
                "       SUM(CASE WHEN ESTADO_APROBACION = 'APROBADA'  THEN 1 ELSE 0 END) AS APROBADAS, " +
                "       SUM(CASE WHEN ESTADO_APROBACION = 'PENDIENTE' THEN 1 ELSE 0 END) AS PENDIENTES, " +
                "       SUM(CASE WHEN ESTADO_APROBACION = 'RECHAZADA' THEN 1 ELSE 0 END) AS RECHAZADAS, " +
                "       SUM(CASE WHEN ESTADO_APROBACION = 'APROBADA' AND ESTADO IN ('PRESENTE','TARDANZA') THEN 1 ELSE 0 END) AS APROBADAS_PRESENTE " +
                "FROM BOM_CATALOGO.ASISTENCIAS a " +
                filtro +
                "GROUP BY CODIGO " +
                "ORDER BY ESTUDIANTE";
        return jdbc.query(sql, (rs, n) -> {
                    long total = rs.getLong("TOTAL");
                    long presente = rs.getLong("PRESENTE");
                    long tardanza = rs.getLong("TARDANZA");
                    long aprobadas = rs.getLong("APROBADAS");
                    long aprobadasPresente = rs.getLong("APROBADAS_PRESENTE");
                    double pct = aprobadas == 0 ? 0.0 : Math.round(aprobadasPresente * 1000.0 / aprobadas) / 10.0;
                    return new ReporteEstudiante(
                        rs.getString("CODIGO"), rs.getString("ESTUDIANTE"),
                        total, presente, tardanza, rs.getLong("AUSENTE"),
                        aprobadas, rs.getLong("PENDIENTES"), rs.getLong("RECHAZADAS"),
                        pct);
                }, docenteId == null ? new Object[]{} : new Object[]{docenteId});
    }

    @Transactional(readOnly = true)
    public List<Registro> listarPendientes() {
        return listarPendientes(null);
    }

    @Transactional(readOnly = true)
    public List<Registro> listarPendientes(Long docenteId) {
        if (docenteId == null) {
            return jdbc.query("SELECT " + SELECT_COLS + " FROM BOM_CATALOGO.ASISTENCIAS WHERE ESTADO_APROBACION = 'PENDIENTE' ORDER BY FECHA DESC, ID DESC",
                    (rs, n) -> mapear(rs));
        }
        return jdbc.query("SELECT " + SELECT_COLS + " FROM BOM_CATALOGO.ASISTENCIAS a WHERE ESTADO_APROBACION = 'PENDIENTE' AND EXISTS (SELECT 1 FROM BOM_CATALOGO.ESTUDIANTES e JOIN BOM_CATALOGO.PRACTICAS p ON p.ESTUDIANTE_ID = e.ID WHERE e.CODIGO = a.CODIGO AND p.DOCENTE_ID = ?) ORDER BY FECHA DESC, ID DESC",
                (rs, n) -> mapear(rs), docenteId);
    }

    @Transactional
    public void registrar(String codigo, String estudiante, String estado, MultipartFile foto) throws IOException {
        Integer activas = jdbc.queryForObject(
            "SELECT COUNT(*) FROM BOM_CATALOGO.PRACTICAS p JOIN BOM_CATALOGO.ESTUDIANTES e ON e.ID = p.ESTUDIANTE_ID WHERE e.CODIGO = ? AND p.ESTADO = 'EN_CURSO'",
            Integer.class, codigo == null ? null : codigo.trim());
        if (activas == null || activas == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El estudiante no tiene una practica en curso");
        }
        if (codigo == null || codigo.isBlank() || codigo.trim().length() > 30 || estudiante == null || estudiante.isBlank()
                || estudiante.trim().length() > 150 || !List.of("PRESENTE", "TARDANZA", "AUSENTE").contains(estado)
                || foto == null || foto.isEmpty() || foto.getSize() > 5_000_000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datos inválidos o foto superior a 5 MB");
        }
        byte[] bytes = foto.getBytes();
        String tipo;
        if (bytes.length >= 3 && (bytes[0] & 255) == 255 && (bytes[1] & 255) == 216 && (bytes[2] & 255) == 255) tipo = "image/jpeg";
        else if (bytes.length >= 8 && (bytes[0] & 255) == 137 && bytes[1] == 80 && bytes[2] == 78 && bytes[3] == 71 && bytes[4] == 13 && bytes[5] == 10 && bytes[6] == 26 && bytes[7] == 10) tipo = "image/png";
        else throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La foto debe ser JPEG o PNG");

        String nombreArchivo = archivoStorageService.guardar(foto, fotosDir);

        jdbc.update("INSERT INTO BOM_CATALOGO.ASISTENCIAS (CODIGO, ESTUDIANTE, ESTADO, FECHA, FOTO_TIPO, FOTO_NOMBRE, ESTADO_APROBACION) VALUES (?, ?, ?, ?, ?, ?, 'PENDIENTE')",
                codigo.trim(), estudiante.trim(), estado, java.sql.Timestamp.valueOf(LocalDateTime.now()), tipo, nombreArchivo);
    }

    @Transactional
    public void revisar(long id, String nuevoEstado, String revisor) {
        if (!List.of("APROBADA", "RECHAZADA").contains(nuevoEstado)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado de aprobación inválido");
        }
        int filas = jdbc.update(
                "UPDATE BOM_CATALOGO.ASISTENCIAS SET ESTADO_APROBACION = ?, REVISADO_POR = ?, FECHA_REVISION = ? " +
                "WHERE ID = ? AND ESTADO_APROBACION = 'PENDIENTE'",
                nuevoEstado, revisor, java.sql.Timestamp.valueOf(LocalDateTime.now()), id);
        if (filas == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La asistencia no existe o ya fue revisada");
        }
        if ("APROBADA".equals(nuevoEstado)) {
            try {
                String codigo = jdbc.queryForObject("SELECT CODIGO FROM BOM_CATALOGO.ASISTENCIAS WHERE ID = ?", String.class, id);
                String estado = jdbc.queryForObject("SELECT ESTADO FROM BOM_CATALOGO.ASISTENCIAS WHERE ID = ?", String.class, id);
                double horas = "PRESENTE".equals(estado) ? 8.0 : ("TARDANZA".equals(estado) ? 4.0 : 0.0);
                if (horas > 0 && codigo != null) {
                    Long practicaId = practicaService.obtenerPracticaActivaIdPorCodigo(codigo);
                    if (practicaId != null) {
                        practicaService.sumarHoras(practicaId, horas);
                    }
                }
            } catch (Exception ignored) {}
        }
        auditoriaService.registrar(revisor, nuevoEstado.equals("APROBADA") ? "APROBAR_ASISTENCIA" : "RECHAZAR_ASISTENCIA",
                "ASISTENCIA", id, "Asistencia " + id + " -> " + nuevoEstado);
    }

    @Transactional(readOnly = true)
    public Foto foto(long id) {
        String nombre = jdbc.query("SELECT FOTO_NOMBRE, FOTO_TIPO FROM BOM_CATALOGO.ASISTENCIAS WHERE ID = ?",
                rs -> { if (!rs.next()) throw new ResponseStatusException(HttpStatus.NOT_FOUND); return rs.getString(1); }, id);
        String tipo = jdbc.query("SELECT FOTO_TIPO FROM BOM_CATALOGO.ASISTENCIAS WHERE ID = ?", rs -> rs.next() ? rs.getString(1) : null, id);
        if (nombre == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        try {
            byte[] bytes = archivoStorageService.leer(fotosDir, nombre);
            return new Foto(bytes, tipo);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Foto no encontrada en disco");
        }
    }
}
