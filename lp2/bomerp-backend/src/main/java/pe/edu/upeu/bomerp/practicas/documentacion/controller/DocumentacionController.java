package pe.edu.upeu.bomerp.practicas.documentacion.controller;

import java.util.List;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.bomerp.practicas.documentacion.service.DocumentacionService;

@RestController
@RequestMapping("/api/v1/tipos-documento")
public class DocumentacionController {
    private final DocumentacionService service;
    public DocumentacionController(DocumentacionService service) { this.service = service; }
    @GetMapping public List<DocumentacionService.Registro> listar() { return service.listar(); }
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE) @ResponseStatus(HttpStatus.CREATED) public void crear(@RequestBody DocumentacionService.Datos d) { service.crear(d); }
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE) @ResponseStatus(HttpStatus.NO_CONTENT) public void actualizar(@PathVariable long id, @RequestBody DocumentacionService.Datos d) { service.actualizar(id, d); }
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE) @ResponseStatus(HttpStatus.CREATED)
    public void crearConArchivo(@RequestParam String nombre, @RequestParam(required = false) String descripcion,
                               @RequestParam(required = false) String etapa, @RequestParam(required = false) Boolean esObligatorio,
                               @RequestParam(required = false) String formatoPermitido, @RequestParam(required = false) String estado,
                               @RequestParam(required = false) MultipartFile archivo) throws IOException {
        service.crearConArchivo(new DocumentacionService.Datos(nombre, descripcion, etapa, esObligatorio, formatoPermitido, estado), archivo);
    }
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE) @ResponseStatus(HttpStatus.NO_CONTENT)
    public void actualizarConArchivo(@PathVariable long id, @RequestParam String nombre, @RequestParam(required = false) String descripcion,
                                    @RequestParam(required = false) String etapa, @RequestParam(required = false) Boolean esObligatorio,
                                    @RequestParam(required = false) String formatoPermitido, @RequestParam(required = false) String estado,
                                    @RequestParam(required = false) MultipartFile archivo) throws IOException {
        service.actualizarConArchivo(id, new DocumentacionService.Datos(nombre, descripcion, etapa, esObligatorio, formatoPermitido, estado), archivo);
    }
    @GetMapping("/{id}/archivo")
    public ResponseEntity<byte[]> descargar(@PathVariable long id) {
        var archivo = service.descargar(id);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(archivo.nombre(), StandardCharsets.UTF_8).build().toString())
                .body(archivo.contenido());
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void eliminar(@PathVariable long id) { service.eliminar(id); }
}
