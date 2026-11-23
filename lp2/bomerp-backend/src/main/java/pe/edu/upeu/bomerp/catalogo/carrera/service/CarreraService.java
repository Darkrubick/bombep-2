package pe.edu.upeu.bomerp.catalogo.carrera.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import lombok.RequiredArgsConstructor;

import pe.edu.upeu.bomerp.catalogo.carrera.dto.*;
import pe.edu.upeu.bomerp.catalogo.carrera.entity.Carrera;
import pe.edu.upeu.bomerp.catalogo.carrera.repository.CarreraRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CarreraService {

    private final CarreraRepository repository;

    private CarreraResponse convertir(Carrera c) {
        return new CarreraResponse(
            c.getId(),
            c.getNombre(),
            c.getCodigo(),
            c.getDescripcion(),
            c.getFacultad(),
            c.getHorasTotalesGraduacion(),
            c.getEstado()
        );
    }

    @Transactional(readOnly = true)
    public List<CarreraResponse> listar() {
        return repository.findAll().stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional(readOnly = true)
    public CarreraResponse obtener(Long id) {
        return convertir(buscar(id));
    }

    @Transactional(readOnly = true)
    public Carrera obtenerEntidad(Long id) {
        return buscar(id);
    }

    private Carrera buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Carrera no encontrada"));
    }

    @Transactional
    public CarreraResponse crear(CarreraRequest request) {
        String codigo = request.codigo() == null || request.codigo().isBlank()
                ? siguienteCodigo()
                : request.codigo().trim();
        if (repository.existsByCodigo(codigo)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "El codigo ya existe");
        }

        Carrera carrera = new Carrera();
        carrera.setCodigo(codigo);
        carrera.setNombre(request.nombre());
        carrera.setDescripcion(request.descripcion());
        carrera.setFacultad(request.facultad());
        carrera.setHorasTotalesGraduacion(request.horasTotalesGraduacion());
        carrera.setEstado(request.estado());

        return convertir(repository.save(carrera));
    }

    private String siguienteCodigo() {
        int siguiente = repository.findAll().stream()
                .map(Carrera::getCodigo)
                .filter(c -> c != null && c.startsWith("CAR-"))
                .mapToInt(c -> { try { return Integer.parseInt(c.substring(4)); } catch (NumberFormatException e) { return 0; } })
                .max().orElse(0) + 1;
        return String.format("CAR-%03d", siguiente);
    }

    @Transactional
    public CarreraResponse actualizar(Long id, CarreraRequest request) {
        Carrera carrera = buscar(id);

        if (!carrera.getCodigo().equals(request.codigo())
                && repository.existsByCodigo(request.codigo())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "El codigo ya existe");
        }

        asignarDatos(carrera, request);

        return convertir(repository.save(carrera));
    }

    @Transactional
    public void eliminar(Long id) {
        Carrera carrera = buscar(id);
        repository.delete(carrera);
    }

    private void asignarDatos(Carrera carrera, CarreraRequest request) {
        carrera.setNombre(request.nombre());
        carrera.setCodigo(request.codigo());
        carrera.setDescripcion(request.descripcion());
        carrera.setFacultad(request.facultad());
        carrera.setHorasTotalesGraduacion(request.horasTotalesGraduacion());
        carrera.setEstado(request.estado());
    }
}