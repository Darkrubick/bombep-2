package pe.edu.upeu.bomerp.catalogo.periodo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record PeriodoAcademicoRequest(
    @Size(max = 30) String codigo,
    @NotBlank @Size(max = 150) String nombre,
    java.time.LocalDate fechaInicio,
    java.time.LocalDate fechaFin,
    Boolean esActual,
    @NotBlank String estado
) {}