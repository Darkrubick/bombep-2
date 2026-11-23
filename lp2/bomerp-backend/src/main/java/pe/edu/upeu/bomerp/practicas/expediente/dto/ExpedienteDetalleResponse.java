package pe.edu.upeu.bomerp.practicas.expediente.dto;

public record ExpedienteDetalleResponse(Long id, Long tipoDocumentoId, String archivoUrl, Double pesoPorcentual,
                                       String estadoItem, String observacionDocente) {}