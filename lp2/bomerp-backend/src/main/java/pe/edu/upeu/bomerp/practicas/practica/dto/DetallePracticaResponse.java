package pe.edu.upeu.bomerp.practicas.practica.dto;

import java.time.LocalDateTime;

public record DetallePracticaResponse(
    Long id,
    Long recursoId,
    Integer cantidad,
    LocalDateTime fechaAsignacion,
    LocalDateTime fechaDevolucion,
    String estado,
    String observacion
) {}