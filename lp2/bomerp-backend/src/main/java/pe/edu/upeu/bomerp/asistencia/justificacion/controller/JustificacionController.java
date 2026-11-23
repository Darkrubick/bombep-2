package pe.edu.upeu.bomerp.asistencia.justificacion.controller;

import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.upeu.bomerp.asistencia.justificacion.service.JustificacionService;

@RestController
@RequestMapping("/api/v1/justificaciones")
public class JustificacionController {

    private final JustificacionService service;
    private final pe.edu.upeu.bomerp.catalogo.docente.service.DocenteService docenteService;
    public JustificacionController(JustificacionService service, pe.edu.upeu.bomerp.catalogo.docente.service.DocenteService docenteService) {
        this.service = service;
        this.docenteService = docenteService;
    }

    @GetMapping("/mias")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public List<JustificacionService.Registro> mias(@AuthenticationPrincipal Jwt jwt) {
        String codigo = jwt.getClaimAsString("preferred_username");
        if (codigo == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Token sin preferred_username");
        return service.listarPorEstudiante(codigo);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DOCENTE','ADMIN')")
    public List<JustificacionService.Registro> listar(@org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.oauth2.jwt.Jwt usuario) {
        Long docenteId = null;
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        boolean admin = auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!admin) {
            docenteId = docenteService.idPorToken(usuario.getSubject(), usuario.getClaimAsString("preferred_username"));
        }
        return service.listar(docenteId);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public void crear(@AuthenticationPrincipal Jwt jwt,
                      @RequestParam String fecha,
                      @RequestParam String motivo,
                      @RequestParam(required = false) MultipartFile archivo) throws IOException {
        String codigo = jwt.getClaimAsString("preferred_username");
        if (codigo == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Token sin preferred_username");
        service.crear(codigo, fecha, motivo, archivo);
    }

    @PostMapping("/{id}/aceptar")
    @PreAuthorize("hasAnyRole('DOCENTE','ADMIN')")
    public void aceptar(@PathVariable long id, @AuthenticationPrincipal Jwt jwt,
                        @RequestParam(required = false) String comentario) {
        String revisor = jwt.getClaimAsString("name");
        if (revisor == null || revisor.isBlank()) revisor = jwt.getClaimAsString("preferred_username");
        service.revisar(id, "ACEPTADA", revisor, comentario);
    }

    @PostMapping("/{id}/rechazar")
    @PreAuthorize("hasAnyRole('DOCENTE','ADMIN')")
    public void rechazar(@PathVariable long id, @AuthenticationPrincipal Jwt jwt,
                         @RequestParam(required = false) String comentario) {
        String revisor = jwt.getClaimAsString("name");
        if (revisor == null || revisor.isBlank()) revisor = jwt.getClaimAsString("preferred_username");
        service.revisar(id, "RECHAZADA", revisor, comentario);
    }
}
