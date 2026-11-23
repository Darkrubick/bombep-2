package pe.edu.upeu.bomerp.catalogo.carrera.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CarreraRequest(
    @NotBlank @Size(max = 100) String nombre,
    @Size(max = 20) String codigo,
    @Size(max = 200) String descripcion,
    @Size(max = 150) String facultad,
    Integer horasTotalesGraduacion,
    @NotBlank String estado
) {}