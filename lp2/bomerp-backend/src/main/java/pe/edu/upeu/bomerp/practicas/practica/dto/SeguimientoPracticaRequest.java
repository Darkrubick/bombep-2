package pe.edu.upeu.bomerp.practicas.practica.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record SeguimientoPracticaRequest(
    LocalDate fecha,
    @NotBlank String estado,
    String observaciones,
    String supervisor
) {}