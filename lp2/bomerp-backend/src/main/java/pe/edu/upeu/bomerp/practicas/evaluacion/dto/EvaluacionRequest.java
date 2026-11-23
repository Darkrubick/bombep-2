package pe.edu.upeu.bomerp.practicas.evaluacion.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record EvaluacionRequest(
        @NotNull Long practicaId,
        @NotEmpty List<@Valid EvaluacionDetalleRequest> detalles) {}