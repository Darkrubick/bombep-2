package pe.edu.upeu.bomerp.catalogo.supervisor.dto;

public record SupervisorEmpresaResponse(
    Long id,
    String usuarioId,
    Long empresaId,
    String empresaNombre,
    String nombres,
    String apellidos,
    String cargo,
    String correoCorporativo,
    String telefono,
    String estado
) {}