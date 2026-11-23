package pe.edu.upeu.bomerp.practicas.convenio.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.upeu.bomerp.catalogo.empresa.service.EmpresaService;
import pe.edu.upeu.bomerp.practicas.convenio.dto.ConvenioRequest;
import pe.edu.upeu.bomerp.practicas.convenio.dto.ConvenioResponse;
import pe.edu.upeu.bomerp.practicas.convenio.entity.Convenio;
import pe.edu.upeu.bomerp.practicas.convenio.repository.ConvenioRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConvenioService {

    private final ConvenioRepository repository;
    private final EmpresaService empresaService;

    private ConvenioResponse convertir(Convenio c) {
        String empresaNombre = null;
        try { empresaNombre = empresaService.obtener(c.getEmpresaId()).nombre(); } catch (Exception ignored) {}
        return new ConvenioResponse(
            c.getId(), c.getCodigoConvenio(), c.getEmpresaId(), empresaNombre,
            c.getTipoConvenio(), c.getFechaInicio(), c.getFechaVencimiento(), c.getArchivoUrl(), c.getEstado()
        );
    }

    @Transactional(readOnly = true)
    public List<ConvenioResponse> listar() {
        return repository.findAll().stream().map(this::convertir).toList();
    }

    @Transactional(readOnly = true)
    public ConvenioResponse obtener(Long id) { return convertir(buscar(id)); }

    private Convenio buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Convenio no encontrado"));
    }

    private void validarFechas(java.time.LocalDate inicio, java.time.LocalDate fin) {
        if (inicio == null || fin == null || !fin.isAfter(inicio)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha de vencimiento debe ser mayor a la fecha de inicio");
        }
    }

    @Transactional
    public ConvenioResponse crear(ConvenioRequest request) {
        validarFechas(request.fechaInicio(), request.fechaVencimiento());
        String codigo = request.codigoConvenio() == null || request.codigoConvenio().isBlank()
                ? siguienteCodigo()
                : request.codigoConvenio().trim();
        if (repository.existsByCodigoConvenio(codigo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El codigo ya existe");
        }
        empresaService.obtener(request.empresaId());
        Convenio c = new Convenio();
        c.setCodigoConvenio(codigo);
        c.setEmpresaId(request.empresaId());
        c.setTipoConvenio(request.tipoConvenio());
        c.setFechaInicio(request.fechaInicio());
        c.setFechaVencimiento(request.fechaVencimiento());
        c.setArchivoUrl(request.archivoUrl());
        c.setEstado(request.estado());
        return convertir(repository.save(c));
    }

    @Transactional
    public ConvenioResponse actualizar(Long id, ConvenioRequest request) {
        validarFechas(request.fechaInicio(), request.fechaVencimiento());
        Convenio c = buscar(id);
        if (request.codigoConvenio() != null && !request.codigoConvenio().isBlank() && !c.getCodigoConvenio().equals(request.codigoConvenio().trim())
                && repository.existsByCodigoConvenioAndIdNot(request.codigoConvenio().trim(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El codigo ya existe");
        }
        if (request.codigoConvenio() != null && !request.codigoConvenio().isBlank()) {
            c.setCodigoConvenio(request.codigoConvenio().trim());
        }
        empresaService.obtener(request.empresaId());
        c.setEmpresaId(request.empresaId());
        c.setTipoConvenio(request.tipoConvenio());
        c.setFechaInicio(request.fechaInicio());
        c.setFechaVencimiento(request.fechaVencimiento());
        c.setArchivoUrl(request.archivoUrl());
        c.setEstado(request.estado());
        return convertir(repository.save(c));
    }

    @Transactional
    public void eliminar(Long id) { repository.delete(buscar(id)); }

    private String siguienteCodigo() {
        int siguiente = repository.findAll().stream()
                .map(Convenio::getCodigoConvenio)
                .filter(c -> c != null && c.startsWith("CONV-"))
                .mapToInt(c -> { try { return Integer.parseInt(c.substring(5)); } catch (NumberFormatException e) { return 0; } })
                .max().orElse(0) + 1;
        return String.format("CONV-%03d", siguiente);
    }
}