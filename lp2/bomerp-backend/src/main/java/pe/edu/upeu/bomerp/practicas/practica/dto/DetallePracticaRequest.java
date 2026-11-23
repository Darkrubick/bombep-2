package pe.edu.upeu.bomerp.practicas.practica.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DetallePracticaRequest(
    @NotNull Long recursoId,
    @NotNull @Positive Integer cantidad
) {}