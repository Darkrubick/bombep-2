package pe.edu.upeu.bomerp.practicas.expediente.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.bomerp.practicas.expediente.dto.ExpedienteRequest;
import pe.edu.upeu.bomerp.practicas.expediente.dto.ExpedienteResponse;
import pe.edu.upeu.bomerp.practicas.expediente.service.ExpedienteService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/expedientes")
@RequiredArgsConstructor
public class ExpedienteController {
    private final ExpedienteService service;

    @GetMapping
    public List<ExpedienteResponse> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public ExpedienteResponse obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpedienteResponse crear(@Valid @RequestBody ExpedienteRequest request) { return service.crear(request); }

    @PutMapping("/{id}")
    public ExpedienteResponse actualizar(@PathVariable Long id, @Valid @RequestBody ExpedienteRequest request) { return service.actualizar(id, request); }

    @PostMapping("/{id}/activar-practica")
    public void activarPractica(@PathVariable Long id) { service.activarPractica(id); }

    @PatchMapping("/items/{detalleId}/revisar")
    public ExpedienteResponse revisarItem(@PathVariable Long detalleId,
                                                 @RequestParam String estadoItem,
                                                 @RequestParam(required = false) String observacion,
                                                 @AuthenticationPrincipal Jwt jwt) {
        String revisor = jwt == null ? null : jwt.getClaimAsString("name");
        if (revisor == null || revisor.isBlank()) revisor = jwt == null ? null : jwt.getClaimAsString("preferred_username");
        return service.revisarItem(detalleId, estadoItem, observacion, revisor);
    }
}