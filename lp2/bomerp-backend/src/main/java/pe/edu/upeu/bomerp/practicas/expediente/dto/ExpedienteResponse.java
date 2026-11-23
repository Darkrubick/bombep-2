package pe.edu.upeu.bomerp.practicas.expediente.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ExpedienteResponse(Long id, String codigoExpediente, Long practicaId, LocalDateTime fechaCreacion,
                                Integer totalItems, Integer itemsAprobados, Double porcentajeCumplimiento,
                                String estado, List<ExpedienteDetalleResponse> detalles) {}