package pe.edu.upeu.bomerp.practicas.evaluacion.docente;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DocenteEvaluacionService {
    public record Detalle(long criterioId, BigDecimal puntaje, String comentarios) {}
    public record Existente(long id, long criterioId, String evaluadorRol, BigDecimal puntaje, String comentarios, java.time.LocalDateTime fecha) {}

    private final JdbcTemplate jdbc;

    @Transactional(readOnly = true)
    public List<Existente> listar(long practicaId) {
        return jdbc.query("SELECT ID, CRITERIO_ID, EVALUADOR_ROL, PUNTaje_OBTENIDO, COMENTARIOS, FECHA_EVALUACION FROM BOM_CATALOGO.PRACTICA_EVALUACIONES WHERE PRACTICA_ID=?", (rs, n) ->
            new Existente(rs.getLong(1), rs.getLong(2), rs.getString(3), rs.getBigDecimal(4), rs.getString(5),
                rs.getTimestamp(6) == null ? null : rs.getTimestamp(6).toLocalDateTime()), practicaId);
    }

    @Transactional
    public void guardar(long practicaId, List<Detalle> detalles) {
        for (Detalle d : detalles) {
            // upsert
            Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM BOM_CATALOGO.PRACTICA_EVALUACIONES WHERE PRACTICA_ID=? AND CRITERIO_ID=? AND EVALUADOR_ROL='DOCENTE'", Integer.class, practicaId, d.criterioId());
            if (count != null && count > 0) {
                jdbc.update("UPDATE BOM_CATALOGO.PRACTICA_EVALUACIONES SET PUNTaje_OBTENIDO=?, COMENTARIOS=?, FECHA_EVALUACION=CURRENT_TIMESTAMP WHERE PRACTICA_ID=? AND CRITERIO_ID=? AND EVALUADOR_ROL='DOCENTE'",
                    d.puntaje(), d.comentarios(), practicaId, d.criterioId());
            } else {
                jdbc.update("INSERT INTO BOM_CATALOGO.PRACTICA_EVALUACIONES (PRACTICA_ID, CRITERIO_ID, EVALUADOR_ROL, PUNTaje_OBTENIDO, COMENTARIOS) VALUES (?,?, 'DOCENTE', ?, ?)",
                    practicaId, d.criterioId(), d.puntaje(), d.comentarios());
            }
        }
    }

    @Transactional
    public void cerrarPractica(long practicaId) {
        jdbc.update("UPDATE BOM_CATALOGO.PRACTICAS SET ESTADO='FINALIZADA' WHERE ID=?", practicaId);
    }
}