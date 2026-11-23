package pe.edu.upeu.bomerp.practicas;

public interface PracticaHorasApi {
    void sumarHoras(Long practicaId, double horas);
    Long obtenerPracticaActivaIdPorCodigo(String codigo);
}