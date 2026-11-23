package pe.edu.upeu.bomerp.practicas.practica.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.upeu.bomerp.catalogo.carrera.service.CarreraService;
import pe.edu.upeu.bomerp.catalogo.docente.service.DocenteService;
import pe.edu.upeu.bomerp.catalogo.empresa.service.EmpresaService;
import pe.edu.upeu.bomerp.catalogo.estudiante.service.EstudianteService;
import pe.edu.upeu.bomerp.practicas.practica.dto.DetallePracticaRequest;
import pe.edu.upeu.bomerp.practicas.practica.dto.PracticaRequest;
import pe.edu.upeu.bomerp.practicas.practica.dto.PracticaResponse;
import pe.edu.upeu.bomerp.practicas.practica.entity.DetallePractica;
import pe.edu.upeu.bomerp.practicas.practica.entity.EstadoPractica;
import pe.edu.upeu.bomerp.practicas.practica.entity.Practica;
import pe.edu.upeu.bomerp.practicas.practica.repository.DocumentoPracticaRepository;
import pe.edu.upeu.bomerp.practicas.practica.repository.PracticaRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PracticaService implements pe.edu.upeu.bomerp.practicas.PracticaHorasApi {

    private final PracticaRepository repository;
    private final EstudianteService estudianteService;
    private final CarreraService carreraService;
    private final DocenteService docenteService;
    private final pe.edu.upeu.bomerp.catalogo.periodo.service.PeriodoAcademicoService periodoService;
    private final pe.edu.upeu.bomerp.catalogo.modalidad.service.ModalidadPracticaService modalidadService;
    private final EmpresaService empresaService;
    private final DocumentoPracticaRepository documentoRepository;
    private final pe.edu.upeu.bomerp.practicas.convenio.service.ConvenioEmpresaCarreraService convenioService;

    @Transactional(readOnly = true)
    public List<PracticaResponse> listar() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<PracticaResponse> reporte(EstadoPractica estado, java.time.LocalDate desde, java.time.LocalDate hasta) {
        return repository.findAll().stream()
            .filter(p -> estado == null || p.getEstado() == estado)
            .filter(p -> desde == null || !p.getFechaInicio().isBefore(desde))
            .filter(p -> hasta == null || (p.getFechaFin() != null && !p.getFechaFin().isAfter(hasta)))
            .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PracticaResponse miPracticaActiva(String codigoEstudiante) {
        return miPracticaActiva(null, codigoEstudiante);
    }

    @Transactional(readOnly = true)
    public PracticaResponse miPracticaActiva(String keycloakSub, String codigoEstudiante) {
        pe.edu.upeu.bomerp.catalogo.estudiante.dto.EstudianteResponse estudiante = null;
        Long id = estudianteService.idPorToken(keycloakSub, codigoEstudiante);
        if (id != null) {
            try { estudiante = estudianteService.obtener(id); } catch (Exception ignored) { estudiante = null; }
        }
        if (estudiante == null && codigoEstudiante != null && !codigoEstudiante.isBlank()) {
            estudiante = estudianteService.buscarPorCodigo(codigoEstudiante);
        }
        if (estudiante == null) return null;
        var lista = repository.findByEstudianteIdOrderByFechaInicioDesc(estudiante.id());
        return lista.stream()
            .filter(p -> p.getEstado() == EstadoPractica.REGISTRADA || p.getEstado() == EstadoPractica.EN_CURSO)
            .findFirst()
            .map(this::toResponse)
            .orElse(lista.stream().findFirst().map(this::toResponse).orElse(null));
    }

    @Transactional(readOnly = true)
    public PracticaResponse obtener(Long id) {
        Practica p = repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Practica no encontrada: " + id));
        return toResponse(p);
    }

    @Transactional
    public PracticaResponse crear(PracticaRequest request) {
        Practica practica = new Practica();
        // validar que el estudiante no tenga otra práctica activa en la misma etapa
        String etapa = request.etapa();
        var activas = repository.findByEstudianteIdOrderByFechaInicioDesc(request.estudianteId()).stream()
            .filter(p -> p.getEstado() == EstadoPractica.REGISTRADA || p.getEstado() == EstadoPractica.EN_CURSO)
            .filter(p -> etapa == null || etapa.equals(p.getEtapa()))
            .toList();
        if (!activas.isEmpty()) {
            throw new IllegalStateException("El estudiante ya tiene una práctica activa en la misma etapa");
        }

        practica.setEstudianteId(request.estudianteId());
        Long carreraId = request.carreraId();
        if (carreraId == null) {
            try { carreraId = estudianteService.obtener(request.estudianteId()).carreraId(); } catch (Exception ignored) {}
        }
        practica.setCarreraId(carreraId);
        practica.setPeriodoAcademicoId(request.periodoId());
        practica.setModalidadId(request.modalidadId());
        Integer horasReq = request.horasRequeridas();
        if (request.periodoId() != null) {
            var periodo = periodoService.obtener(request.periodoId());
            if (!"ACTIVO".equalsIgnoreCase(periodo.estado()) || periodo.fechaFin().isBefore(java.time.LocalDate.now())) {
                throw new IllegalStateException("Periodo no disponible");
            }
        }
        if (request.modalidadId() != null) {
            var modalidad = modalidadService.obtener(request.modalidadId());
            if (!"ACTIVO".equalsIgnoreCase(modalidad.estado())) {
                throw new IllegalStateException("Modalidad no disponible");
            }
            if (horasReq == null && modalidad.horasMinimasRequeridas() != null) {
                horasReq = modalidad.horasMinimasRequeridas();
            }
        }
        if (request.empresaId() != null) {
            practica.setEmpresaId(request.empresaId());
            var empresa = empresaService.obtener(request.empresaId());
            if (empresa.vacantesDisponibles() == null || empresa.vacantesDisponibles() <= 0) {
                throw new IllegalStateException("Empresa sin vacantes disponibles");
            }
            // No se bloquea la creación por convenio vencido: se permite registrar la práctica
            // y el convenio puede renovarse posteriormente desde el módulo de empresas.
            if (carreraId != null) {
                var emp = empresaService.obtener(request.empresaId());
                convenioService.asegurarConvenio(request.empresaId(), carreraId, emp.vacantesDisponibles());
                if (!convenioService.existeConvenioActivo(request.empresaId(), carreraId)) {
                    throw new IllegalStateException("No existe convenio ACTIVO con vacantes entre empresa y carrera");
                }
            }
        }
        Long supervisorId = request.docenteSupervisorId() != null ? request.docenteSupervisorId() : request.docenteId();
        Long seguimientoId = request.docenteSeguimientoId() != null ? request.docenteSeguimientoId()
                : (Boolean.TRUE.equals(request.mismoDocenteDual()) ? supervisorId : null);
        practica.setDocenteId(supervisorId);
        practica.setDocenteSupervisorId(supervisorId);
        practica.setDocenteSeguimientoId(seguimientoId);
        practica.setFechaInicio(request.fechaInicio());
        practica.setFechaFin(request.fechaFin());
        practica.setEstado(EstadoPractica.REGISTRADA);
        practica.setSupervisor(request.supervisor());
        practica.setObservaciones(request.observaciones());
        practica.setEtapa(request.etapa());
        if (horasReq == null && request.empresaId() != null && carreraId != null) {
            // try from convenio
            try {
                final Long cid = carreraId;
                var conv = convenioService.listar().stream().filter(c -> request.empresaId().equals(c.getEmpresaId()) && cid.equals(c.getCarreraId())).findFirst().orElse(null);
                if (conv != null) horasReq = conv.getHorasRequeridas();
            } catch (Exception ignored) {}
        }
        practica.setHorasRequeridas(horasReq);
        practica.setHorasAcumuladas(0);

        if (request.detalles() != null) {
            for (DetallePracticaRequest d : request.detalles()) {
                DetallePractica det = new DetallePractica();
                det.setPractica(practica);
                det.setRecursoId(d.recursoId());
                det.setCantidad(d.cantidad());
                det.setFechaAsignacion(LocalDateTime.now());
                det.setEstado("ASIGNADO");
                practica.getDetalles().add(det);
            }
        }
        Practica saved = repository.save(practica);
        if (request.empresaId() != null) {
            empresaService.decrementarVacante(request.empresaId());
        }
        if (request.empresaId() != null && carreraId != null) {
            convenioService.descontarVacante(request.empresaId(), carreraId);
        }
        return toResponse(saved);
    }

    @Transactional
    public PracticaResponse iniciar(Long id) {
        Practica p = repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Practica no encontrada: " + id));
        if (p.getEstado() != EstadoPractica.REGISTRADA) {
            throw new IllegalStateException("Solo se puede iniciar una practica en estado REGISTRADA");
        }
        p.setEstado(EstadoPractica.EN_CURSO);
        return toResponse(repository.save(p));
    }

    @Transactional
    public PracticaResponse finalizar(Long id) {
        Practica p = repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Practica no encontrada: " + id));
        if (p.getEstado() != EstadoPractica.EN_CURSO) {
            throw new IllegalStateException("No se puede finalizar la practica en estado " + p.getEstado());
        }
        if (p.getEmpresaId() == null) {
            throw new IllegalStateException("No se puede finalizar: falta Empresa");
        }
        if (p.getDocenteId() == null) {
            throw new IllegalStateException("No se puede finalizar: falta Docente Supervisor");
        }
        if (p.getSupervisor() == null || p.getSupervisor().isBlank()) {
            throw new IllegalStateException("No se puede finalizar: falta Supervisor Externo");
        }
        if (p.getFechaFin() == null) {
            throw new IllegalStateException("No se puede finalizar: falta Fecha Fin");
        }
        var docs = documentoRepository.findByPracticaId(id);
        if (docs.isEmpty()) {
            throw new IllegalStateException("No se puede finalizar: faltan documentos");
        }
        if (docs.stream().anyMatch(d -> !"APROBADO".equalsIgnoreCase(d.getEstado()))) {
            throw new IllegalStateException("No se puede finalizar: hay documentos pendientes");
        }
        for (DetallePractica d : p.getDetalles()) {
            if (d.getFechaDevolucion() == null) {
                d.setFechaDevolucion(LocalDateTime.now());
                d.setEstado("DEVUELTO");
            }
        }
        p.setEstado(EstadoPractica.FINALIZADA);
        if (p.getEmpresaId() != null) empresaService.incrementarVacante(p.getEmpresaId());
        return toResponse(repository.save(p));
    }

    @Transactional
    public void sumarHoras(Long practicaId, double horas) {
        Practica p = repository.findById(practicaId)
            .orElseThrow(() -> new IllegalArgumentException("Practica no encontrada: " + practicaId));
        int acum = (p.getHorasAcumuladas() == null ? 0 : p.getHorasAcumuladas()) + (int) Math.round(horas);
        p.setHorasAcumuladas(acum);
        if (p.getHorasRequeridas() != null && acum >= p.getHorasRequeridas()
                && (p.getEstado() == EstadoPractica.EN_CURSO || p.getEstado() == EstadoPractica.REGISTRADA)) {
            p.setEstado(EstadoPractica.CULMINADA);
        }
        repository.save(p);
    }

    @Transactional(readOnly = true)
    public Long obtenerPracticaActivaIdPorCodigo(String codigo) {
        try {
            var est = estudianteService.buscarPorCodigo(codigo);
            if (est == null) return null;
            return repository.findByEstudianteIdOrderByFechaInicioDesc(est.id()).stream()
                .filter(p -> p.getEstado() == EstadoPractica.REGISTRADA || p.getEstado() == EstadoPractica.EN_CURSO)
                .findFirst().map(Practica::getId).orElse(null);
        } catch (Exception e) {
            return null;
        }
    }

    @Transactional
    public PracticaResponse anular(Long id) {
        Practica p = repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Practica no encontrada: " + id));
        if (p.getEstado() == EstadoPractica.ANULADA) {
            throw new IllegalStateException("La practica ya esta anulada");
        }
        for (DetallePractica d : p.getDetalles()) {
            if (!"DEVUELTO".equals(d.getEstado())) {
                d.setEstado("DEVUELTO");
                d.setFechaDevolucion(LocalDateTime.now());
            }
        }
        p.setEstado(EstadoPractica.ANULADA);
        if (p.getEmpresaId() != null) empresaService.incrementarVacante(p.getEmpresaId());
        return toResponse(repository.save(p));
    }

    private PracticaResponse toResponse(Practica p) {
        List<pe.edu.upeu.bomerp.practicas.practica.dto.DetallePracticaResponse> detalles = p.getDetalles().stream()
            .map(d -> new pe.edu.upeu.bomerp.practicas.practica.dto.DetallePracticaResponse(
                d.getId(), d.getRecursoId(), d.getCantidad(), d.getFechaAsignacion(), d.getFechaDevolucion(), d.getEstado(), d.getObservacion()))
            .toList();
        String estudianteNombre = null;
        String carreraNombre = null;
        Long carreraId = p.getCarreraId();
        try {
            var est = estudianteService.obtener(p.getEstudianteId());
            estudianteNombre = est.nombre();
            carreraId = est.carreraId() != null ? est.carreraId() : carreraId;
            carreraNombre = est.carreraNombre();
        } catch (Exception ignored) {}
        if (carreraNombre == null && carreraId != null) {
            try { carreraNombre = carreraService.obtener(carreraId).nombre(); } catch (Exception ignored) {}
        }
        String docenteNombre = null;
        if (p.getDocenteId() != null) {
            try { docenteNombre = docenteService.obtener(p.getDocenteId()).nombre(); } catch (Exception ignored) {}
        }
        String docenteSupervisorNombre = null;
        if (p.getDocenteSupervisorId() != null) {
            try { docenteSupervisorNombre = docenteService.obtener(p.getDocenteSupervisorId()).nombre(); } catch (Exception ignored) {}
        }
        String docenteSeguimientoNombre = null;
        if (p.getDocenteSeguimientoId() != null) {
            try { docenteSeguimientoNombre = docenteService.obtener(p.getDocenteSeguimientoId()).nombre(); } catch (Exception ignored) {}
        }
        String empresaNombre = null;
        if (p.getEmpresaId() != null) {
            try { empresaNombre = empresaService.obtener(p.getEmpresaId()).nombre(); } catch (Exception ignored) {}
        }
        return new PracticaResponse(
            p.getId(),
            p.getEstudianteId(),
            estudianteNombre,
            carreraId,
            carreraNombre,
            p.getEmpresaId(),
            empresaNombre,
            p.getDocenteId(),
            docenteNombre,
            p.getDocenteSupervisorId(),
            docenteSupervisorNombre,
            p.getDocenteSeguimientoId(),
            docenteSeguimientoNombre,
            p.getFechaInicio(),
            p.getFechaFin(),
            p.getEstado(),
            p.getSupervisor(),
            p.getObservaciones(),
            p.getEtapa(),
            p.getHorasRequeridas(),
            p.getHorasAcumuladas(),
            detalles
        );
    }
}
