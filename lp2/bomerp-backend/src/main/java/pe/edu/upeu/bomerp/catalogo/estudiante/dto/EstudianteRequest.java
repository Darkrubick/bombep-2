package pe.edu.upeu.bomerp.catalogo.estudiante.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;

public record EstudianteRequest(
    @Size(max = 30) String codigo,
    @NotBlank @Size(max = 150) String nombre,
    @Size(max = 150) String apellidos,
    @Size(max = 30) String documentoIdentidad,
    @Email @Size(max = 120) String email,
    @Size(max = 30) String telefono,
    Long carreraId,
    Integer cicloActual,
    @NotBlank String estado,
    @Size(max = 60) String password
) {}
