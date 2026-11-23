package pe.edu.upeu.bomerp.practicas.practica.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import pe.edu.upeu.bomerp.practicas.practica.dto.DocumentoPracticaRequest;
import pe.edu.upeu.bomerp.practicas.practica.dto.DocumentoPracticaResponse;
import pe.edu.upeu.bomerp.practicas.practica.dto.PracticaRequest;
import pe.edu.upeu.bomerp.practicas.practica.entity.EstadoPractica;
import pe.edu.upeu.bomerp.practicas.practica.dto.PracticaResponse;
import pe.edu.upeu.bomerp.practicas.practica.dto.SeguimientoPracticaRequest;
import pe.edu.upeu.bomerp.practicas.practica.dto.SeguimientoPracticaResponse;
import pe.edu.upeu.bomerp.practicas.practica.service.DocumentoPracticaService;
import pe.edu.upeu.bomerp.practicas.practica.service.PracticaService;
import pe.edu.upeu.bomerp.practicas.practica.service.SeguimientoPracticaService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/practicas")
@RequiredArgsConstructor
public class PracticaController {

    private final PracticaService service;
    private final DocumentoPracticaService documentoService;
    private final SeguimientoPracticaService seguimientoService;

    @GetMapping
    public List<PracticaResponse> listar() { return service.listar(); }

    @GetMapping("/mi-actual")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ESTUDIANTE')")
    public PracticaResponse miActual(@org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.oauth2.jwt.Jwt jwt) {
        String codigo = jwt.getClaimAsString("preferred_username");
        return service.miPracticaActiva(jwt.getSubject(), codigo);
    }

    @GetMapping("/{id}")
    public PracticaResponse obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PracticaResponse crear(@Valid @RequestBody PracticaRequest request) { return service.crear(request); }

    @PatchMapping("/{id}/iniciar")
    public PracticaResponse iniciar(@PathVariable Long id) { return service.iniciar(id); }

    @PatchMapping("/{id}/finalizar")
    public PracticaResponse finalizar(@PathVariable Long id) { return service.finalizar(id); }

    @PatchMapping("/{id}/anular")
    public PracticaResponse anular(@PathVariable Long id) { return service.anular(id); }

    @GetMapping("/{id}/documentos")
    public List<DocumentoPracticaResponse> listarDocumentos(@PathVariable Long id) {
        return documentoService.listar(id);
    }

    @PostMapping("/{id}/documentos")
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentoPracticaResponse crearDocumento(@PathVariable Long id, @Valid @RequestBody DocumentoPracticaRequest request) {
        return documentoService.crear(id, request);
    }

    @DeleteMapping("/{id}/documentos/{docId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarDocumento(@PathVariable Long docId) {
        documentoService.eliminar(docId);
    }

    @PostMapping(value = "/{id}/documentos/upload", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentoPracticaResponse subirDocumento(
            @PathVariable Long id,
            @RequestParam String nombre,
            @RequestParam(required = false) String descripcion,
            @RequestParam(required = false) String estado,
            @RequestParam MultipartFile archivo) throws java.io.IOException {
        return documentoService.crearConArchivo(id, nombre, descripcion, estado, archivo);
    }

    @GetMapping("/{id}/documentos/{docId}/archivo")
    public org.springframework.http.ResponseEntity<org.springframework.core.io.Resource> descargarDocumento(@PathVariable Long docId) {
        var resource = documentoService.descargar(docId);
        return org.springframework.http.ResponseEntity.ok()
            .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
            .body(resource);
    }

    @GetMapping("/{id}/seguimientos")
    public List<SeguimientoPracticaResponse> listarSeguimientos(@PathVariable Long id) {
        return seguimientoService.listar(id);
    }

    @PostMapping("/{id}/seguimientos")
    @ResponseStatus(HttpStatus.CREATED)
    public SeguimientoPracticaResponse crearSeguimiento(@PathVariable Long id, @Valid @RequestBody SeguimientoPracticaRequest request) {
        return seguimientoService.crear(id, request);
    }

    @DeleteMapping("/{id}/seguimientos/{segId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarSeguimiento(@PathVariable Long segId) {
        seguimientoService.eliminar(segId);
    }

    @GetMapping("/reporte")
    public List<PracticaResponse> reporte(
            @RequestParam(required = false) EstadoPractica estado,
            @RequestParam(required = false) LocalDate desde,
            @RequestParam(required = false) LocalDate hasta) {
        return service.reporte(estado, desde, hasta);
    }
}