package pe.edu.upeu.bomerp.practicas.evaluacion.docente;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.upeu.bomerp.catalogo.docente.service.DocenteService;
import pe.edu.upeu.bomerp.practicas.evaluacion.service.CriterioService;
import pe.edu.upeu.bomerp.practicas.practica.docente.DocentePracticantesService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/docente/evaluaciones")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DOCENTE')")
public class DocenteEvaluacionController {
    private final DocentePracticantesService practicantesService;
    private final CriterioService criterioService;
    private final DocenteEvaluacionService evaluacionService;
    private final DocenteService docenteService;

    private long docenteId(Jwt jwt) {
        Long id = docenteService.idPorToken(jwt.getClaimAsString("sub"), jwt.getClaimAsString("preferred_username"));
        if (id == null) throw new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Docente no encontrado");
        return id;
    }

    @GetMapping("/practicantes")
    public List<DocentePracticantesService.Practicante> practicantes(@AuthenticationPrincipal Jwt jwt) {
        return practicantesService.listar(docenteId(jwt));
    }

    @GetMapping("/criterios")
    public List<CriterioService.Response> criterios(@RequestParam Long modalidadId) {
        return criterioService.listar().stream().filter(c -> modalidadId.equals(c.modalidadId()) && "DOCENTE".equals(c.evaluadorRol())).toList();
    }

    @GetMapping("/{practicaId}")
    public List<DocenteEvaluacionService.Existente> listar(@PathVariable long practicaId) {
        return evaluacionService.listar(practicaId);
    }

    public record GuardarRequest(List<DocenteEvaluacionService.Detalle> detalles) {}

    @PostMapping("/{practicaId}")
    public void guardar(@PathVariable long practicaId, @RequestBody GuardarRequest r) {
        evaluacionService.guardar(practicaId, r.detalles());
    }

    @PostMapping("/{practicaId}/cerrar")
    public void cerrar(@PathVariable long practicaId) {
        evaluacionService.cerrarPractica(practicaId);
    }
}