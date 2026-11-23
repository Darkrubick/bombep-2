package pe.edu.upeu.bomerp.catalogo.modalidad.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ModalidadPracticaRequest(
    @NotBlank @Size(max = 100) String nombre,
    @Size(max = 500) String descripcion,
    Integer horasMinimasRequeridas,
    @NotBlank String estado
) {}