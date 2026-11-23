package pe.edu.upeu.bomerp.practicas.practica.dto;

import jakarta.validation.constraints.NotBlank;

public record DocumentoPracticaRequest(
    @NotBlank String nombre,
    String descripcion,
    String estado
) {}