package pe.edu.upeu.bomerp.practicas.documento.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.upeu.bomerp.practicas.documento.service.PracticaDocumentoEstudianteService;
import pe.edu.upeu.bomerp.practicas.practica.service.PracticaService;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/estudiante/documentos")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ESTUDIANTE')")
public class PracticaDocumentoEstudianteController {
    private final PracticaDocumentoEstudianteService service;
    private final PracticaService practicaService;

    private long practicaId(org.springframework.security.oauth2.jwt.Jwt jwt) {
        String codigo = jwt.getClaimAsString("preferred_username");
        var p = practicaService.miPracticaActiva(jwt.getSubject(), codigo);
        if (p == null) throw new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Sin practica asignada");
        return p.id();
    }

    @GetMapping
    public List<PracticaDocumentoEstudianteService.Registro> listar(@AuthenticationPrincipal Jwt jwt) {
        return service.listar(practicaId(jwt));
    }

    @PostMapping(consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public PracticaDocumentoEstudianteService.Registro subir(@AuthenticationPrincipal Jwt jwt,
            @RequestParam long tipoDocumentoId, @RequestParam MultipartFile archivo) throws IOException {
        return service.subir(practicaId(jwt), tipoDocumentoId, archivo);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@AuthenticationPrincipal Jwt jwt, @PathVariable long id) {
        service.eliminar(practicaId(jwt), id);
    }
}