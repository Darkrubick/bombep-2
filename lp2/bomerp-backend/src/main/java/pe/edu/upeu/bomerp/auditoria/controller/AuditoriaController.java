package pe.edu.upeu.bomerp.auditoria.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.bomerp.auditoria.service.AuditoriaService;

@RestController
@RequestMapping("/api/v1/auditoria")
@RequiredArgsConstructor
public class AuditoriaController {
    private final AuditoriaService service;

    @GetMapping
    public Page<AuditoriaService.Response> listar(Pageable pageable) {
        return service.listar(pageable);
    }
}