package pe.edu.upeu.bomerp.practicas.evaluacion.estudiante;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EvaluacionEstudianteService {
    public record Registro(long id, long practicaId, long criterioId, String criterioNombre, String evaluadorRol,
                           java.math.BigDecimal puntajeObtenido, String comentarios, java.time.LocalDateTime fechaEvaluacion) {}

    private final JdbcTemplate jdbc;
    public EvaluacionEstudianteService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Transactional(readOnly = true)
    public List<Registro> listar(long practicaId) {
        return jdbc.query("""
            SELECT pe.ID, pe.PRACTICA_ID, pe.CRITERIO_ID, ce.NOMBRE_CRITERIO, pe.EVALUADOR_ROL, pe.PUNTaje_OBTENIDO, pe.COMENTARIOS, pe.FECHA_EVALUACION
            FROM BOM_CATALOGO.PRACTICA_EVALUACIONES pe
            LEFT JOIN BOM_CATALOGO.CRITERIO_EVALUACION ce ON ce.ID = pe.CRITERIO_ID
            WHERE pe.PRACTICA_ID = ?
            ORDER BY pe.EVALUADOR_ROL, ce.NOMBRE_CRITERIO
            """, (rs, n) -> new Registro(
                rs.getLong(1), rs.getLong(2), rs.getLong(3), rs.getString(4), rs.getString(5),
                rs.getBigDecimal(6), rs.getString(7),
                rs.getTimestamp(8) == null ? null : rs.getTimestamp(8).toLocalDateTime()
            ), practicaId);
    }
}