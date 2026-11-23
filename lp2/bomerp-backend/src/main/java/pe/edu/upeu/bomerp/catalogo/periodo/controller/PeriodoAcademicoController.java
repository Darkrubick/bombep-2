package pe.edu.upeu.bomerp.catalogo.periodo.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import pe.edu.upeu.bomerp.catalogo.periodo.dto.PeriodoAcademicoRequest;
import pe.edu.upeu.bomerp.catalogo.periodo.dto.PeriodoAcademicoResponse;
import pe.edu.upeu.bomerp.catalogo.periodo.service.PeriodoAcademicoService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/periodos-academicos")
@RequiredArgsConstructor
public class PeriodoAcademicoController {

    private final PeriodoAcademicoService service;

    @GetMapping
    public List<PeriodoAcademicoResponse> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public PeriodoAcademicoResponse obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PeriodoAcademicoResponse crear(@Valid @RequestBody PeriodoAcademicoRequest request) { return service.crear(request); }

    @PutMapping("/{id}")
    public PeriodoAcademicoResponse actualizar(@PathVariable Long id, @Valid @RequestBody PeriodoAcademicoRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}