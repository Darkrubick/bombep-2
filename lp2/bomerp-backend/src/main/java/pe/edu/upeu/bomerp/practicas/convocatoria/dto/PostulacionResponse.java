package pe.edu.upeu.bomerp.practicas.convocatoria.dto;

import java.time.LocalDate;

public record PostulacionResponse(Long id, Long estudianteId, String estudianteNombre, Long convocatoriaId,
                                 LocalDate fechaPostulacion, String estado, String observacion) {}