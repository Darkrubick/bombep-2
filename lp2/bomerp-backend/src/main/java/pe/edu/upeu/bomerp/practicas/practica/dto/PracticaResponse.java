package pe.edu.upeu.bomerp.practicas.practica.dto;

import pe.edu.upeu.bomerp.practicas.practica.entity.EstadoPractica;

import java.time.LocalDate;
import java.util.List;

public record PracticaResponse(
    Long id,
    Long estudianteId,
    String estudianteNombre,
    Long carreraId,
    String carreraNombre,
    Long empresaId,
    String empresaNombre,
    Long docenteId,
    String docenteNombre,
    Long docenteSupervisorId,
    String docenteSupervisorNombre,
    Long docenteSeguimientoId,
    String docenteSeguimientoNombre,
    LocalDate fechaInicio,
    LocalDate fechaFin,
    EstadoPractica estado,
    String supervisor,
    String observaciones,
    String etapa,
    Integer horasRequeridas,
    Integer horasAcumuladas,
    List<DetallePracticaResponse> detalles
) {}
