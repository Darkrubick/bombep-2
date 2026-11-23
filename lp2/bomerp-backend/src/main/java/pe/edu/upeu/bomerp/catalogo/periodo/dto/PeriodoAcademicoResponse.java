package pe.edu.upeu.bomerp.catalogo.periodo.dto;

import java.time.LocalDate;

public record PeriodoAcademicoResponse(
    Long id,
    String codigo,
    String nombre,
    LocalDate fechaInicio,
    LocalDate fechaFin,
    Boolean esActual,
    String estado
) {}