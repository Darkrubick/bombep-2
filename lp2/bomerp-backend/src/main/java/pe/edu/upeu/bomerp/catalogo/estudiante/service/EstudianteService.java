package pe.edu.upeu.bomerp.catalogo.estudiante.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.upeu.bomerp.catalogo.carrera.entity.Carrera;
import pe.edu.upeu.bomerp.catalogo.carrera.repository.CarreraRepository;
import pe.edu.upeu.bomerp.catalogo.estudiante.dto.EstudianteRequest;
import pe.edu.upeu.bomerp.catalogo.estudiante.dto.EstudianteResponse;
import pe.edu.upeu.bomerp.catalogo.estudiante.entity.Estudiante;
import pe.edu.upeu.bomerp.catalogo.estudiante.repository.EstudianteRepository;
import pe.edu.upeu.bomerp.seguridad.keycloak.KeycloakAdminService;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EstudianteService {

    private final EstudianteRepository repository;
    private final CarreraRepository carreraRepository;
    private final KeycloakAdminService keycloak;

    private EstudianteResponse convertir(Estudiante e) {
        return new EstudianteResponse(
            e.getId(), e.getCodigo(), e.getNombre(), e.getApellidos(), e.getDocumentoIdentidad(), e.getEmail(), e.getTelefono(),
            e.getCarrera() == null ? null : e.getCarrera().getId(),
            e.getCarrera() == null ? null : e.getCarrera().getNombre(),
            e.getCicloActual(), e.getEstado()
        );
    }

    @Transactional(readOnly = true)
    public List<EstudianteResponse> listar() {
        return repository.findAll().stream().map(this::convertir).toList();
    }

    @Transactional(readOnly = true)
    public EstudianteResponse obtener(Long id) { return convertir(buscar(id)); }

    public Estudiante obtenerEntidad(Long id) { return buscar(id); }

    @Transactional
    public void sincronizarDesdeJwt(String sub, String username, String givenName, String familyName, String email) {
        Estudiante e = null;
        if (sub != null && !sub.isBlank()) {
            e = repository.findAll().stream().filter(x -> sub.equals(x.getKeycloakUserId())).findFirst().orElse(null);
        }
        if (e == null && username != null && !username.isBlank()) {
            e = repository.findByCodigo(username).orElse(null);
        }
        if (e == null && email != null && !email.isBlank()) {
            e = repository.findAll().stream().filter(x -> email.equalsIgnoreCase(x.getEmail())).findFirst().orElse(null);
        }
        if (e == null) return;
        if (e.getKeycloakUserId() == null || e.getKeycloakUserId().isBlank()) e.setKeycloakUserId(sub);
        if ((e.getApellidos() == null || e.getApellidos().isBlank()) && familyName != null && !familyName.isBlank()) {
            e.setApellidos(familyName);
        }
        if ((e.getNombre() == null || e.getNombre().isBlank()) && givenName != null && !givenName.isBlank()) {
            e.setNombre(givenName);
        }
        if (email != null && !email.isBlank() && (e.getEmail() == null || e.getEmail().isBlank())) {
            e.setEmail(email);
        }
        repository.save(e);
    }

    @Transactional(readOnly = true)
    public EstudianteResponse buscarPorCodigo(String codigo) {
        return repository.findByCodigo(codigo).map(this::convertir).orElse(null);
    }

    @Transactional(readOnly = true)
    public Long idPorToken(String sub, String preferredUsername) {
        if (sub != null && !sub.isBlank()) {
            var porSub = repository.findAll().stream().filter(e -> sub.equals(e.getKeycloakUserId())).findFirst();
            if (porSub.isPresent()) return porSub.get().getId();
        }
        if (preferredUsername != null && !preferredUsername.isBlank()) {
            var porCodigo = repository.findByCodigo(preferredUsername);
            if (porCodigo.isPresent()) return porCodigo.get().getId();
        }
        return null;
    }

    private Estudiante buscar(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Estudiante no encontrado"));
    }

    public EstudianteResponse crear(EstudianteRequest request) {
        if (request.password() == null || request.password().isBlank() || request.password().length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña es obligatoria y debe tener al menos 6 caracteres");
        }
        String codigo = request.codigo() == null || request.codigo().isBlank()
                ? siguienteCodigo()
                : request.codigo().trim();
        if (repository.existsByCodigo(codigo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El codigo ya existe");
        }
        Map<String, List<String>> atributos = request.carreraId() == null
                ? Map.of()
                : Map.of("carreraId", List.of(String.valueOf(request.carreraId())));
        String[] partes = dividirNombre(request.nombre());
        String keycloakId = keycloak.crearUsuario(new KeycloakAdminService.NuevoUsuario(
                codigo, request.password(), partes[0], partes[1],
                request.email(), "ESTUDIANTE", atributos));
        try {
            Estudiante e = new Estudiante();
            e.setCodigo(codigo);
            e.setNombre(request.nombre());
            e.setApellidos(request.apellidos());
            e.setDocumentoIdentidad(request.documentoIdentidad());
            e.setEmail(request.email());
            e.setTelefono(request.telefono());
            e.setCicloActual(request.cicloActual());
            e.setEstado(request.estado());
            aplicarCarrera(e, request.carreraId());
            e.setKeycloakUserId(keycloakId);
            return convertir(repository.save(e));
        } catch (RuntimeException ex) {
            keycloak.eliminarUsuario(keycloakId);
            throw ex;
        }
    }

    private String siguienteCodigo() {
        int siguiente = repository.findAll().stream()
                .map(Estudiante::getCodigo)
                .filter(c -> c != null && c.startsWith("EST-"))
                .mapToInt(c -> {
                    try { return Integer.parseInt(c.substring(4)); } catch (NumberFormatException e) { return 0; }
                })
                .max().orElse(0) + 1;
        return String.format("EST-%03d", siguiente);
    }

    private void aplicarCarrera(Estudiante e, Long carreraId) {
        if (carreraId != null) {
            Carrera c = carreraRepository.findById(carreraId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Carrera no encontrada"));
            e.setCarrera(c);
        } else {
            e.setCarrera(null);
        }
    }

    @Transactional
    public EstudianteResponse actualizar(Long id, EstudianteRequest request) {
        Estudiante e = buscar(id);
        if (!e.getCodigo().equals(request.codigo()) && repository.existsByCodigoAndIdNot(request.codigo(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El codigo ya existe");
        }
        asignar(e, request);
        if (e.getKeycloakUserId() != null) {
            Map<String, List<String>> atributos = request.carreraId() == null
                    ? Map.of()
                    : Map.of("carreraId", List.of(String.valueOf(request.carreraId())));
            String[] partes = dividirNombre(request.nombre());
            keycloak.actualizarUsuario(e.getKeycloakUserId(), new KeycloakAdminService.ActualizarUsuario(
                    partes[0], partes[1], request.email(),
                    "ACTIVO".equals(request.estado()), atributos));
        }
        return convertir(repository.save(e));
    }

    @Transactional
    public void eliminar(Long id) {
        Estudiante e = buscar(id);
        if (e.getKeycloakUserId() != null) {
            keycloak.eliminarUsuario(e.getKeycloakUserId());
        }
        repository.delete(e);
    }

    private String[] dividirNombre(String completo) {
        if (completo == null) return new String[]{"", "-"};
        String trimmed = completo.trim();
        int sp = trimmed.indexOf(' ');
        if (sp < 0) return new String[]{trimmed, "-"};
        return new String[]{trimmed.substring(0, sp), trimmed.substring(sp + 1).trim()};
    }

    private void asignar(Estudiante e, EstudianteRequest r) {
        e.setCodigo(r.codigo());
        e.setNombre(r.nombre());
        e.setApellidos(r.apellidos());
        e.setDocumentoIdentidad(r.documentoIdentidad());
        e.setEmail(r.email());
        e.setTelefono(r.telefono());
        e.setCicloActual(r.cicloActual());
        e.setEstado(r.estado());
        if (r.carreraId() != null) {
            Carrera c = carreraRepository.findById(r.carreraId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Carrera no encontrada"));
            e.setCarrera(c);
        } else {
            e.setCarrera(null);
        }
    }
}
