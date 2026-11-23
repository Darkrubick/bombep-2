package pe.edu.upeu.bomerp.catalogo.empresa.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import pe.edu.upeu.bomerp.catalogo.empresa.dto.EmpresaRequest;
import pe.edu.upeu.bomerp.catalogo.empresa.dto.EmpresaResponse;
import pe.edu.upeu.bomerp.catalogo.empresa.dto.GenerarVacantesRequest;
import pe.edu.upeu.bomerp.catalogo.empresa.service.EmpresaService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/empresas")
@RequiredArgsConstructor
public class EmpresaController {
    private final EmpresaService service;

    @GetMapping
    public List<EmpresaResponse> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public EmpresaResponse obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmpresaResponse crear(@Valid @RequestBody EmpresaRequest request) { return service.crear(request); }

    @PutMapping("/{id}")
    public EmpresaResponse actualizar(@PathVariable Long id, @Valid @RequestBody EmpresaRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { service.eliminar(id); }

    @PostMapping("/{id}/vacantes")
    public EmpresaResponse generarVacantes(@PathVariable Long id, @RequestBody(required = false) GenerarVacantesRequest request) {
        int cantidad = (request == null || request.cantidad() == null) ? 1 : request.cantidad();
        return service.generarVacantes(id, cantidad);
    }
}
