package pe.edu.upeu.bomerp.practicas.evaluacion.dto;

import jakarta.validation.constraints.NotNull;

public record EvaluacionDetalleRequest(
        @NotNull Long criterioId,
        @NotNull Double peso,
        @NotNull Double puntajeObtenido,
        String comentario) {}