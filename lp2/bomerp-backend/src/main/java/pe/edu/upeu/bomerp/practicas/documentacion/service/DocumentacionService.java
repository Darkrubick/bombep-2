package pe.edu.upeu.bomerp.practicas.documentacion.service;

import java.util.List;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;
import java.util.zip.ZipInputStream;
import java.io.ByteArrayInputStream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DocumentacionService {
    public record Datos(String nombre, String descripcion, String etapa, Boolean esObligatorio, String formatoPermitido, String estado) {
        public Datos(String nombre, String descripcion) {
            this(nombre, descripcion, null, null, null, null);
        }
    }
    public record Registro(long id, String nombre, String descripcion, String archivoNombre, String etapa, Boolean esObligatorio, String formatoPermitido, String estado) {}
    public record Archivo(String nombre, byte[] contenido, String path) {}

    private final JdbcTemplate jdbc;
    private final pe.edu.upeu.bomerp.archivos.service.ArchivoStorageService archivoStorageService;

    @Value("${bomerp.documentos.dir:../Documentos}")
    private String documentosDir;

    public DocumentacionService(JdbcTemplate jdbc, pe.edu.upeu.bomerp.archivos.service.ArchivoStorageService archivoStorageService) {
        this.jdbc = jdbc;
        this.archivoStorageService = archivoStorageService;
    }

    @Transactional(readOnly = true)
    public List<Registro> listar() {
        return jdbc.query("SELECT ID, NOMBRE, DESCRIPCION, ARCHIVO_NOMBRE, ETAPA, ES_OBLIGATORIO, FORMATO_PERMITIDO, ESTADO FROM BOM_CATALOGO.TIPOS_DOCUMENTO ORDER BY NOMBRE",
            (rs, n) -> new Registro(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4),
                rs.getString(5), rs.getObject(6) == null ? null : (rs.getInt(6) == 1), rs.getString(7), rs.getString(8)));
    }

    private void validar(Datos d) {
        if (d.nombre() == null || d.nombre().isBlank() || d.nombre().trim().length() > 150 || (d.descripcion() != null && d.descripcion().length() > 500)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datos de documento invalidos");
    }

    private String etapa(Datos d) { return d.etapa() == null || d.etapa().isBlank() ? "INICIO" : d.etapa(); }
    private boolean obligatorio(Datos d) { return d.esObligatorio() == null || d.esObligatorio(); }
    private String estado(Datos d) { return d.estado() == null || d.estado().isBlank() ? "ACTIVO" : d.estado(); }

    @Transactional public void crear(Datos d) {
        validar(d);
        jdbc.update("INSERT INTO BOM_CATALOGO.TIPOS_DOCUMENTO (NOMBRE, DESCRIPCION, ETAPA, ES_OBLIGATORIO, FORMATO_PERMITIDO, ESTADO) VALUES (?, ?, ?, ?, ?, ?)",
            d.nombre().trim(), d.descripcion(), etapa(d), obligatorio(d) ? 1 : 0, d.formatoPermitido(), estado(d));
    }

    @Transactional public void actualizar(long id, Datos d) {
        validar(d);
        if (jdbc.update("UPDATE BOM_CATALOGO.TIPOS_DOCUMENTO SET NOMBRE=?, DESCRIPCION=?, ETAPA=?, ES_OBLIGATORIO=?, FORMATO_PERMITIDO=?, ESTADO=? WHERE ID=?",
            d.nombre().trim(), d.descripcion(), etapa(d), obligatorio(d) ? 1 : 0, d.formatoPermitido(), estado(d), id) == 0)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    @Transactional public void eliminar(long id) {
        String nombre = jdbc.query("SELECT ARCHIVO_NOMBRE FROM BOM_CATALOGO.TIPOS_DOCUMENTO WHERE ID=?", rs -> rs.next() ? rs.getString(1) : null, id);
        if (jdbc.update("DELETE FROM BOM_CATALOGO.TIPOS_DOCUMENTO WHERE ID=?", id) == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        borrarArchivo(nombre);
    }

    private Archivo validarArchivo(MultipartFile archivo) throws IOException {
        if (archivo == null || archivo.isEmpty() || archivo.getSize() > 5_000_000)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El archivo debe tener hasta 5 MB");
        String nombre = archivo.getOriginalFilename();
        if (nombre == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre de archivo invalido");
        nombre = nombre.replace('\\', '/');
        nombre = nombre.substring(nombre.lastIndexOf('/') + 1).trim();
        if (nombre.isEmpty() || nombre.length() > 255 || nombre.chars().anyMatch(Character::isISOControl))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre de archivo invalido");
        byte[] bytes = archivo.getBytes();
        String minusculas = nombre.toLowerCase(Locale.ROOT);
        boolean valido = false;
        if (minusculas.endsWith(".doc") && bytes.length >= 8) {
            byte[] firma = {(byte) 0xd0, (byte) 0xcf, 0x11, (byte) 0xe0, (byte) 0xa1, (byte) 0xb1, 0x1a, (byte) 0xe1};
            valido = java.util.Arrays.equals(firma, java.util.Arrays.copyOf(bytes, 8));
        } else if (minusculas.endsWith(".docx")) {
            boolean contenido = false, documento = false;
            try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(bytes))) {
                java.util.zip.ZipEntry entrada;
                byte[] buffer = new byte[8192];
                long descomprimidos = 0;
                int entradas = 0;
                while ((entrada = zip.getNextEntry()) != null) {
                    if (++entradas > 2000) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Archivo Word invalido");
                    contenido |= "[Content_Types].xml".equals(entrada.getName());
                    documento |= "word/document.xml".equals(entrada.getName());
                    if (contenido && documento) break;
                    int leidos;
                    while ((leidos = zip.read(buffer)) != -1) {
                        descomprimidos += leidos;
                        if (descomprimidos > 25_000_000) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Archivo Word demasiado grande");
                    }
                }
            } catch (IOException ex) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Archivo Word invalido", ex); }
            valido = contenido && documento;
        }
        if (!valido) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona un archivo Word .doc o .docx valido");
        return new Archivo(nombre, bytes, null);
    }

    private String guardarArchivo(MultipartFile archivo) throws IOException {
        return archivoStorageService.guardar(archivo, documentosDir);
    }

    private void borrarArchivo(String nombre) {
        archivoStorageService.eliminar(documentosDir, nombre);
    }

    @Transactional
    public void crearConArchivo(Datos d, MultipartFile archivo) throws IOException {
        validar(d);
        String nombreArchivo = null;
        if (archivo != null && !archivo.isEmpty()) {
            Archivo a = validarArchivo(archivo);
            nombreArchivo = guardarArchivo(archivo);
        }
        jdbc.update("INSERT INTO BOM_CATALOGO.TIPOS_DOCUMENTO (NOMBRE, DESCRIPCION, ARCHIVO_NOMBRE, ETAPA, ES_OBLIGATORIO, FORMATO_PERMITIDO, ESTADO) VALUES (?, ?, ?, ?, ?, ?, ?)",
                d.nombre().trim(), d.descripcion(), nombreArchivo, etapa(d), obligatorio(d) ? 1 : 0, d.formatoPermitido(), estado(d));
    }

    @Transactional
    public void actualizarConArchivo(long id, Datos d, MultipartFile archivo) throws IOException {
        validar(d);
        if (archivo == null || archivo.isEmpty()) { actualizar(id, d); return; }
        Archivo a = validarArchivo(archivo);
        String nombreAnterior = jdbc.query("SELECT ARCHIVO_NOMBRE FROM BOM_CATALOGO.TIPOS_DOCUMENTO WHERE ID=?", rs -> rs.next() ? rs.getString(1) : null, id);
        String nuevo = guardarArchivo(archivo);
        if (jdbc.update("UPDATE BOM_CATALOGO.TIPOS_DOCUMENTO SET NOMBRE=?, DESCRIPCION=?, ARCHIVO_NOMBRE=?, ETAPA=?, ES_OBLIGATORIO=?, FORMATO_PERMITIDO=?, ESTADO=? WHERE ID=?",
                d.nombre().trim(), d.descripcion(), nuevo, etapa(d), obligatorio(d) ? 1 : 0, d.formatoPermitido(), estado(d), id) == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        borrarArchivo(nombreAnterior);
    }

    @Transactional(readOnly = true)
    public Archivo descargar(long id) {
        return jdbc.query("SELECT ARCHIVO_NOMBRE FROM BOM_CATALOGO.TIPOS_DOCUMENTO WHERE ID=?", rs -> {
            if (!rs.next() || rs.getString(1) == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            String nombre = rs.getString(1);
            try {
                byte[] bytes = archivoStorageService.leer(documentosDir, nombre);
                return new Archivo(nombre, bytes, nombre);
            } catch (IOException e) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Archivo no encontrado en disco");
            }
        }, id);
    }
}