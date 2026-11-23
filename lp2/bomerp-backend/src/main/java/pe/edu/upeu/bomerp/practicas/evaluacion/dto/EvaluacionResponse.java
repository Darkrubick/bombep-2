package pe.edu.upeu.bomerp.practicas.evaluacion.dto;

import java.time.LocalDateTime;
import java.util.List;

public record EvaluacionResponse(Long id, Long practicaId, Long docenteId, LocalDateTime fechaEvaluacion,
                                 Double notaFinal, String condicion, String estado, List<EvaluacionDetalleResponse> detalles) {}