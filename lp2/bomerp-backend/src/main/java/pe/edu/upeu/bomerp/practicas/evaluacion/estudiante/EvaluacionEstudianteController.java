package pe.edu.upeu.bomerp.practicas.evaluacion.estudiante;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.upeu.bomerp.catalogo.estudiante.service.EstudianteService;
import pe.edu.upeu.bomerp.practicas.evaluacion.estudiante.EvaluacionEstudianteService;
import pe.edu.upeu.bomerp.practicas.practica.service.PracticaService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/estudiante/evaluaciones")
@PreAuthorize("hasRole('ESTUDIANTE')")
public class EvaluacionEstudianteController {
    private final EvaluacionEstudianteService service;
    private final PracticaService practicaService;
    private final EstudianteService estudianteService;

    public EvaluacionEstudianteController(EvaluacionEstudianteService service, PracticaService practicaService, EstudianteService estudianteService) {
        this.service = service;
        this.practicaService = practicaService;
        this.estudianteService = estudianteService;
    }

    private long practicaId(Jwt jwt) {
        String codigo = jwt.getClaimAsString("preferred_username");
        var p = practicaService.miPracticaActiva(jwt.getClaimAsString("sub"), codigo);
        if (p == null) throw new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Sin practica asignada");
        return p.id();
    }

    @GetMapping
    public List<EvaluacionEstudianteService.Registro> listar(@AuthenticationPrincipal Jwt jwt) {
        return service.listar(practicaId(jwt));
    }
}