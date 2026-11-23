package pe.edu.upeu.bomerp.catalogo.periodo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.upeu.bomerp.catalogo.periodo.dto.PeriodoAcademicoRequest;
import pe.edu.upeu.bomerp.catalogo.periodo.dto.PeriodoAcademicoResponse;
import pe.edu.upeu.bomerp.catalogo.periodo.entity.PeriodoAcademico;
import pe.edu.upeu.bomerp.catalogo.periodo.repository.PeriodoAcademicoRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PeriodoAcademicoService {

    private final PeriodoAcademicoRepository repository;

    private PeriodoAcademicoResponse convertir(PeriodoAcademico p) {
        return new PeriodoAcademicoResponse(
            p.getId(), p.getCodigo(), p.getNombre(), p.getFechaInicio(), p.getFechaFin(),
            p.getEsActual(), p.getEstado()
        );
    }

    @Transactional(readOnly = true)
    public List<PeriodoAcademicoResponse> listar() {
        return repository.findAll().stream().map(this::convertir).toList();
    }

    @Transactional(readOnly = true)
    public PeriodoAcademicoResponse obtener(Long id) { return convertir(buscar(id)); }

    private PeriodoAcademico buscar(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Periodo no encontrado"));
    }

    @Transactional
    public PeriodoAcademicoResponse crear(PeriodoAcademicoRequest request) {
        String codigo = request.codigo() == null || request.codigo().isBlank()
                ? siguienteCodigo()
                : request.codigo().trim();
        if (repository.existsByCodigo(codigo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El codigo ya existe");
        }
        PeriodoAcademico p = new PeriodoAcademico();
        p.setCodigo(codigo);
        aplicar(p, request);
        if (Boolean.TRUE.equals(request.esActual())) {
            desmarcarActual();
            p.setEsActual(true);
        }
        return convertir(repository.save(p));
    }

    @Transactional
    public PeriodoAcademicoResponse actualizar(Long id, PeriodoAcademicoRequest request) {
        PeriodoAcademico p = buscar(id);
        if (request.codigo() != null && !request.codigo().isBlank() && !p.getCodigo().equals(request.codigo().trim())
                && repository.existsByCodigoAndIdNot(request.codigo().trim(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El codigo ya existe");
        }
        if (request.codigo() != null && !request.codigo().isBlank()) {
            p.setCodigo(request.codigo().trim());
        }
        aplicar(p, request);
        if (Boolean.TRUE.equals(request.esActual())) {
            desmarcarActual();
            p.setEsActual(true);
        } else if (request.esActual() != null) {
            p.setEsActual(false);
        }
        return convertir(repository.save(p));
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    private void aplicar(PeriodoAcademico p, PeriodoAcademicoRequest r) {
        p.setNombre(r.nombre());
        p.setFechaInicio(r.fechaInicio());
        p.setFechaFin(r.fechaFin());
        p.setEstado(r.estado());
    }

    private void desmarcarActual() {
        repository.findByEsActualTrue().ifPresent(p -> {
            p.setEsActual(false);
            repository.save(p);
        });
    }

    private String siguienteCodigo() {
        int siguiente = repository.findAll().stream()
                .map(PeriodoAcademico::getCodigo)
                .filter(c -> c != null && c.startsWith("PER-"))
                .mapToInt(c -> { try { return Integer.parseInt(c.substring(4)); } catch (NumberFormatException e) { return 0; } })
                .max().orElse(0) + 1;
        return String.format("PER-%03d", siguiente);
    }
}