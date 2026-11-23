package pe.edu.upeu.bomerp.catalogo.carrera.dto;

public record CarreraResponse(
    Long id,
    String nombre,
    String codigo,
    String descripcion,
    String facultad,
    Integer horasTotalesGraduacion,
    String estado
) {}