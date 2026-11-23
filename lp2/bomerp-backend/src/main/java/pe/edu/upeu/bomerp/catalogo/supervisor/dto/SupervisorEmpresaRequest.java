package pe.edu.upeu.bomerp.catalogo.supervisor.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SupervisorEmpresaRequest(
    Long empresaId,
    @NotBlank @Size(max = 150) String nombres,
    @Size(max = 150) String apellidos,
    @Size(max = 100) String cargo,
    @NotBlank @Email @Size(max = 120) String correoCorporativo,
    @Size(max = 30) String telefono,
    @NotBlank String estado,
    @Size(max = 60) String password
) {}