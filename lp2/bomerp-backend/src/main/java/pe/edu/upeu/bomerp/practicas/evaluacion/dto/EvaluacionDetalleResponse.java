package pe.edu.upeu.bomerp.practicas.evaluacion.dto;

public record EvaluacionDetalleResponse(Long id, Long criterioId, Double peso, Double puntajeObtenido,
                                       Double puntajePonderado, String comentario) {}