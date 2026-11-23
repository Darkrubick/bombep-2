package pe.edu.upeu.bomerp.practicas.practica.dto;

import java.time.LocalDate;

public record SeguimientoPracticaResponse(
    Long id,
    Long practicaId,
    LocalDate fecha,
    String estado,
    String observaciones,
    String supervisor
) {}