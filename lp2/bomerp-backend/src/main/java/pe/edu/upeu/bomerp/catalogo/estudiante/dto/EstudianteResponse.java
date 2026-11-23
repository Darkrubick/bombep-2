package pe.edu.upeu.bomerp.catalogo.estudiante.dto;

public record EstudianteResponse(
    Long id,
    String codigo,
    String nombre,
    String apellidos,
    String documentoIdentidad,
    String email,
    String telefono,
    Long carreraId,
    String carreraNombre,
    Integer cicloActual,
    String estado
) {}