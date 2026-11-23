package pe.edu.upeu.bomerp.practicas.practica.docente;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.upeu.bomerp.catalogo.docente.service.DocenteService;
import pe.edu.upeu.bomerp.practicas.practica.docente.DocentePracticantesService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/docente/practicantes")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DOCENTE')")
public class DocentePracticantesController {
    private final DocentePracticantesService service;
    private final DocenteService docenteService;

    private long docenteId(Jwt jwt) {
        Long id = docenteService.idPorToken(jwt.getClaimAsString("sub"), jwt.getClaimAsString("preferred_username"));
        if (id == null) throw new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Docente no encontrado");
        return id;
    }

    @GetMapping
    public List<DocentePracticantesService.Practicante> listar(@AuthenticationPrincipal Jwt jwt) {
        return service.listar(docenteId(jwt));
    }
}