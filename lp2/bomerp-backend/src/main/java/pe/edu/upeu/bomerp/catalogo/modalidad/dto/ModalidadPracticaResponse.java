package pe.edu.upeu.bomerp.catalogo.modalidad.dto;

public record ModalidadPracticaResponse(
    Long id,
    String nombre,
    String descripcion,
    Integer horasMinimasRequeridas,
    String estado
) {}