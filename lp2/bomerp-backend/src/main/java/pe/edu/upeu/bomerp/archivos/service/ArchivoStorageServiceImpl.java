package pe.edu.upeu.bomerp.archivos.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class ArchivoStorageServiceImpl implements ArchivoStorageService {

    @Override
    public String guardar(MultipartFile archivo, String directorioDestino) throws IOException {
        if (archivo == null || archivo.isEmpty()) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Archivo requerido");
        }
        Path dir = Paths.get(directorioDestino).toAbsolutePath().normalize();
        Files.createDirectories(dir);
        String original = archivo.getOriginalFilename();
        String seguro = (original == null ? "archivo" : original).replaceAll("[^a-zA-Z0-9._-]", "_");
        String nombreArchivo = UUID.randomUUID() + "_" + seguro;
        Path destino = dir.resolve(nombreArchivo);
        Files.write(destino, archivo.getBytes());
        return nombreArchivo;
    }

    @Override
    public byte[] leer(String directorio, String nombreArchivo) throws IOException {
        return Files.readAllBytes(Paths.get(directorio).toAbsolutePath().normalize().resolve(nombreArchivo));
    }

    @Override
    public void eliminar(String directorio, String nombreArchivo) {
        if (nombreArchivo == null) return;
        try {
            Files.deleteIfExists(Paths.get(directorio).toAbsolutePath().normalize().resolve(nombreArchivo));
        } catch (IOException ignored) {
        }
    }

    @Override
    public Path resolver(String directorio, String nombreArchivo) {
        return Paths.get(directorio).toAbsolutePath().normalize().resolve(nombreArchivo);
    }
}
