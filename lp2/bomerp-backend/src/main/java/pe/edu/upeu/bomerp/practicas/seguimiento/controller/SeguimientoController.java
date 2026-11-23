package pe.edu.upeu.bomerp.practicas.seguimiento.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.bomerp.practicas.seguimiento.service.SeguimientoService;

@RestController
@RequestMapping("/api/v1/seguimientos")
public class SeguimientoController {
    private final SeguimientoService service;
    public SeguimientoController(SeguimientoService service) { this.service = service; }
    @GetMapping public List<SeguimientoService.Registro> listar() { return service.listar(); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public void crear(@RequestBody SeguimientoService.Datos d) { service.crear(d); }
    @PutMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void actualizar(@PathVariable long id, @RequestBody SeguimientoService.Datos d) { service.actualizar(id, d); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void eliminar(@PathVariable long id) { service.eliminar(id); }
}
