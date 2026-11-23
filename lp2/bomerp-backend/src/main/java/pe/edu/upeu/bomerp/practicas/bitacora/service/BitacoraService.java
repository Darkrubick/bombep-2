package pe.edu.upeu.bomerp.practicas.bitacora.service;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

@Service
public class BitacoraService {
    public record Datos(LocalDate fechaInicioSemana, LocalDate fechaFinSemana, String actividadesRealizadas,
                        String logrosAprendizajes, BigDecimal horasReportadas) {}
    public record Registro(long id, long practicaId, LocalDate fechaInicioSemana, LocalDate fechaFinSemana,
                           String actividadesRealizadas, String logrosAprendizajes, BigDecimal horasReportadas,
                           String estadoRevision, String observacionesDocente, java.time.LocalDateTime fechaRegistro) {}

    private final JdbcTemplate jdbc;
    public BitacoraService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    private Registro map(ResultSet rs) throws SQLException {
        java.sql.Timestamp fr = rs.getTimestamp("FECHA_REGISTRO");
        return new Registro(rs.getLong("ID"), rs.getLong("PRACTICA_ID"),
            rs.getDate("FECHA_INICIO_SEMANA").toLocalDate(), rs.getDate("FECHA_FIN_SEMANA").toLocalDate(),
            rs.getString("ACTIVIDADES_REALIZADAS"), rs.getString("LOGROS_APRENDIZAJES"),
            rs.getBigDecimal("HORAS_REPORTADAS"), rs.getString("ESTADO_REVISION"),
            rs.getString("OBSERVACIONES_DOCENTE"), fr == null ? null : fr.toLocalDateTime());
    }

    @Transactional(readOnly = true)
    public List<Registro> listar(long practicaId) {
        return jdbc.query("SELECT * FROM BOM_CATALOGO.BITACORA_ACTIVIDADES WHERE PRACTICA_ID=? ORDER BY FECHA_INICIO_SEMANA DESC",
            (rs, n) -> map(rs), practicaId);
    }

    @Transactional
    public Registro crear(long practicaId, Datos d) {
        validar(d);
        jdbc.update("INSERT INTO BOM_CATALOGO.BITACORA_ACTIVIDADES (PRACTICA_ID, FECHA_INICIO_SEMANA, FECHA_FIN_SEMANA, ACTIVIDADES_REALIZADAS, LOGROS_APRENDIZAJES, HORAS_REPORTADAS, ESTADO_REVISION) VALUES (?,?,?,?,?,?, 'PENDIENTE')",
            practicaId, java.sql.Date.valueOf(d.fechaInicioSemana()), java.sql.Date.valueOf(d.fechaFinSemana()),
            d.actividadesRealizadas(), d.logrosAprendizajes(), d.horasReportadas());
        Long id = jdbc.queryForObject("SELECT MAX(ID) FROM BOM_CATALOGO.BITACORA_ACTIVIDADES WHERE PRACTICA_ID=?", Long.class, practicaId);
        return obtener(id, practicaId);
    }

    @Transactional(readOnly = true)
    public Registro obtener(long id, long practicaId) {
        List<Registro> l = jdbc.query("SELECT * FROM BOM_CATALOGO.BITACORA_ACTIVIDADES WHERE ID=? AND PRACTICA_ID=?", (rs, n) -> map(rs), id, practicaId);
        if (l.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return l.get(0);
    }

    @Transactional
    public Registro actualizar(long id, long practicaId, Datos d) {
        Registro r = obtener(id, practicaId);
        if (!"PENDIENTE".equals(r.estadoRevision()) && !"OBSERVADO".equals(r.estadoRevision())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se puede editar en este estado");
        }
        validar(d);
        jdbc.update("UPDATE BOM_CATALOGO.BITACORA_ACTIVIDADES SET FECHA_INICIO_SEMANA=?, FECHA_FIN_SEMANA=?, ACTIVIDADES_REALIZADAS=?, LOGROS_APRENDIZAJES=?, HORAS_REPORTADAS=?, ESTADO_REVISION='PENDIENTE' WHERE ID=? AND PRACTICA_ID=?",
            java.sql.Date.valueOf(d.fechaInicioSemana()), java.sql.Date.valueOf(d.fechaFinSemana()),
            d.actividadesRealizadas(), d.logrosAprendizajes(), d.horasReportadas(), id, practicaId);
        return obtener(id, practicaId);
    }

    @Transactional
    public void revisar(long id, long practicaId, String estado, String observaciones) {
        obtener(id, practicaId);
        jdbc.update("UPDATE BOM_CATALOGO.BITACORA_ACTIVIDADES SET ESTADO_REVISION=?, OBSERVACIONES_DOCENTE=? WHERE ID=? AND PRACTICA_ID=?",
            estado, observaciones, id, practicaId);
    }

    @Transactional
    public void eliminar(long id, long practicaId) {
        Registro r = obtener(id, practicaId);
        if (!"PENDIENTE".equals(r.estadoRevision())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se puede eliminar");
        jdbc.update("DELETE FROM BOM_CATALOGO.BITACORA_ACTIVIDADES WHERE ID=? AND PRACTICA_ID=?", id, practicaId);
    }

    private void validar(Datos d) {
        if (d.fechaFinSemana().isBefore(d.fechaInicioSemana())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Fechas invalidas");
    }
}