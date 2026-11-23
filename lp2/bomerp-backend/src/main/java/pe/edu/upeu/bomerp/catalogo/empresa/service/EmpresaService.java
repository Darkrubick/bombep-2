package pe.edu.upeu.bomerp.catalogo.empresa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.upeu.bomerp.catalogo.empresa.dto.EmpresaRequest;
import pe.edu.upeu.bomerp.catalogo.empresa.dto.EmpresaResponse;
import pe.edu.upeu.bomerp.catalogo.empresa.entity.Empresa;
import pe.edu.upeu.bomerp.catalogo.empresa.repository.EmpresaRepository;
import pe.edu.upeu.bomerp.practicas.convenio.service.ConvenioEmpresaCarreraService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmpresaService {

    private final EmpresaRepository repository;
    private final ConvenioEmpresaCarreraService convenioService;

    private EmpresaResponse convertir(Empresa e) {
        return new EmpresaResponse(
            e.getId(), e.getCodigo(), e.getNombre(), e.getRazonSocial(), e.getNombreComercial(), e.getRuc(), e.getEmail(),
            e.getTelefono(), e.getDireccion(), e.getCiudad(), e.getRubro(), e.getPersonaContacto(), e.getWebUrl(),
            e.getCodigoConvenio(), e.getTipoConvenio(), e.getFechaInicioConvenio(), e.getFechaFinConvenio(),
            e.getArchivoConvenioUrl(), e.getVacantesTotales(), e.getVacantesDisponibles(), e.getEstado()
        );
    }

    @Transactional(readOnly = true)
    public List<EmpresaResponse> listar() {
        return repository.findAll().stream().map(this::convertir).toList();
    }

    @Transactional(readOnly = true)
    public EmpresaResponse obtener(Long id) { return convertir(buscar(id)); }

    private Empresa buscar(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Empresa no encontrada"));
    }

    @Transactional
    public EmpresaResponse crear(EmpresaRequest request) {
        String codigo = request.codigo() == null || request.codigo().isBlank()
                ? siguienteCodigo()
                : request.codigo().trim();
        if (repository.existsByCodigo(codigo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El codigo ya existe");
        }
        Empresa e = new Empresa();
        e.setCodigo(codigo);
        aplicar(e, request);
        return convertir(repository.save(e));
    }

    @Transactional
    public EmpresaResponse actualizar(Long id, EmpresaRequest request) {
        Empresa e = buscar(id);
        aplicar(e, request);
        return convertir(repository.save(e));
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    @Transactional
    public void decrementarVacante(Long empresaId) {
        Empresa e = buscar(empresaId);
        if (e.getVacantesDisponibles() != null && e.getVacantesDisponibles() > 0) {
            e.setVacantesDisponibles(e.getVacantesDisponibles() - 1);
            repository.save(e);
        }
    }

    @Transactional
    public void incrementarVacante(Long empresaId) {
        Empresa e = buscar(empresaId);
        if (e.getVacantesDisponibles() != null && e.getVacantesTotales() != null
                && e.getVacantesDisponibles() < e.getVacantesTotales()) {
            e.setVacantesDisponibles(e.getVacantesDisponibles() + 1);
            repository.save(e);
        }
    }

    @Transactional
    public EmpresaResponse generarVacantes(Long empresaId, int cantidad) {
        if (cantidad <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad debe ser mayor a cero");
        }
        Empresa e = buscar(empresaId);
        int totales = e.getVacantesTotales() == null ? 0 : e.getVacantesTotales();
        int disponibles = e.getVacantesDisponibles() == null ? 0 : e.getVacantesDisponibles();
        e.setVacantesTotales(totales + cantidad);
        e.setVacantesDisponibles(disponibles + cantidad);
        repository.save(e);
        try { convenioService.incrementarVacantesEmpresa(empresaId, cantidad); } catch (Exception ignored) {}
        return convertir(e);
    }

    private String siguienteCodigo() {
        int siguiente = repository.findAll().stream()
                .map(Empresa::getCodigo)
                .filter(c -> c != null && c.startsWith("EMP-"))
                .mapToInt(c -> { try { return Integer.parseInt(c.substring(4)); } catch (NumberFormatException e) { return 0; } })
                .max().orElse(0) + 1;
        return String.format("EMP-%03d", siguiente);
    }

    private void aplicar(Empresa e, EmpresaRequest r) {
        e.setNombre(r.nombre());
        e.setRazonSocial(r.razonSocial());
        e.setNombreComercial(r.nombreComercial());
        e.setRuc(r.ruc());
        e.setEmail(r.email());
        e.setTelefono(r.telefono());
        e.setDireccion(r.direccion());
        e.setCiudad(r.ciudad());
        e.setRubro(r.rubro());
        e.setPersonaContacto(r.personaContacto());
        e.setWebUrl(r.webUrl());
        e.setCodigoConvenio(r.codigoConvenio());
        e.setTipoConvenio(r.tipoConvenio());
        e.setFechaInicioConvenio(r.fechaInicioConvenio());
        e.setFechaFinConvenio(r.fechaFinConvenio());
        e.setArchivoConvenioUrl(r.archivoConvenioUrl());
        e.setVacantesTotales(r.vacantesTotales());
        e.setVacantesDisponibles(r.vacantesDisponibles());
        e.setEstado(r.estado());
    }
}
