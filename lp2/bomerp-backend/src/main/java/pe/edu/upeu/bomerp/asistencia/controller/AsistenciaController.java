package pe.edu.upeu.bomerp.asistencia.controller;

import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.upeu.bomerp.asistencia.service.AsistenciaService;

@RestController
@RequestMapping("/api/v1/asistencias")
public class AsistenciaController {
    private final AsistenciaService service;
    private final pe.edu.upeu.bomerp.catalogo.docente.service.DocenteService docenteService;
    private final pe.edu.upeu.bomerp.catalogo.estudiante.service.EstudianteService estudianteService;

    public AsistenciaController(AsistenciaService service, pe.edu.upeu.bomerp.catalogo.docente.service.DocenteService docenteService, pe.edu.upeu.bomerp.catalogo.estudiante.service.EstudianteService estudianteService) {
        this.service = service;
        this.docenteService = docenteService;
        this.estudianteService = estudianteService;
    }

    private Long docenteIdDeToken(Jwt usuario) {
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        boolean admin = auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (admin) return null;
        return docenteService.idPorToken(usuario.getSubject(), usuario.getClaimAsString("preferred_username"));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DOCENTE','ADMIN')")
    public List<AsistenciaService.Registro> listar(@AuthenticationPrincipal Jwt usuario) {
        return service.listar(docenteIdDeToken(usuario));
    }

    @GetMapping("/mias")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public List<AsistenciaService.Registro> mias(@AuthenticationPrincipal Jwt usuario) {
        String codigo = usuario.getClaimAsString("preferred_username");
        if (codigo == null || codigo.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El token no trae preferred_username");
        return service.listarPorCodigo(codigo);
    }

    @GetMapping("/pendientes")
    @PreAuthorize("hasAnyRole('DOCENTE','ADMIN')")
    public List<AsistenciaService.Registro> pendientes(@AuthenticationPrincipal Jwt usuario) {
        return service.listarPendientes(docenteIdDeToken(usuario));
    }

    @GetMapping("/reporte")
    @PreAuthorize("hasAnyRole('DOCENTE','ADMIN')")
    public List<AsistenciaService.ReporteEstudiante> reporte(@AuthenticationPrincipal Jwt usuario) {
        return service.reportePorEstudiante(docenteIdDeToken(usuario));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public void registrar(@RequestParam String codigo, @RequestParam String estudiante,
                          @RequestParam String estado, @RequestParam MultipartFile foto) throws IOException {
        service.registrar(codigo, estudiante, estado, foto);
    }

    @PostMapping(value = "/mi", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public void registrarPropia(@AuthenticationPrincipal Jwt usuario, @RequestParam MultipartFile foto) throws IOException {
        String codigo = usuario.getClaimAsString("preferred_username");
        String nombre = usuario.getClaimAsString("name");
        if (codigo == null || codigo.isBlank() || nombre == null || nombre.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cuenta necesita código y nombre completo");
        // Resolver el código real del estudiante en BD (puede diferir del preferred_username del token)
        try {
            Long estudianteId = estudianteService.idPorToken(usuario.getSubject(), codigo);
            if (estudianteId != null) {
                var est = estudianteService.obtener(estudianteId);
                if (est.codigo() != null && !est.codigo().isBlank()) codigo = est.codigo();
                if (est.nombre() != null && !est.nombre().isBlank()) nombre = est.nombre();
            }
        } catch (Exception ignored) {}
        service.registrar(codigo, nombre, "PRESENTE", foto);
    }

    @PostMapping("/{id}/aprobar")
    @PreAuthorize("hasAnyRole('DOCENTE','ADMIN')")
    public void aprobar(@PathVariable long id, @AuthenticationPrincipal Jwt usuario) {
        String revisor = usuario.getClaimAsString("name");
        if (revisor == null || revisor.isBlank()) revisor = usuario.getClaimAsString("preferred_username");
        service.revisar(id, "APROBADA", revisor);
    }

    @PostMapping("/{id}/rechazar")
    @PreAuthorize("hasAnyRole('DOCENTE','ADMIN')")
    public void rechazar(@PathVariable long id, @AuthenticationPrincipal Jwt usuario) {
        String revisor = usuario.getClaimAsString("name");
        if (revisor == null || revisor.isBlank()) revisor = usuario.getClaimAsString("preferred_username");
        service.revisar(id, "RECHAZADA", revisor);
    }

    @GetMapping("/{id}/foto")
    public ResponseEntity<byte[]> foto(@PathVariable long id) {
        var foto = service.foto(id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(foto.tipo())).body(foto.datos());
    }
}
