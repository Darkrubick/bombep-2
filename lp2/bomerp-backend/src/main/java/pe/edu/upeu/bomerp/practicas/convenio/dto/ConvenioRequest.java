package pe.edu.upeu.bomerp.practicas.convenio.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record ConvenioRequest(
    @Size(max = 30) String codigoConvenio,
    Long empresaId,
    @NotBlank String tipoConvenio,
    LocalDate fechaInicio,
    LocalDate fechaVencimiento,
    @Size(max = 500) String archivoUrl,
    @NotBlank String estado
) {}