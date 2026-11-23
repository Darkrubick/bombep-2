package pe.edu.upeu.bomerp.catalogo.docente.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.upeu.bomerp.catalogo.carrera.entity.Carrera;
import pe.edu.upeu.bomerp.catalogo.carrera.repository.CarreraRepository;
import pe.edu.upeu.bomerp.catalogo.docente.dto.DocenteRequest;
import pe.edu.upeu.bomerp.catalogo.docente.dto.DocenteResponse;
import pe.edu.upeu.bomerp.catalogo.docente.entity.Docente;
import pe.edu.upeu.bomerp.catalogo.docente.repository.DocenteRepository;
import pe.edu.upeu.bomerp.seguridad.keycloak.KeycloakAdminService;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DocenteService {

    private final DocenteRepository repository;
    private final CarreraRepository carreraRepository;
    private final KeycloakAdminService keycloak;

    private DocenteResponse convertir(Docente d) {
        return new DocenteResponse(
            d.getId(), d.getCodigo(), d.getNombre(), d.getApellidos(), d.getDocumentoIdentidad(), d.getEmail(), d.getTelefono(),
            d.getCarrera() == null ? null : d.getCarrera().getId(),
            d.getCarrera() == null ? null : d.getCarrera().getNombre(),
            d.getEstado()
        );
    }

    @Transactional(readOnly = true)
    public List<DocenteResponse> listar() {
        return repository.findAll().stream().map(this::convertir).toList();
    }

    @Transactional(readOnly = true)
    public DocenteResponse obtener(Long id) { return convertir(buscar(id)); }

    @Transactional
    public void sincronizarDesdeJwt(String sub, String username, String givenName, String familyName, String email) {
        Docente d = null;
        if (sub != null && !sub.isBlank()) {
            d = repository.findByKeycloakUserId(sub).orElse(null);
        }
        if (d == null && username != null && !username.isBlank()) {
            d = repository.findByCodigo(username).orElse(null);
        }
        if (d == null && email != null && !email.isBlank()) {
            d = repository.findAll().stream().filter(x -> email.equalsIgnoreCase(x.getEmail())).findFirst().orElse(null);
        }
        if (d == null) return;
        if (d.getKeycloakUserId() == null || d.getKeycloakUserId().isBlank()) d.setKeycloakUserId(sub);
        if ((d.getApellidos() == null || d.getApellidos().isBlank()) && familyName != null && !familyName.isBlank()) {
            d.setApellidos(familyName);
        }
        if ((d.getNombre() == null || d.getNombre().isBlank()) && givenName != null && !givenName.isBlank()) {
            d.setNombre(givenName);
        }
        if (email != null && !email.isBlank() && (d.getEmail() == null || d.getEmail().isBlank())) {
            d.setEmail(email);
        }
        repository.save(d);
    }

    @Transactional(readOnly = true)
    public Long idPorToken(String sub, String preferredUsername) {
        if (sub != null && !sub.isBlank()) {
            var porSub = repository.findByKeycloakUserId(sub);
            if (porSub.isPresent()) return porSub.get().getId();
        }
        if (preferredUsername != null && !preferredUsername.isBlank()) {
            var porCodigo = repository.findByCodigo(preferredUsername);
            if (porCodigo.isPresent()) return porCodigo.get().getId();
        }
        return null;
    }

    @Transactional(readOnly = true)
    public Docente obtenerEntidad(Long id) { return buscar(id); }

    private Docente buscar(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Docente no encontrado"));
    }

    public DocenteResponse crear(DocenteRequest request) {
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
                request.email(), "DOCENTE", atributos));
        try {
            Docente d = new Docente();
            d.setCodigo(codigo);
            d.setNombre(request.nombre());
            d.setApellidos(request.apellidos());
            d.setDocumentoIdentidad(request.documentoIdentidad());
            d.setEmail(request.email());
            d.setTelefono(request.telefono());
            d.setEstado(request.estado());
            aplicarCarrera(d, request.carreraId());
            d.setKeycloakUserId(keycloakId);
            return convertir(repository.save(d));
        } catch (RuntimeException ex) {
            keycloak.eliminarUsuario(keycloakId);
            throw ex;
        }
    }

    private String siguienteCodigo() {
        int siguiente = repository.findAll().stream()
                .map(Docente::getCodigo)
                .filter(c -> c != null && c.startsWith("DOC-"))
                .mapToInt(c -> {
                    try { return Integer.parseInt(c.substring(4)); } catch (NumberFormatException e) { return 0; }
                })
                .max().orElse(0) + 1;
        return String.format("DOC-%03d", siguiente);
    }

    private void aplicarCarrera(Docente d, Long carreraId) {
        if (carreraId != null) {
            Carrera c = carreraRepository.findById(carreraId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Carrera no encontrada"));
            d.setCarrera(c);
        } else {
            d.setCarrera(null);
        }
    }

    @Transactional
    public DocenteResponse actualizar(Long id, DocenteRequest request) {
        Docente d = buscar(id);
        if (!d.getCodigo().equals(request.codigo()) && repository.existsByCodigoAndIdNot(request.codigo(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El codigo ya existe");
        }
        asignar(d, request);
        if (d.getKeycloakUserId() != null) {
            Map<String, List<String>> atributos = request.carreraId() == null
                    ? Map.of()
                    : Map.of("carreraId", List.of(String.valueOf(request.carreraId())));
            String[] partes = dividirNombre(request.nombre());
            keycloak.actualizarUsuario(d.getKeycloakUserId(), new KeycloakAdminService.ActualizarUsuario(
                    partes[0], partes[1], request.email(),
                    "ACTIVO".equals(request.estado()), atributos));
        }
        return convertir(repository.save(d));
    }

    @Transactional
    public void eliminar(Long id) {
        Docente d = buscar(id);
        if (d.getKeycloakUserId() != null) {
            keycloak.eliminarUsuario(d.getKeycloakUserId());
        }
        repository.delete(d);
    }

    private String[] dividirNombre(String completo) {
        if (completo == null) return new String[]{"", "-"};
        String trimmed = completo.trim();
        int sp = trimmed.indexOf(' ');
        if (sp < 0) return new String[]{trimmed, "-"};
        return new String[]{trimmed.substring(0, sp), trimmed.substring(sp + 1).trim()};
    }

    private void asignar(Docente d, DocenteRequest r) {
        d.setCodigo(r.codigo());
        d.setNombre(r.nombre());
        d.setApellidos(r.apellidos());
        d.setDocumentoIdentidad(r.documentoIdentidad());
        d.setEmail(r.email());
        d.setTelefono(r.telefono());
        d.setEstado(r.estado());
        if (r.carreraId() != null) {
            Carrera c = carreraRepository.findById(r.carreraId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Carrera no encontrada"));
            d.setCarrera(c);
        } else {
            d.setCarrera(null);
        }
    }
}
