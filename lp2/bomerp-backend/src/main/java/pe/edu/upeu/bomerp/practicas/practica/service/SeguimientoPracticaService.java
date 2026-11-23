package pe.edu.upeu.bomerp.practicas.practica.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.upeu.bomerp.practicas.practica.dto.SeguimientoPracticaRequest;
import pe.edu.upeu.bomerp.practicas.practica.dto.SeguimientoPracticaResponse;
import pe.edu.upeu.bomerp.practicas.practica.entity.SeguimientoPractica;
import pe.edu.upeu.bomerp.practicas.practica.entity.Practica;
import pe.edu.upeu.bomerp.practicas.practica.repository.SeguimientoPracticaRepository;
import pe.edu.upeu.bomerp.practicas.practica.repository.PracticaRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SeguimientoPracticaService {

    private final SeguimientoPracticaRepository repository;
    private final PracticaRepository practicaRepository;

    @Transactional(readOnly = true)
    public List<SeguimientoPracticaResponse> listar(Long practicaId) {
        return repository.findByPracticaId(practicaId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public SeguimientoPracticaResponse crear(Long practicaId, SeguimientoPracticaRequest request) {
        Practica practica = practicaRepository.findById(practicaId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Practica no encontrada"));
        SeguimientoPractica s = new SeguimientoPractica();
        s.setPractica(practica);
        s.setFecha(request.fecha() == null ? LocalDate.now() : request.fecha());
        s.setEstado(request.estado());
        s.setObservaciones(request.observaciones());
        s.setSupervisor(request.supervisor());
        return toResponse(repository.save(s));
    }

    @Transactional
    public void eliminar(Long id) {
        repository.deleteById(id);
    }

    private SeguimientoPracticaResponse toResponse(SeguimientoPractica s) {
        return new SeguimientoPracticaResponse(s.getId(), s.getPractica().getId(), s.getFecha(), s.getEstado(),
            s.getObservaciones(), s.getSupervisor());
    }
}