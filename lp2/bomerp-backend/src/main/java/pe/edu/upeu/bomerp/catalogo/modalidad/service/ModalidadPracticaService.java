package pe.edu.upeu.bomerp.catalogo.modalidad.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.upeu.bomerp.catalogo.modalidad.dto.ModalidadPracticaRequest;
import pe.edu.upeu.bomerp.catalogo.modalidad.dto.ModalidadPracticaResponse;
import pe.edu.upeu.bomerp.catalogo.modalidad.entity.ModalidadPractica;
import pe.edu.upeu.bomerp.catalogo.modalidad.repository.ModalidadPracticaRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ModalidadPracticaService {

    private final ModalidadPracticaRepository repository;

    private ModalidadPracticaResponse convertir(ModalidadPractica m) {
        return new ModalidadPracticaResponse(m.getId(), m.getNombre(), m.getDescripcion(), m.getHorasMinimasRequeridas(), m.getEstado());
    }

    @Transactional(readOnly = true)
    public List<ModalidadPracticaResponse> listar() {
        return repository.findAll().stream().map(this::convertir).toList();
    }

    @Transactional(readOnly = true)
    public ModalidadPracticaResponse obtener(Long id) { return convertir(buscar(id)); }

    private ModalidadPractica buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Modalidad no encontrada"));
    }

    @Transactional
    public ModalidadPracticaResponse crear(ModalidadPracticaRequest request) {
        ModalidadPractica m = new ModalidadPractica();
        m.setNombre(request.nombre());
        m.setDescripcion(request.descripcion());
        m.setHorasMinimasRequeridas(request.horasMinimasRequeridas() == null ? 0 : request.horasMinimasRequeridas());
        m.setEstado(request.estado());
        return convertir(repository.save(m));
    }

    @Transactional
    public ModalidadPracticaResponse actualizar(Long id, ModalidadPracticaRequest request) {
        ModalidadPractica m = buscar(id);
        m.setNombre(request.nombre());
        m.setDescripcion(request.descripcion());
        m.setHorasMinimasRequeridas(request.horasMinimasRequeridas() == null ? m.getHorasMinimasRequeridas() : request.horasMinimasRequeridas());
        m.setEstado(request.estado());
        return convertir(repository.save(m));
    }

    @Transactional
    public void eliminar(Long id) { repository.delete(buscar(id)); }
}