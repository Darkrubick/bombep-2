package pe.edu.upeu.bomerp.practicas.convocatoria.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.bomerp.practicas.convocatoria.dto.ConvocatoriaCarreraRequest;
import pe.edu.upeu.bomerp.practicas.convocatoria.dto.ConvocatoriaCarreraResponse;
import pe.edu.upeu.bomerp.practicas.convocatoria.dto.ConvocatoriaRequest;
import pe.edu.upeu.bomerp.practicas.convocatoria.dto.ConvocatoriaResponse;
import pe.edu.upeu.bomerp.practicas.convocatoria.dto.PostulacionRequest;
import pe.edu.upeu.bomerp.practicas.convocatoria.dto.PostulacionResponse;
import pe.edu.upeu.bomerp.practicas.convocatoria.service.ConvocatoriaService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/convocatorias")
@RequiredArgsConstructor
public class ConvocatoriaController {
    private final ConvocatoriaService service;

    @GetMapping
    public List<ConvocatoriaResponse> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public ConvocatoriaResponse obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ConvocatoriaResponse crear(@RequestBody ConvocatoriaRequest request) { return service.crear(request); }

    @PutMapping("/{id}")
    public ConvocatoriaResponse actualizar(@PathVariable Long id, @RequestBody ConvocatoriaRequest request) { return service.actualizar(id, request); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { service.eliminar(id); }

    @PostMapping("/{id}/carreras")
    @ResponseStatus(HttpStatus.CREATED)
    public ConvocatoriaCarreraResponse agregarCarrera(@PathVariable Long id, @RequestBody ConvocatoriaCarreraRequest request) { return service.agregarCarrera(id, request); }

    @GetMapping("/{id}/carreras")
    public List<ConvocatoriaCarreraResponse> carreras(@PathVariable Long id) { return service.listarCarreras(id); }

    @PostMapping("/{id}/postulaciones")
    @ResponseStatus(HttpStatus.CREATED)
    public PostulacionResponse postular(@PathVariable Long id, @RequestBody PostulacionRequest request) { return service.postular(id, request); }

    @GetMapping("/{id}/postulaciones")
    public List<PostulacionResponse> postulaciones(@PathVariable Long id) { return service.listarPostulaciones(id); }

    @PatchMapping("/postulaciones/{id}/estado")
    public PostulacionResponse cambiarEstado(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return service.cambiarEstado(id, body.get("estado"));
    }
}