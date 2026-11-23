package pe.edu.upeu.bomerp.practicas.evaluacion.service;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.upeu.bomerp.practicas.evaluacion.dto.EvaluacionDetalleRequest;
import pe.edu.upeu.bomerp.practicas.evaluacion.dto.EvaluacionDetalleResponse;
import pe.edu.upeu.bomerp.practicas.evaluacion.dto.EvaluacionRequest;
import pe.edu.upeu.bomerp.practicas.evaluacion.dto.EvaluacionResponse;
import pe.edu.upeu.bomerp.practicas.evaluacion.entity.EvaluacionDetalle;
import pe.edu.upeu.bomerp.practicas.evaluacion.entity.EvaluacionPractica;
import pe.edu.upeu.bomerp.practicas.evaluacion.repository.EvaluacionRepository;
import pe.edu.upeu.bomerp.practicas.practica.service.PracticaService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EvaluacionService {

    private final EvaluacionRepository repository;
    private final PracticaService practicaService;
    private final pe.edu.upeu.bomerp.auditoria.service.AuditoriaService auditoriaService;

    @Transactional(readOnly = true)
    public List<EvaluacionResponse> listar() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EvaluacionResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Transactional
    public EvaluacionResponse crear(Long docenteId, EvaluacionRequest r) {
        return guardar(null, docenteId, r, true);
    }

    @Transactional
    public EvaluacionResponse actualizar(Long id, EvaluacionRequest r) {
        EvaluacionPractica existente = buscar(id);
        if ("CERRADA".equalsIgnoreCase(existente.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La evaluación está cerrada y no puede editarse");
        }
        return guardar(id, existente.getDocenteId(), r, false);
    }

    private EvaluacionResponse guardar(Long id, Long docenteId, EvaluacionRequest r, boolean nuevo) {
        if (r.detalles() == null || r.detalles().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe incluir al menos un criterio");
        }
        double sumaPesos = r.detalles().stream().mapToDouble(d -> d.peso() == null ? 0 : d.peso()).sum();
        if (Math.abs(sumaPesos - 100.0) > 0.001) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La suma de pesos debe ser 100");
        }

        EvaluacionPractica e = nuevo ? new EvaluacionPractica() : buscar(id);
        if (nuevo) {
            e.setPracticaId(r.practicaId());
            e.setDocenteId(docenteId);
            e.setFechaEvaluacion(LocalDateTime.now());
            e.setEstado("REGISTRADA");
            repository.save(e);
        } else {
            e.getDetalles().clear();
            repository.saveAndFlush(e);
        }

        double notaFinal = 0.0;
        for (EvaluacionDetalleRequest d : r.detalles()) {
            if (d.puntajeObtenido() == null || d.puntajeObtenido() < 0 || d.puntajeObtenido() > 20) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Puntaje fuera de rango");
            }
            // unique criterio check
            long dup = e.getDetalles().stream().filter(x -> d.criterioId().equals(x.getCriterioId())).count();
            if (dup > 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Criterio duplicado en la evaluación");
            }
            EvaluacionDetalle det = new EvaluacionDetalle();
            det.setEvaluacion(e);
            det.setCriterioId(d.criterioId());
            det.setPeso(d.peso());
            det.setPuntajeObtenido(d.puntajeObtenido());
            double ponderado = d.puntajeObtenido() * (d.peso() / 100.0);
            det.setPuntajePonderado(ponderado);
            det.setComentario(d.comentario());
            e.getDetalles().add(det);
            notaFinal += ponderado;
        }
        e.setNotaFinal(Math.round(notaFinal * 100.0) / 100.0);
        e.setCondicion(e.getNotaFinal() >= 13 ? "APROBADO" : "DESAPROBADO");

        repository.save(e);

        if (e.getNotaFinal() >= 13) {
            try {
                practicaService.finalizar(r.practicaId());
            } catch (Exception ex) {
                // no bloquear
            }
        }

        auditoriaService.registrar("docente", e.getNotaFinal() >= 13 ? "REGISTRAR_EVALUACION_APROBADA" : "REGISTRAR_EVALUACION",
                "EVALUACION", e.getId(), "Practica " + r.practicaId() + " nota " + e.getNotaFinal());
        return toResponse(e);
    }

    @Transactional
    public EvaluacionResponse cerrar(Long id) {
        EvaluacionPractica e = buscar(id);
        e.setEstado("CERRADA");
        repository.save(e);
        auditoriaService.registrar("docente", "CERRAR_EVALUACION", "EVALUACION", id, "Evaluacion cerrada");
        return toResponse(e);
    }

    @Transactional
    public EvaluacionResponse anular(Long id) {
        EvaluacionPractica e = buscar(id);
        e.setEstado("ANULADA");
        repository.save(e);
        auditoriaService.registrar("docente", "ANULAR_EVALUACION", "EVALUACION", id, "Evaluacion anulada");
        return toResponse(e);
    }

    private EvaluacionPractica buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evaluacion no encontrada"));
    }

    private EvaluacionResponse toResponse(EvaluacionPractica e) {
        List<EvaluacionDetalleResponse> detalles = e.getDetalles().stream().map(d -> new EvaluacionDetalleResponse(
                d.getId(), d.getCriterioId(), d.getPeso(), d.getPuntajeObtenido(), d.getPuntajePonderado(), d.getComentario())).toList();
        return new EvaluacionResponse(e.getId(), e.getPracticaId(), e.getDocenteId(), e.getFechaEvaluacion(),
                e.getNotaFinal(), e.getCondicion(), e.getEstado(), detalles);
    }
}