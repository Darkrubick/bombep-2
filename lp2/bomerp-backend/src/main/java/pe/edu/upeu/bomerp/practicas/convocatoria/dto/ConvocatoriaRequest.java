package pe.edu.upeu.bomerp.practicas.convocatoria.dto;

import java.time.LocalDate;

public record ConvocatoriaRequest(String titulo, String descripcion, Long empresaId,
                                  LocalDate fechaInicio, LocalDate fechaFin, String estado) {}