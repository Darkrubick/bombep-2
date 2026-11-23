package pe.edu.upeu.bomerp.practicas.evaluacion.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.bomerp.practicas.evaluacion.dto.EvaluacionRequest;
import pe.edu.upeu.bomerp.practicas.evaluacion.dto.EvaluacionResponse;
import pe.edu.upeu.bomerp.practicas.evaluacion.service.EvaluacionService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/evaluaciones")
@RequiredArgsConstructor
public class EvaluacionController {
    private final EvaluacionService service;
    private final pe.edu.upeu.bomerp.catalogo.docente.service.DocenteService docenteService;

    @GetMapping
    public List<EvaluacionResponse> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public EvaluacionResponse obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EvaluacionResponse crear(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody EvaluacionRequest request) {
        Long docenteId = docenteService.idPorToken(jwt.getSubject(), jwt.getClaimAsString("preferred_username"));
        return service.crear(docenteId, request);
    }

    @PatchMapping("/{id}/anular")
    public EvaluacionResponse anular(@PathVariable Long id) { return service.anular(id); }

    @PutMapping("/{id}")
    public EvaluacionResponse actualizar(@PathVariable Long id, @Valid @RequestBody EvaluacionRequest request) { return service.actualizar(id, request); }

    @PatchMapping("/{id}/cerrar")
    public EvaluacionResponse cerrar(@PathVariable Long id) { return service.cerrar(id); }
}