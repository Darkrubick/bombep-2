package pe.edu.upeu.bomerp.practicas.expediente.service;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.upeu.bomerp.practicas.expediente.dto.ExpedienteDetalleRequest;
import pe.edu.upeu.bomerp.practicas.expediente.dto.ExpedienteDetalleResponse;
import pe.edu.upeu.bomerp.practicas.expediente.dto.ExpedienteRequest;
import pe.edu.upeu.bomerp.practicas.expediente.dto.ExpedienteResponse;
import pe.edu.upeu.bomerp.practicas.expediente.entity.ExpedienteDetalle;
import pe.edu.upeu.bomerp.practicas.expediente.entity.ExpedientePractica;
import pe.edu.upeu.bomerp.practicas.expediente.repository.ExpedienteDetalleRepository;
import pe.edu.upeu.bomerp.practicas.expediente.repository.ExpedienteRepository;
import pe.edu.upeu.bomerp.practicas.practica.service.PracticaService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExpedienteService {

    private final ExpedienteRepository repository;
    private final ExpedienteDetalleRepository detalleRepository;
    private final PracticaService practicaService;
    private final pe.edu.upeu.bomerp.auditoria.service.AuditoriaService auditoriaService;

    @Transactional(readOnly = true)
    public List<ExpedienteResponse> listar() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ExpedienteResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Transactional
    public ExpedienteResponse crear(ExpedienteRequest r) {
        return guardar(null, r);
    }

    @Transactional
    public ExpedienteResponse actualizar(Long id, ExpedienteRequest r) {
        return guardar(id, r);
    }

    private ExpedienteResponse guardar(Long id, ExpedienteRequest r) {
        ExpedientePractica e = (id == null) ? new ExpedientePractica() : buscar(id);
        if (id == null) {
            e.setPracticaId(r.practicaId());
            e.setCodigoExpediente(r.codigoExpediente() == null || r.codigoExpediente().isBlank()
                    ? "EXP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()
                    : r.codigoExpediente());
            e.setFechaCreacion(LocalDateTime.now());
            repository.save(e);
        } else {
            e.getDetalles().clear();
            repository.saveAndFlush(e);
        }

        for (ExpedienteDetalleRequest d : r.detalles()) {
            ExpedienteDetalle det = new ExpedienteDetalle();
            det.setExpediente(e);
            det.setTipoDocumentoId(d.tipoDocumentoId());
            det.setArchivoUrl(d.archivoUrl());
            det.setPesoPorcentual(d.pesoPorcentual() == null ? 0.0 : d.pesoPorcentual());
            det.setEstadoItem(d.estadoItem() == null ? "PENDIENTE" : d.estadoItem());
            det.setObservacionDocente(d.observacionDocente());
            detalleRepository.save(det);
            e.getDetalles().add(det);
        }
        recalcular(e);
        return toResponse(repository.save(e));
    }

    @Transactional
    public ExpedienteResponse revisarItem(Long detalleId, String estadoItem, String observacion, String revisor) {
        ExpedienteDetalle det = detalleRepository.findById(detalleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Detalle no encontrado"));
        det.setEstadoItem(estadoItem);
        det.setObservacionDocente(observacion);
        detalleRepository.save(det);
        ExpedientePractica e = det.getExpediente();
        recalcular(e);
        repository.save(e);
        auditoriaService.registrar(revisor == null ? "system" : revisor,
                "REVISAR_ITEM_EXPEDIENTE", "EXPEDIENTE_DETALLE", detalleId,
                "Item " + detalleId + " -> " + estadoItem);
        return toResponse(e);
    }

    @Transactional
    public void activarPractica(Long expedienteId) {
        ExpedientePractica e = buscar(expedienteId);
        if (e.getPracticaId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El expediente no está asociado a una práctica");
        }
        boolean todosAprobados = !e.getDetalles().isEmpty() && e.getDetalles().stream()
                .allMatch(d -> "APROBADO".equalsIgnoreCase(d.getEstadoItem()));
        if (!todosAprobados) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Todos los ítems obligatorios deben estar APROBADOS");
        }
        practicaService.iniciar(e.getPracticaId());
        auditoriaService.registrar("system", "ACTIVAR_PRACTICA_POR_EXPEDIENTE", "EXPEDIENTE", expedienteId,
                "Practica " + e.getPracticaId() + " activada");
    }

    private void recalcular(ExpedientePractica e) {
        List<ExpedienteDetalle> ds = e.getDetalles();
        if (ds == null) ds = detalleRepository.findAll().stream().filter(d -> d.getExpediente().getId().equals(e.getId())).toList();
        e.setTotalItems(ds.size());
        long aprobados = ds.stream().filter(d -> "APROBADO".equalsIgnoreCase(d.getEstadoItem())).count();
        e.setItemsAprobados((int) aprobados);
        double pct = ds.stream().mapToDouble(d -> "APROBADO".equalsIgnoreCase(d.getEstadoItem()) ? (d.getPesoPorcentual() == null ? 0.0 : d.getPesoPorcentual()) : 0.0).sum();
        e.setPorcentajeCumplimiento(pct);
        if (pct >= 100.0) e.setEstado("COMPLETO");
        else if (ds.stream().anyMatch(d -> "OBSERVADO".equalsIgnoreCase(d.getEstadoItem()))) e.setEstado("EN_REVISION");
        else e.setEstado("INCOMPLETO");
    }

    private ExpedientePractica buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Expediente no encontrado"));
    }

    private ExpedienteResponse toResponse(ExpedientePractica e) {
        List<ExpedienteDetalle> ds = e.getDetalles();
        if (ds == null || ds.isEmpty()) {
            ds = detalleRepository.findAll().stream().filter(d -> d.getExpediente().getId().equals(e.getId())).toList();
        }
        List<ExpedienteDetalleResponse> detalles = ds.stream().map(d -> new ExpedienteDetalleResponse(
                d.getId(), d.getTipoDocumentoId(), d.getArchivoUrl(), d.getPesoPorcentual(),
                d.getEstadoItem(), d.getObservacionDocente())).toList();
        return new ExpedienteResponse(e.getId(), e.getCodigoExpediente(), e.getPracticaId(), e.getFechaCreacion(),
                e.getTotalItems(), e.getItemsAprobados(), e.getPorcentajeCumplimiento(), e.getEstado(), detalles);
    }
}