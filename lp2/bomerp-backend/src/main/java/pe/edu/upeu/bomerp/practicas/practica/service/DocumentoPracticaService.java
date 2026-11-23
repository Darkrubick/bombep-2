package pe.edu.upeu.bomerp.practicas.practica.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.upeu.bomerp.practicas.practica.dto.DocumentoPracticaRequest;
import pe.edu.upeu.bomerp.practicas.practica.dto.DocumentoPracticaResponse;
import pe.edu.upeu.bomerp.practicas.practica.entity.DocumentoPractica;
import pe.edu.upeu.bomerp.practicas.practica.entity.Practica;
import pe.edu.upeu.bomerp.practicas.practica.repository.DocumentoPracticaRepository;
import pe.edu.upeu.bomerp.practicas.practica.repository.PracticaRepository;
import pe.edu.upeu.bomerp.archivos.service.ArchivoStorageService;

import java.io.IOException;


import java.nio.file.Path;

import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentoPracticaService {

    private final DocumentoPracticaRepository repository;
    private final PracticaRepository practicaRepository;
    private final ArchivoStorageService archivoStorageService;

    @Value("${bomerp.documentos.dir:../Documentos}")
    private String documentosDir;

    @Transactional(readOnly = true)
    public List<DocumentoPracticaResponse> listar(Long practicaId) {
        return repository.findByPracticaId(practicaId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public DocumentoPracticaResponse crear(Long practicaId, DocumentoPracticaRequest request) {
        Practica practica = practicaRepository.findById(practicaId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Practica no encontrada"));
        DocumentoPractica d = new DocumentoPractica();
        d.setPractica(practica);
        d.setNombre(request.nombre());
        d.setDescripcion(request.descripcion());
        d.setEstado(request.estado() == null ? "PENDIENTE" : request.estado());
        d.setFecha(LocalDateTime.now());
        return toResponse(repository.save(d));
    }

    @Transactional
    public DocumentoPracticaResponse crearConArchivo(Long practicaId, String nombre, String descripcion, String estado, MultipartFile archivo) throws IOException {
        Practica practica = practicaRepository.findById(practicaId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Practica no encontrada"));
        if (archivo == null || archivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Archivo requerido");
        }
        String original = archivo.getOriginalFilename();
        String seguro = (original == null ? "archivo" : original).replaceAll("[^a-zA-Z0-9._-]", "_");
        String nombreArchivo = archivoStorageService.guardar(archivo, documentosDir);

        DocumentoPractica d = new DocumentoPractica();
        d.setPractica(practica);
        d.setNombre(nombre == null || nombre.isBlank() ? seguro : nombre);
        d.setDescripcion(descripcion);
        d.setArchivoNombre(nombreArchivo);
        d.setEstado(estado == null || estado.isBlank() ? "PENDIENTE" : estado);
        d.setFecha(LocalDateTime.now());
        return toResponse(repository.save(d));
    }

    @Transactional(readOnly = true)
    public Resource descargar(Long docId) {
        DocumentoPractica d = repository.findById(docId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Documento no encontrado"));
        if (d.getArchivoNombre() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Archivo no disponible");
        }
        try {
            byte[] bytes = archivoStorageService.leer(documentosDir, d.getArchivoNombre());
            return new org.springframework.core.io.ByteArrayResource(bytes, d.getArchivoNombre());
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Archivo no encontrado en disco");
        }
    }

    @Transactional
    public void eliminar(Long id) {
        DocumentoPractica d = repository.findById(id).orElse(null);
        if (d != null && d.getArchivoNombre() != null) {
            archivoStorageService.eliminar(documentosDir, d.getArchivoNombre());
        }
        repository.deleteById(id);
    }

    private DocumentoPracticaResponse toResponse(DocumentoPractica d) {
        return new DocumentoPracticaResponse(d.getId(), d.getPractica().getId(), d.getNombre(), d.getDescripcion(),
            d.getArchivoNombre(), d.getEstado(), d.getFecha());
    }
}