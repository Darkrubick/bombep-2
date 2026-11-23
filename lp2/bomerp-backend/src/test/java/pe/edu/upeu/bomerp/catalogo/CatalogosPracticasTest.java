package pe.edu.upeu.bomerp.catalogo;

import java.time.LocalDate;
import java.util.UUID;
import java.io.ByteArrayOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.upeu.bomerp.practicas.documentacion.service.DocumentacionService;
import pe.edu.upeu.bomerp.practicas.seguimiento.service.SeguimientoService;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class CatalogosPracticasTest {
    @Autowired SeguimientoService seguimiento;
    @Autowired DocumentacionService documentacion;

    @Test void seguimientoCrud() {
        String codigo = UUID.randomUUID().toString().substring(0, 20);
        seguimiento.crear(new SeguimientoService.Datos(codigo, "Estudiante", LocalDate.of(2026, 10, 26), "PENDIENTE", "Inicio"));
        var registro = seguimiento.listar().stream().filter(r -> r.codigo().equals(codigo)).findFirst().orElseThrow();
        seguimiento.actualizar(registro.id(), new SeguimientoService.Datos(codigo, "Estudiante", registro.fecha(), "COMPLETADO", "Finalizado"));
        assertEquals("COMPLETADO", seguimiento.listar().stream().filter(r -> r.id() == registro.id()).findFirst().orElseThrow().estado());
        seguimiento.eliminar(registro.id());
        assertTrue(seguimiento.listar().stream().noneMatch(r -> r.id() == registro.id()));
    }

    @Test void documentosCrud() {
        String nombre = UUID.randomUUID().toString();
        documentacion.crear(new DocumentacionService.Datos(nombre, "Descripción"));
        var registro = documentacion.listar().stream().filter(r -> r.nombre().equals(nombre)).findFirst().orElseThrow();
        documentacion.actualizar(registro.id(), new DocumentacionService.Datos(nombre, "Actualizada"));
        assertEquals("Actualizada", documentacion.listar().stream().filter(r -> r.id() == registro.id()).findFirst().orElseThrow().descripcion());
        documentacion.eliminar(registro.id());
        assertTrue(documentacion.listar().stream().noneMatch(r -> r.id() == registro.id()));
    }

    @Test void guardaYDescargaArchivoWord() throws Exception {
        var buffer = new ByteArrayOutputStream();
        try (var zip = new ZipOutputStream(buffer)) {
            zip.putNextEntry(new ZipEntry("[Content_Types].xml")); zip.write("tipos".getBytes()); zip.closeEntry();
            zip.putNextEntry(new ZipEntry("word/document.xml")); zip.write("documento".getBytes()); zip.closeEntry();
        }
        String nombre = UUID.randomUUID().toString();
        var archivo = new MockMultipartFile("archivo", "formato.docx", "application/octet-stream", buffer.toByteArray());
        documentacion.crearConArchivo(new DocumentacionService.Datos(nombre, "Modelo"), archivo);
        var registro = documentacion.listar().stream().filter(r -> r.nombre().equals(nombre)).findFirst().orElseThrow();
        assertTrue(registro.archivoNombre().endsWith("formato.docx"));
        assertArrayEquals(buffer.toByteArray(), documentacion.descargar(registro.id()).contenido());
        documentacion.actualizarConArchivo(registro.id(), new DocumentacionService.Datos(nombre, "Editado"), null);
        assertArrayEquals(buffer.toByteArray(), documentacion.descargar(registro.id()).contenido());
    }

    @Test void rechazaArchivoQueNoEsWord() {
        var archivo = new MockMultipartFile("archivo", "falso.docx", "application/octet-stream", new byte[]{1, 2, 3});
        assertThrows(ResponseStatusException.class, () -> documentacion.crearConArchivo(new DocumentacionService.Datos("Prueba", ""), archivo));
    }
}
