package pe.edu.upeu.bomerp.catalogo.empresa.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EmpresaRequest(
    @Size(max = 20) String codigo,
    @NotBlank @Size(max = 150) String nombre,
    @Size(max = 150) String razonSocial,
    @Size(max = 150) String nombreComercial,
    @Size(max = 20) String ruc,
    @Email @Size(max = 120) String email,
    @Size(max = 30) String telefono,
    @Size(max = 200) String direccion,
    @Size(max = 100) String ciudad,
    @Size(max = 80) String rubro,
    @Size(max = 150) String personaContacto,
    @Size(max = 200) String webUrl,
    @Size(max = 30) String codigoConvenio,
    String tipoConvenio,
    java.time.LocalDate fechaInicioConvenio,
    java.time.LocalDate fechaFinConvenio,
    @Size(max = 500) String archivoConvenioUrl,
    Integer vacantesTotales,
    Integer vacantesDisponibles,
    @NotBlank String estado
) {}
