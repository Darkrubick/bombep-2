package pe.edu.upeu.bomerp.catalogo.docente.dto;

public record DocenteResponse(
    Long id,
    String codigo,
    String nombre,
    String apellidos,
    String documentoIdentidad,
    String email,
    String telefono,
    Long carreraId,
    String carreraNombre,
    String estado
) {}
