package pe.edu.upeu.bomerp.practicas.convocatoria.dto;

public record ConvocatoriaCarreraResponse(Long id, Long convocatoriaId, Long carreraId, String carreraNombre,
                                          Integer vacantesPorCarrera, Integer cicloMinimo) {}