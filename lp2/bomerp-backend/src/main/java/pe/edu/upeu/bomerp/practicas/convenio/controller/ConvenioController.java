package pe.edu.upeu.bomerp.practicas.convenio.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import pe.edu.upeu.bomerp.practicas.convenio.dto.ConvenioRequest;
import pe.edu.upeu.bomerp.practicas.convenio.dto.ConvenioResponse;
import pe.edu.upeu.bomerp.practicas.convenio.service.ConvenioService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/convenios")
@RequiredArgsConstructor
public class ConvenioController {

    private final ConvenioService service;

    @GetMapping
    public List<ConvenioResponse> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public ConvenioResponse obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ConvenioResponse crear(@Valid @RequestBody ConvenioRequest request) { return service.crear(request); }

    @PutMapping("/{id}")
    public ConvenioResponse actualizar(@PathVariable Long id, @Valid @RequestBody ConvenioRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}