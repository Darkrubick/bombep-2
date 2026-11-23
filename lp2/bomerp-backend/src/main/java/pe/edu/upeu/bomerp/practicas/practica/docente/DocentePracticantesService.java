package pe.edu.upeu.bomerp.practicas.practica.docente;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.upeu.bomerp.catalogo.carrera.service.CarreraService;
import pe.edu.upeu.bomerp.catalogo.empresa.service.EmpresaService;
import pe.edu.upeu.bomerp.catalogo.estudiante.service.EstudianteService;
import pe.edu.upeu.bomerp.practicas.practica.entity.Practica;
import pe.edu.upeu.bomerp.practicas.practica.repository.PracticaRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DocentePracticantesService {
    public record Practicante(long practicaId, long estudianteId, String estudianteNombre, String codigoEstudiante,
                              String carreraNombre, String empresaNombre, String supervisor, String estado,
                              Integer horasAcumuladas, Integer horasRequeridas, Integer horasAprobadas, Long modalidadId) {}

    private final PracticaRepository repository;
    private final EstudianteService estudianteService;
    private final CarreraService carreraService;
    private final EmpresaService empresaService;

    @Transactional(readOnly = true)
    public List<Practicante> listar(long docenteId) {
        return repository.findByDocenteId(docenteId).stream().map(p -> {
            String estNombre = null, codigo = null, carreraNombre = null;
            try {
                var e = estudianteService.obtener(p.getEstudianteId());
                estNombre = e.nombre();
                codigo = e.codigo();
                carreraNombre = e.carreraNombre();
            } catch (Exception ignored) {}
            String empresaNombre = null;
            if (p.getEmpresaId() != null) try { empresaNombre = empresaService.obtener(p.getEmpresaId()).nombre(); } catch (Exception ignored) {}
            return new Practicante(p.getId(), p.getEstudianteId(), estNombre, codigo, carreraNombre, empresaNombre,
                p.getSupervisor(), String.valueOf(p.getEstado()), p.getHorasAcumuladas(), p.getHorasRequeridas(), p.getHorasAcumuladasAprobadas(), p.getModalidadId());
        }).toList();
    }
}