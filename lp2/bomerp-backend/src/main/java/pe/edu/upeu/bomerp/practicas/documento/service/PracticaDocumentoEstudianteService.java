package pe.edu.upeu.bomerp.practicas.documento.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import pe.edu.upeu.bomerp.archivos.service.ArchivoStorageService;
import java.util.List;


@Service
public class PracticaDocumentoEstudianteService {
    public record TipoDoc(long id, String nombre, String descripcion, String etapa, boolean esObligatorio, String formatoPermitido, String estado) {}
    public record Registro(long id, long practicaId, long tipoDocumentoId, String tipoNombre, String etapa, boolean esObligatorio, String archivoUrl, java.time.LocalDateTime fechaSubida, String estado, String comentariosRevision) {}

    private final JdbcTemplate jdbc;
    private final ArchivoStorageService archivoStorageService;

    @Value("${bomerp.documentos.dir:./storage/uploads}")
    private String documentosDir;

    public PracticaDocumentoEstudianteService(JdbcTemplate jdbc, ArchivoStorageService archivoStorageService) {
        this.jdbc = jdbc;
        this.archivoStorageService = archivoStorageService;
    }

    @Transactional(readOnly = true)
    public List<Registro> listarTodos() {
        return jdbc.query("""
            SELECT pd.ID AS DOC_ID, pd.PRACTICA_ID, td.ID AS TIPO_ID, td.NOMBRE AS TIPO_NOMBRE, td.ETAPA, td.ES_OBLIGATORIO,
                   pd.ARCHIVO_URL, pd.FECHA_SUBIDA, pd.ESTADO, pd.COMENTARIOS_REVISION
            FROM BOM_CATALOGO.PRACTICA_DOCUMENTOS pd
            JOIN BOM_CATALOGO.TIPOS_DOCUMENTO td ON td.ID = pd.TIPO_DOCUMENTO_ID
            ORDER BY pd.FECHA_SUBIDA DESC
            """, (rs, n) -> new Registro(
                rs.getLong("DOC_ID"),
                rs.getLong("PRACTICA_ID"),
                rs.getLong("TIPO_ID"),
                rs.getString("TIPO_NOMBRE"),
                rs.getString("ETAPA"),
                rs.getInt("ES_OBLIGATORIO") == 1,
                rs.getString("ARCHIVO_URL"),
                rs.getTimestamp("FECHA_SUBIDA") == null ? null : rs.getTimestamp("FECHA_SUBIDA").toLocalDateTime(),
                rs.getString("ESTADO") == null ? "PENDIENTE_REVISION" : rs.getString("ESTADO"),
                rs.getString("COMENTARIOS_REVISION")
            ));
    }

    @Transactional(readOnly = true)
    public List<Registro> listar(long practicaId) {
        return jdbc.query("""
            SELECT td.ID AS TIPO_ID, td.NOMBRE AS TIPO_NOMBRE, td.ETAPA, td.ES_OBLIGATORIO,
                   pd.ID AS DOC_ID, pd.PRACTICA_ID, pd.ARCHIVO_URL, pd.FECHA_SUBIDA, pd.ESTADO, pd.COMENTARIOS_REVISION
            FROM BOM_CATALOGO.TIPOS_DOCUMENTO td
            FULL OUTER JOIN BOM_CATALOGO.PRACTICA_DOCUMENTOS pd
              ON pd.TIPO_DOCUMENTO_ID = td.ID AND pd.PRACTICA_ID = ?
            WHERE (td.ESTADO = 'ACTIVO' OR td.ID IS NULL)
              AND (pd.PRACTICA_ID = ? OR pd.ID IS NULL)
            ORDER BY COALESCE(td.ETAPA,'LIBRE'), COALESCE(td.NOMBRE,'Documento libre')
            """, (rs, n) -> new Registro(
                rs.getObject("DOC_ID") == null ? 0L : rs.getLong("DOC_ID"),
                practicaId,
                rs.getObject("TIPO_ID") == null ? 0L : rs.getLong("TIPO_ID"),
                rs.getString("TIPO_NOMBRE") == null ? "Documento libre" : rs.getString("TIPO_NOMBRE"),
                rs.getString("ETAPA") == null ? "LIBRE" : rs.getString("ETAPA"),
                rs.getObject("ES_OBLIGATORIO") == null ? false : rs.getInt("ES_OBLIGATORIO") == 1,
                rs.getString("ARCHIVO_URL"),
                rs.getTimestamp("FECHA_SUBIDA") == null ? null : rs.getTimestamp("FECHA_SUBIDA").toLocalDateTime(),
                rs.getString("ESTADO") == null ? "PENDIENTE_REVISION" : rs.getString("ESTADO"),
                rs.getString("COMENTARIOS_REVISION")
            ), practicaId, practicaId);
    }

