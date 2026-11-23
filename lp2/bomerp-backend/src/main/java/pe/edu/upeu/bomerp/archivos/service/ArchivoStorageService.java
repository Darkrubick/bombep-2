package pe.edu.upeu.bomerp.archivos.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;

public interface ArchivoStorageService {
    String guardar(MultipartFile archivo, String directorioDestino) throws IOException;
    byte[] leer(String directorio, String nombreArchivo) throws IOException;
    void eliminar(String directorio, String nombreArchivo);
    Path resolver(String directorio, String nombreArchivo);
}
