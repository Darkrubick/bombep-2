package pe.edu.upeu.bomerp.catalogo.supervisor.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import pe.edu.upeu.bomerp.catalogo.supervisor.dto.SupervisorEmpresaRequest;
import pe.edu.upeu.bomerp.catalogo.supervisor.dto.SupervisorEmpresaResponse;
import pe.edu.upeu.bomerp.catalogo.supervisor.service.SupervisorEmpresaService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/supervisores-empresa")
@RequiredArgsConstructor
public class SupervisorEmpresaController {

    private final SupervisorEmpresaService service;

    @GetMapping
    public List<SupervisorEmpresaResponse> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public SupervisorEmpresaResponse obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SupervisorEmpresaResponse crear(@Valid @RequestBody SupervisorEmpresaRequest request) { return service.crear(request); }

    @PutMapping("/{id}")
    public SupervisorEmpresaResponse actualizar(@PathVariable Long id, @Valid @RequestBody SupervisorEmpresaRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}