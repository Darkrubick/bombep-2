package pe.edu.upeu.bomerp.practicas.documento.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pe.edu.upeu.bomerp.practicas.documento.service.PracticaDocumentoEstudianteService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/documentos")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'DOCENTE')")
public class AdminDocumentoController {
    private final PracticaDocumentoEstudianteService service;

    @GetMapping
    public List<PracticaDocumentoEstudianteService.Registro> listar() {
        return service.listarTodos();
    }
}
