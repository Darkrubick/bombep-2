package pe.edu.upeu.bomerp.catalogo.carrera.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import pe.edu.upeu.bomerp.catalogo.carrera.dto.*;
import pe.edu.upeu.bomerp.catalogo.carrera.service.CarreraService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/carreras")
@RequiredArgsConstructor
public class CarreraController {

    private final CarreraService service;

    @GetMapping
    public List<CarreraResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public CarreraResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CarreraResponse crear(@Valid @RequestBody CarreraRequest request) {
        return service.crear(request);
    }

    @PutMapping("/{id}")
    public CarreraResponse actualizar(
            @PathVariable Long id,
            @Valid @RequestBody CarreraRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}