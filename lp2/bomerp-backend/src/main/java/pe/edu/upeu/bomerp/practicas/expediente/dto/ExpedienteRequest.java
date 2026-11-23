package pe.edu.upeu.bomerp.practicas.expediente.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record ExpedienteRequest(
        Long practicaId,
        String codigoExpediente,
        @NotEmpty @Valid List<ExpedienteDetalleRequest> detalles) {}