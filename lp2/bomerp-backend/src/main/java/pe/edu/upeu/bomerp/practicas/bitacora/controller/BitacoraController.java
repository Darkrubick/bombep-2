package pe.edu.upeu.bomerp.practicas.bitacora.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.upeu.bomerp.practicas.bitacora.service.BitacoraService;
import pe.edu.upeu.bomerp.practicas.practica.service.PracticaService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/estudiante/bitacora")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ESTUDIANTE')")
public class BitacoraController {
    private final BitacoraService service;
    private final PracticaService practicaService;

    private long practicaId(Jwt jwt) {
        String codigo = jwt.getClaimAsString("preferred_username");
        var p = practicaService.miPracticaActiva(codigo);
        if (p == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Sin practica asignada");
        return p.id();
    }

    @GetMapping
    public List<BitacoraService.Registro> listar(@AuthenticationPrincipal Jwt jwt) {
        return service.listar(practicaId(jwt));
    }

    public record Request(LocalDate fechaInicioSemana, LocalDate fechaFinSemana, String actividadesRealizadas,
                          String logrosAprendizajes, BigDecimal horasReportadas) {}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BitacoraService.Registro crear(@AuthenticationPrincipal Jwt jwt, @RequestBody Request r) {
        return service.crear(practicaId(jwt), new BitacoraService.Datos(r.fechaInicioSemana(), r.fechaFinSemana(), r.actividadesRealizadas(), r.logrosAprendizajes(), r.horasReportadas()));
    }

    @PutMapping("/{id}")
    public BitacoraService.Registro actualizar(@AuthenticationPrincipal Jwt jwt, @PathVariable long id, @RequestBody Request r) {
        return service.actualizar(id, practicaId(jwt), new BitacoraService.Datos(r.fechaInicioSemana(), r.fechaFinSemana(), r.actividadesRealizadas(), r.logrosAprendizajes(), r.horasReportadas()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@AuthenticationPrincipal Jwt jwt, @PathVariable long id) {
        service.eliminar(id, practicaId(jwt));
    }
}