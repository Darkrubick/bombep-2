package pe.edu.upeu.bomerp.catalogo.supervisor.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.upeu.bomerp.catalogo.empresa.entity.Empresa;
import pe.edu.upeu.bomerp.catalogo.empresa.repository.EmpresaRepository;
import pe.edu.upeu.bomerp.catalogo.supervisor.dto.SupervisorEmpresaRequest;
import pe.edu.upeu.bomerp.catalogo.supervisor.dto.SupervisorEmpresaResponse;
import pe.edu.upeu.bomerp.catalogo.supervisor.entity.SupervisorEmpresa;
import pe.edu.upeu.bomerp.catalogo.supervisor.repository.SupervisorEmpresaRepository;
import pe.edu.upeu.bomerp.seguridad.keycloak.KeycloakAdminService;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SupervisorEmpresaService {

    private final SupervisorEmpresaRepository repository;
    private final EmpresaRepository empresaRepository;
    private final KeycloakAdminService keycloak;

    private SupervisorEmpresaResponse convertir(SupervisorEmpresa s) {
        return new SupervisorEmpresaResponse(
            s.getId(), s.getUsuarioId(),
            s.getEmpresa() == null ? null : s.getEmpresa().getId(),
            s.getEmpresa() == null ? null : s.getEmpresa().getNombre(),
            s.getNombres(), s.getApellidos(), s.getCargo(), s.getCorreoCorporativo(), s.getTelefono(), s.getEstado()
        );
    }

    @Transactional(readOnly = true)
    public List<SupervisorEmpresaResponse> listar() {
        return repository.findAll().stream().map(this::convertir).toList();
    }

    @Transactional(readOnly = true)
    public SupervisorEmpresaResponse obtener(Long id) { return convertir(buscar(id)); }

    private SupervisorEmpresa buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Supervisor no encontrado"));
    }

    private Empresa buscarEmpresa(Long id) {
        if (id == null) return null;
        return empresaRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Empresa no encontrada"));
    }

    @Transactional
    public SupervisorEmpresaResponse crear(SupervisorEmpresaRequest request) {
        if (repository.existsByCorreoCorporativo(request.correoCorporativo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya existe");
        }
        String usuarioId = null;
        if (request.password() != null && !request.password().isBlank()) {
            if (request.password().length() < 6) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contrasena debe tener al menos 6 caracteres");
            String[] partes = dividirNombre(request.nombres() + " " + (request.apellidos() == null ? "" : request.apellidos()));
            usuarioId = keycloak.crearUsuario(new KeycloakAdminService.NuevoUsuario(
                request.correoCorporativo(), request.password(), partes[0], partes[1],
                request.correoCorporativo(), "EMPRESA", Map.of()));
        }
        try {
            SupervisorEmpresa s = new SupervisorEmpresa();
            s.setUsuarioId(usuarioId);
            s.setEmpresa(buscarEmpresa(request.empresaId()));
            s.setNombres(request.nombres());
            s.setApellidos(request.apellidos());
            s.setCargo(request.cargo());
            s.setCorreoCorporativo(request.correoCorporativo());
            s.setTelefono(request.telefono());
            s.setEstado(request.estado());
            return convertir(repository.save(s));
        } catch (RuntimeException ex) {
            if (usuarioId != null) keycloak.eliminarUsuario(usuarioId);
            throw ex;
        }
    }

    @Transactional
    public SupervisorEmpresaResponse actualizar(Long id, SupervisorEmpresaRequest request) {
        SupervisorEmpresa s = buscar(id);
        if (!s.getCorreoCorporativo().equals(request.correoCorporativo()) && repository.existsByCorreoCorporativoAndIdNot(request.correoCorporativo(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya existe");
        }
        s.setEmpresa(buscarEmpresa(request.empresaId()));
        s.setNombres(request.nombres());
        s.setApellidos(request.apellidos());
        s.setCargo(request.cargo());
        s.setCorreoCorporativo(request.correoCorporativo());
        s.setTelefono(request.telefono());
        s.setEstado(request.estado());
        if (s.getUsuarioId() != null) {
            String[] partes = dividirNombre(request.nombres() + " " + (request.apellidos() == null ? "" : request.apellidos()));
            keycloak.actualizarUsuario(s.getUsuarioId(), new KeycloakAdminService.ActualizarUsuario(
                partes[0], partes[1], request.correoCorporativo(), "ACTIVO".equals(request.estado()), Map.of()));
        }
        return convertir(repository.save(s));
    }

    @Transactional
    public void eliminar(Long id) {
        SupervisorEmpresa s = buscar(id);
        if (s.getUsuarioId() != null) keycloak.eliminarUsuario(s.getUsuarioId());
        repository.delete(s);
    }

    private String[] dividirNombre(String completo) {
        if (completo == null) return new String[]{"", "-"};
        String trimmed = completo.trim();
        int sp = trimmed.indexOf(' ');
        if (sp < 0) return new String[]{trimmed, "-"};
        return new String[]{trimmed.substring(0, sp), trimmed.substring(sp + 1).trim()};
    }
}