    @Transactional
    public Registro subir(long practicaId, long tipoDocumentoId, MultipartFile archivo) throws IOException {
        Long tipoId = (tipoDocumentoId <= 0) ? null : tipoDocumentoId;

        if (tipoId != null) {
            // validate tipo exists
            List<TipoDoc> tipos = jdbc.query("SELECT ID, NOMBRE, DESCRIPCION, ETAPA, ES_OBLIGATORIO, FORMATO_PERMITIDO, ESTADO FROM BOM_CATALOGO.TIPOS_DOCUMENTO WHERE ID=?", (rs, n) ->
                new TipoDoc(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getInt(5) == 1, rs.getString(6), rs.getString(7)), tipoId);
            if (tipos.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tipo de documento no encontrado");
        }

        // remove previous if any for this tipo/practica to replace
        if (tipoId != null) {
            List<String> prevFiles = jdbc.query("SELECT ARCHIVO_URL FROM BOM_CATALOGO.PRACTICA_DOCUMENTOS WHERE PRACTICA_ID=? AND TIPO_DOCUMENTO_ID=?", (rs, n) -> rs.getString(1), practicaId, tipoId);
            for (String f : prevFiles) deleteFile(f);
            jdbc.update("DELETE FROM BOM_CATALOGO.PRACTICA_DOCUMENTOS WHERE PRACTICA_ID=? AND TIPO_DOCUMENTO_ID=?", practicaId, tipoId);
        }

        // save file
        String nombreArchivo = archivoStorageService.guardar(archivo, documentosDir);

        jdbc.update("INSERT INTO BOM_CATALOGO.PRACTICA_DOCUMENTOS (PRACTICA_ID, TIPO_DOCUMENTO_ID, ARCHIVO_URL, ESTADO) VALUES (?,?,?, 'PENDIENTE_REVISION')",
            practicaId, tipoId, nombreArchivo);
        Long id = (tipoId == null)
            ? jdbc.queryForObject("SELECT MAX(ID) FROM BOM_CATALOGO.PRACTICA_DOCUMENTOS WHERE PRACTICA_ID=? AND TIPO_DOCUMENTO_ID IS NULL", Long.class, practicaId)
            : jdbc.queryForObject("SELECT MAX(ID) FROM BOM_CATALOGO.PRACTICA_DOCUMENTOS WHERE PRACTICA_ID=? AND TIPO_DOCUMENTO_ID=?", Long.class, practicaId, tipoId);
        if (id == null) return null;
        List<Registro> l = listar(practicaId).stream().filter(r -> r.id() == id.longValue()).toList();
        return l.isEmpty() ? null : l.get(0);
    }

    @Transactional
    public void revisar(long docId, String estado, String comentarios) {
        jdbc.update("UPDATE BOM_CATALOGO.PRACTICA_DOCUMENTOS SET ESTADO=?, COMENTARIOS_REVISION=? WHERE ID=?", estado, comentarios, docId);
    }

    @Transactional
    public void eliminar(long practicaId, long docId) {
        List<String> files = jdbc.query("SELECT ARCHIVO_URL FROM BOM_CATALOGO.PRACTICA_DOCUMENTOS WHERE ID=? AND PRACTICA_ID=?", (rs, n) -> rs.getString(1), docId, practicaId);
        for (String f : files) deleteFile(f);
        jdbc.update("DELETE FROM BOM_CATALOGO.PRACTICA_DOCUMENTOS WHERE ID=? AND PRACTICA_ID=?", docId, practicaId);
    }

    private void deleteFile(String nombre) {
        archivoStorageService.eliminar(documentosDir, nombre);
    }
}