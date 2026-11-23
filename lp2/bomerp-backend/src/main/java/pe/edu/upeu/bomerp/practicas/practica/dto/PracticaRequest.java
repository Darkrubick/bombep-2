package pe.edu.upeu.bomerp.practicas.practica.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record PracticaRequest(
    @NotNull Long estudianteId,
    @NotNull Long carreraId,
    Long periodoId,
    Long modalidadId,
    Long empresaId,
    Long docenteId,
    Long docenteSupervisorId,
    Long docenteSeguimientoId,
    Boolean mismoDocenteDual,
    @NotNull LocalDate fechaInicio,
    LocalDate fechaFin,
    String supervisor,
    String observaciones,
    String etapa,
    Integer horasRequeridas,
    List<@Valid DetallePracticaRequest> detalles
) {}
