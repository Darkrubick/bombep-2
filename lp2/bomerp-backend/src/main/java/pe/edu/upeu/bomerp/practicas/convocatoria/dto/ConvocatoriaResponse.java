package pe.edu.upeu.bomerp.practicas.convocatoria.dto;

import java.time.LocalDate;
import java.util.List;

public record ConvocatoriaResponse(Long id, String titulo, String descripcion, Long empresaId,
                                   LocalDate fechaInicio, LocalDate fechaFin, String estado,
                                   List<ConvocatoriaCarreraResponse> carreras) {}