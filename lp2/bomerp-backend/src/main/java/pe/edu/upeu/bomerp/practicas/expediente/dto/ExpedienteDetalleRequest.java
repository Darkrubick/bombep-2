package pe.edu.upeu.bomerp.practicas.expediente.dto;

import jakarta.validation.constraints.NotNull;

public record ExpedienteDetalleRequest(
        @NotNull Long tipoDocumentoId,
        String archivoUrl,
        @NotNull Double pesoPorcentual,
        String estadoItem,
        String observacionDocente) {}