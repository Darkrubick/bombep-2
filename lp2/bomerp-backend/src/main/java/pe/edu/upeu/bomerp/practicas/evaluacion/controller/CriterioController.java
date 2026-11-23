package pe.edu.upeu.bomerp.practicas.evaluacion.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.bomerp.practicas.evaluacion.service.CriterioService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/criterios-evaluacion")
@RequiredArgsConstructor
public class CriterioController {
    private final CriterioService service;

    @GetMapping
    public List<CriterioService.Response> listar() { return service.listar(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CriterioService.Response crear(@RequestBody CriterioService.Request request) { return service.crear(request); }

    @PutMapping("/{id}")
    public CriterioService.Response actualizar(@PathVariable Long id, @RequestBody CriterioService.Request request) { return service.actualizar(id, request); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}