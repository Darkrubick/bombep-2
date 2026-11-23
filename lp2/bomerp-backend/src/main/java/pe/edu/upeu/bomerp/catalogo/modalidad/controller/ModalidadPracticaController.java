package pe.edu.upeu.bomerp.catalogo.modalidad.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import pe.edu.upeu.bomerp.catalogo.modalidad.dto.ModalidadPracticaRequest;
import pe.edu.upeu.bomerp.catalogo.modalidad.dto.ModalidadPracticaResponse;
import pe.edu.upeu.bomerp.catalogo.modalidad.service.ModalidadPracticaService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/modalidades-practica")
@RequiredArgsConstructor
public class ModalidadPracticaController {

    private final ModalidadPracticaService service;

    @GetMapping
    public List<ModalidadPracticaResponse> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public ModalidadPracticaResponse obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ModalidadPracticaResponse crear(@Valid @RequestBody ModalidadPracticaRequest request) { return service.crear(request); }

    @PutMapping("/{id}")
    public ModalidadPracticaResponse actualizar(@PathVariable Long id, @Valid @RequestBody ModalidadPracticaRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}