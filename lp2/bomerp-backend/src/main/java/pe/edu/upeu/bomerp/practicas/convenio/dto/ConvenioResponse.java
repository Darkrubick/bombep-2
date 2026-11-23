package pe.edu.upeu.bomerp.practicas.convenio.dto;

import java.time.LocalDate;

public record ConvenioResponse(
    Long id,
    String codigoConvenio,
    Long empresaId,
    String empresaNombre,
    String tipoConvenio,
    LocalDate fechaInicio,
    LocalDate fechaVencimiento,
    String archivoUrl,
    String estado
) {}