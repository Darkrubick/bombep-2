package pe.edu.upeu.bomerp.practicas.convocatoria.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.upeu.bomerp.catalogo.carrera.service.CarreraService;
import pe.edu.upeu.bomerp.catalogo.estudiante.service.EstudianteService;
import pe.edu.upeu.bomerp.practicas.convocatoria.dto.ConvocatoriaCarreraRequest;
import pe.edu.upeu.bomerp.practicas.convocatoria.dto.ConvocatoriaCarreraResponse;
import pe.edu.upeu.bomerp.practicas.convocatoria.dto.ConvocatoriaRequest;
import pe.edu.upeu.bomerp.practicas.convocatoria.dto.ConvocatoriaResponse;
import pe.edu.upeu.bomerp.practicas.convocatoria.dto.PostulacionRequest;
import pe.edu.upeu.bomerp.practicas.convocatoria.dto.PostulacionResponse;
import pe.edu.upeu.bomerp.practicas.convocatoria.entity.ConvocatoriaCarrera;
import pe.edu.upeu.bomerp.practicas.convocatoria.entity.ConvocatoriaPractica;
import pe.edu.upeu.bomerp.practicas.convocatoria.entity.PostulacionPractica;
import pe.edu.upeu.bomerp.practicas.convocatoria.repository.ConvocatoriaCarreraRepository;
import pe.edu.upeu.bomerp.practicas.convocatoria.repository.ConvocatoriaRepository;
import pe.edu.upeu.bomerp.practicas.convocatoria.repository.PostulacionRepository;
import pe.edu.upeu.bomerp.practicas.practica.dto.PracticaRequest;
import pe.edu.upeu.bomerp.practicas.practica.service.PracticaService;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ConvocatoriaService {

    private final ConvocatoriaRepository convocatoriaRepository;
    private final ConvocatoriaCarreraRepository carreraRepo;
    private final PostulacionRepository postulacionRepo;
    private final CarreraService carreraService;
    private final EstudianteService estudianteService;
    private final PracticaService practicaService;

    // Convocatorias
    @Transactional(readOnly = true)
    public List<ConvocatoriaResponse> listar() {
        return convocatoriaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ConvocatoriaResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Transactional
    public ConvocatoriaResponse crear(ConvocatoriaRequest r) {
        ConvocatoriaPractica c = new ConvocatoriaPractica();
        c.setTitulo(r.titulo());
        c.setDescripcion(r.descripcion());
        c.setEmpresaId(r.empresaId());
        c.setFechaInicio(r.fechaInicio());
        c.setFechaFin(r.fechaFin());
        c.setEstado(r.estado() == null ? "ABIERTA" : r.estado());
        return toResponse(convocatoriaRepository.save(c));
    }

    @Transactional
    public ConvocatoriaResponse actualizar(Long id, ConvocatoriaRequest r) {
        ConvocatoriaPractica c = buscar(id);
        c.setTitulo(r.titulo());
        c.setDescripcion(r.descripcion());
        c.setEmpresaId(r.empresaId());
        c.setFechaInicio(r.fechaInicio());
        c.setFechaFin(r.fechaFin());
        if (r.estado() != null) c.setEstado(r.estado());
        return toResponse(convocatoriaRepository.save(c));
    }

    @Transactional
    public void eliminar(Long id) {
        convocatoriaRepository.delete(buscar(id));
    }

    // Carreras por convocatoria
    @Transactional
    public ConvocatoriaCarreraResponse agregarCarrera(Long convocatoriaId, ConvocatoriaCarreraRequest r) {
        buscar(convocatoriaId);
        ConvocatoriaCarrera cc = new ConvocatoriaCarrera();
        cc.setConvocatoria(convocatoriaRepository.findById(convocatoriaId).orElseThrow());
        cc.setCarreraId(r.carreraId());
        cc.setVacantesPorCarrera(r.vacantesPorCarrera() == null ? 0 : r.vacantesPorCarrera());
        cc.setCicloMinimo(r.cicloMinimo());
        return toCarreraResponse(carreraRepo.save(cc));
    }

    @Transactional(readOnly = true)
    public List<ConvocatoriaCarreraResponse> listarCarreras(Long convocatoriaId) {
        return carreraRepo.findByConvocatoriaId(convocatoriaId).stream().map(this::toCarreraResponse).toList();
    }

    // Postulaciones
    @Transactional
    public PostulacionResponse postular(Long convocatoriaId, PostulacionRequest r) {
        buscar(convocatoriaId);
        // evitar duplicado
        boolean existe = postulacionRepo.findByConvocatoriaId(convocatoriaId).stream()
            .anyMatch(p -> r.estudianteId().equals(p.getEstudianteId()));
        if (existe) throw new ResponseStatusException(HttpStatus.CONFLICT, "El estudiante ya postuló a esta convocatoria");
        PostulacionPractica p = new PostulacionPractica();
        p.setEstudianteId(r.estudianteId());
        p.setConvocatoriaId(convocatoriaId);
        p.setFechaPostulacion(LocalDate.now());
        p.setEstado("POSTULADO");
        p.setObservacion(r.observacion());
        return toPostulacionResponse(postulacionRepo.save(p));
    }

    @Transactional(readOnly = true)
    public List<PostulacionResponse> listarPostulaciones(Long convocatoriaId) {
        return postulacionRepo.findByConvocatoriaId(convocatoriaId).stream().map(this::toPostulacionResponse).toList();
    }

    @Transactional
    public PostulacionResponse cambiarEstado(Long postulacionId, String nuevoEstado) {
        PostulacionPractica p = postulacionRepo.findById(postulacionId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Postulación no encontrada"));
        String estado = nuevoEstado == null ? p.getEstado() : nuevoEstado.toUpperCase();
        if (!List.of("POSTULADO", "PRESELECCIONADO", "ACEPTADO", "RECHAZADO").contains(estado)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado inválido");
        }
        if ("ACEPTADO".equals(estado) && !"ACEPTADO".equals(p.getEstado())) {
            // validar vacantes
            ConvocatoriaPractica conv = buscar(p.getConvocatoriaId());
            // find carrera of student
            Long carreraIdTmp = null;
            try { carreraIdTmp = estudianteService.obtener(p.getEstudianteId()).carreraId(); } catch (Exception ignored) {}
            final Long carreraId = carreraIdTmp;
            ConvocatoriaCarrera cc = carreraRepo.findByConvocatoriaId(conv.getId()).stream()
                .filter(x -> carreraId == null || carreraId.equals(x.getCarreraId()))
                .findFirst().orElse(null);
            if (cc != null) {
                if (cc.getVacantesPorCarrera() != null && cc.getVacantesPorCarrera() <= 0) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Sin vacantes disponibles");
                }
                if (cc.getVacantesPorCarrera() != null) {
                    cc.setVacantesPorCarrera(cc.getVacantesPorCarrera() - 1);
                    carreraRepo.save(cc);
                }
            }
            // generar Practica
            try {
                LocalDate fechaInicio = conv.getFechaInicio() != null ? conv.getFechaInicio() : LocalDate.now();
                PracticaRequest pr = new PracticaRequest(
                    p.getEstudianteId(),
                    carreraId,
                    null,
                    null,
                    conv.getEmpresaId(),
                    null,
                    null,
                    null,
                    null,
                    fechaInicio,
                    conv.getFechaFin(),
                    null,
                    p.getObservacion(),
                    null,
                    null,
                    null
                );
                practicaService.crear(pr);
            } catch (Exception ex) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "No se pudo generar la práctica: " + ex.getMessage());
            }
        }
        p.setEstado(estado);
        return toPostulacionResponse(postulacionRepo.save(p));
    }

    private ConvocatoriaPractica buscar(Long id) {
        return convocatoriaRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Convocatoria no encontrada"));
    }

    private ConvocatoriaResponse toResponse(ConvocatoriaPractica c) {
        List<ConvocatoriaCarreraResponse> cs = carreraRepo.findByConvocatoriaId(c.getId()).stream().map(this::toCarreraResponse).toList();
        return new ConvocatoriaResponse(c.getId(), c.getTitulo(), c.getDescripcion(), c.getEmpresaId(),
            c.getFechaInicio(), c.getFechaFin(), c.getEstado(), cs);
    }

    private ConvocatoriaCarreraResponse toCarreraResponse(ConvocatoriaCarrera cc) {
        String nombre = null;
        try { nombre = carreraService.obtener(cc.getCarreraId()).nombre(); } catch (Exception ignored) {}
        return new ConvocatoriaCarreraResponse(cc.getId(), cc.getConvocatoria().getId(), cc.getCarreraId(), nombre,
            cc.getVacantesPorCarrera(), cc.getCicloMinimo());
    }

    private PostulacionResponse toPostulacionResponse(PostulacionPractica p) {
        String nombre = null;
        try { nombre = estudianteService.obtener(p.getEstudianteId()).nombre(); } catch (Exception ignored) {}
        return new PostulacionResponse(p.getId(), p.getEstudianteId(), nombre, p.getConvocatoriaId(),
            p.getFechaPostulacion(), p.getEstado(), p.getObservacion());
    }
}