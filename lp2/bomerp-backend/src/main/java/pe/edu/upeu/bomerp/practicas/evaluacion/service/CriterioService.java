package pe.edu.upeu.bomerp.practicas.evaluacion.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.upeu.bomerp.catalogo.modalidad.dto.ModalidadPracticaResponse;
import pe.edu.upeu.bomerp.catalogo.modalidad.service.ModalidadPracticaService;
import pe.edu.upeu.bomerp.practicas.evaluacion.entity.CriterioEvaluacion;
import pe.edu.upeu.bomerp.practicas.evaluacion.repository.CriterioRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CriterioService {
    public record Request(String codigo, String nombre, String nombreCriterio, String descripcion, Long modalidadId,
                          String evaluadorRol, BigDecimal puntajeMaximo, BigDecimal pesoPorcentual, String estado) {}
    public record Response(Long id, String codigo, String nombre, String nombreCriterio, String descripcion, Long modalidadId,
                           String modalidadNombre, String evaluadorRol, BigDecimal puntajeMaximo, BigDecimal pesoPorcentual, String estado) {}

    private final CriterioRepository repository;
    private final ModalidadPracticaService modalidadService;

    @Transactional(readOnly = true)
    public List<Response> listar() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Response obtener(Long id) { return toResponse(buscar(id)); }

    private CriterioEvaluacion buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Criterio no encontrado"));
    }

    @Transactional
    public Response crear(Request r) {
        validarPeso(r, null);
        CriterioEvaluacion c = new CriterioEvaluacion();
        aplicar(c, r);
        return toResponse(repository.save(c));
    }

    @Transactional
    public Response actualizar(Long id, Request r) {
        validarPeso(r, id);
        CriterioEvaluacion c = buscar(id);
        aplicar(c, r);
        return toResponse(repository.save(c));
    }

    private void validarPeso(Request r, Long excludeId) {
        if (r.modalidadId() == null || r.pesoPorcentual() == null) return;
        java.math.BigDecimal total = r.pesoPorcentual();
        for (CriterioEvaluacion c : repository.findByModalidadIdAndEvaluadorRol(r.modalidadId(), r.evaluadorRol())) {
            if (excludeId != null && excludeId.equals(c.getId())) continue;
            if (c.getPesoPorcentual() != null) total = total.add(c.getPesoPorcentual());
        }
        if (total.compareTo(new java.math.BigDecimal("100")) > 0) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "La suma de pesos supera el 100%");
        }
    }

    @Transactional
    public void eliminar(Long id) { repository.deleteById(id); }

    private void aplicar(CriterioEvaluacion c, Request r) {
        c.setCodigo(r.codigo());
        c.setNombre(r.nombre());
        c.setNombreCriterio(r.nombreCriterio());
        c.setDescripcion(r.descripcion());
        c.setModalidadId(r.modalidadId());
        c.setEvaluadorRol(r.evaluadorRol());
        c.setPuntajeMaximo(r.puntajeMaximo());
        c.setPesoPorcentual(r.pesoPorcentual());
        c.setEstado(r.estado() == null ? "ACTIVO" : r.estado());
    }

    private Response toResponse(CriterioEvaluacion c) {
        String modalidadNombre = null;
        if (c.getModalidadId() != null) {
            try { modalidadNombre = modalidadService.obtener(c.getModalidadId()).nombre(); } catch (Exception ignored) {}
        }
        return new Response(
            c.getId(), c.getCodigo(), c.getNombre(), c.getNombreCriterio(), c.getDescripcion(),
            c.getModalidadId(), modalidadNombre, c.getEvaluadorRol(), c.getPuntajeMaximo(), c.getPesoPorcentual(), c.getEstado()
        );
    }
}