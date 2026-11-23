package pe.edu.upeu.bomerp.catalogo.empresa.dto;

public record EmpresaResponse(
    Long id,
    String codigo,
    String nombre,
    String razonSocial,
    String nombreComercial,
    String ruc,
    String email,
    String telefono,
    String direccion,
    String ciudad,
    String rubro,
    String personaContacto,
    String webUrl,
    String codigoConvenio,
    String tipoConvenio,
    java.time.LocalDate fechaInicioConvenio,
    java.time.LocalDate fechaFinConvenio,
    String archivoConvenioUrl,
    Integer vacantesTotales,
    Integer vacantesDisponibles,
    String estado
) {}
