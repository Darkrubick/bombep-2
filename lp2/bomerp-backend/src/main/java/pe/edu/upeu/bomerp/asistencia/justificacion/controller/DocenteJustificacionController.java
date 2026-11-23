package pe.edu.upeu.bomerp.asistencia.justificacion.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.upeu.bomerp.asistencia.justificacion.service.JustificacionService;
import pe.edu.upeu.bomerp.catalogo.docente.service.DocenteService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/docente/justificaciones")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DOCENTE')")
public class DocenteJustificacionController {
    private final JustificacionService service;
    private final DocenteService docenteService;

    private long docenteId(Jwt jwt) {
        Long id = docenteService.idPorToken(jwt.getClaimAsString("sub"), jwt.getClaimAsString("preferred_username"));
        if (id == null) throw new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Docente no encontrado");
        return id;
    }

    @GetMapping
    public List<JustificacionService.Registro> listar(@AuthenticationPrincipal Jwt jwt) {
        return service.listar(docenteId(jwt));
    }

    public record RevisarRequest(String estado, String comentario) {}

    @PostMapping("/{id}/revisar")
    public void revisar(@AuthenticationPrincipal Jwt jwt, @PathVariable long id, @RequestBody RevisarRequest r) {
        service.revisar(id, r.estado(), jwt.getClaimAsString("preferred_username"), r.comentario());
    }
}