package pe.edu.upeu.bomerp.practicas.seguimiento.service;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SeguimientoService {
    public record Datos(String codigo, String estudiante, LocalDate fecha, String estado, String observaciones) {}
    public record Registro(long id, String codigo, String estudiante, LocalDate fecha, String estado, String observaciones) {}
    private final JdbcTemplate jdbc;
    public SeguimientoService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Transactional(readOnly = true)
    public List<Registro> listar() {
        return jdbc.query("SELECT ID, CODIGO, ESTUDIANTE, FECHA, ESTADO, OBSERVACIONES FROM BOM_CATALOGO.SEGUIMIENTOS ORDER BY FECHA DESC, ID DESC",
                (rs, n) -> new Registro(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getDate(4).toLocalDate(), rs.getString(5), rs.getString(6)));
    }
    private void validar(Datos d) {
        if (d.codigo() == null || d.codigo().isBlank() || d.codigo().trim().length() > 30 || d.estudiante() == null || d.estudiante().isBlank() || d.estudiante().trim().length() > 150 || d.fecha() == null || d.estado() == null || !List.of("PENDIENTE", "EN_PROGRESO", "COMPLETADO").contains(d.estado()) || (d.observaciones() != null && d.observaciones().length() > 1000))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datos de seguimiento invÃ¡lidos");
    }
    @Transactional
    public void crear(Datos d) {
        validar(d);
        jdbc.update("INSERT INTO BOM_CATALOGO.SEGUIMIENTOS (CODIGO, ESTUDIANTE, FECHA, ESTADO, OBSERVACIONES) VALUES (?, ?, ?, ?, ?)", d.codigo().trim(), d.estudiante().trim(), Date.valueOf(d.fecha()), d.estado(), d.observaciones());
    }
    @Transactional
    public void actualizar(long id, Datos d) {
        validar(d);
        int n = jdbc.update("UPDATE BOM_CATALOGO.SEGUIMIENTOS SET CODIGO=?, ESTUDIANTE=?, FECHA=?, ESTADO=?, OBSERVACIONES=? WHERE ID=?", d.codigo().trim(), d.estudiante().trim(), Date.valueOf(d.fecha()), d.estado(), d.observaciones(), id);
        if (n == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
    @Transactional
    public void eliminar(long id) {
        if (jdbc.update("DELETE FROM BOM_CATALOGO.SEGUIMIENTOS WHERE ID=?", id) == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}
