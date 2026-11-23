package pe.edu.upeu.bomerp.practicas.documento.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.upeu.bomerp.catalogo.docente.service.DocenteService;
import pe.edu.upeu.bomerp.practicas.documento.service.PracticaDocumentoEstudianteService;
import pe.edu.upeu.bomerp.practicas.practica.docente.DocentePracticantesService;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/docente/documentos")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DOCENTE')")
public class DocenteDocumentoController {
    private final DocentePracticantesService practicantesService;
    private final PracticaDocumentoEstudianteService documentoService;
    private final DocenteService docenteService;

    private long docenteId(Jwt jwt) {
        Long id = docenteService.idPorToken(jwt.getClaimAsString("sub"), jwt.getClaimAsString("preferred_username"));
        if (id == null) throw new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Docente no encontrado");
        return id;
    }

    @GetMapping
    public List<PracticaDocumentoEstudianteService.Registro> listar(@AuthenticationPrincipal Jwt jwt) {
        List<PracticaDocumentoEstudianteService.Registro> out = new ArrayList<>();
        for (var p : practicantesService.listar(docenteId(jwt))) {
            out.addAll(documentoService.listar(p.practicaId()));
        }
        return out;
    }

    public record RevisarRequest(String estado, String comentarios) {}

    @PostMapping("/{id}/revisar")
    public void revisar(@PathVariable long id, @RequestBody RevisarRequest r) {
        documentoService.revisar(id, r.estado(), r.comentarios());
    }
}