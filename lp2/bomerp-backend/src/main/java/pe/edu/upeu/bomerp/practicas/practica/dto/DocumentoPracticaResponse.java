package pe.edu.upeu.bomerp.practicas.practica.dto;

import java.time.LocalDateTime;

public record DocumentoPracticaResponse(
    Long id,
    Long practicaId,
    String nombre,
    String descripcion,
    String archivoNombre,
    String estado,
    LocalDateTime fecha
) {}