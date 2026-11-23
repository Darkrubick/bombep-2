package pe.edu.upeu.bomerp.practicas.convenio.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.upeu.bomerp.practicas.convenio.entity.ConvenioEmpresaCarrera;
import pe.edu.upeu.bomerp.practicas.convenio.repository.ConvenioEmpresaCarreraRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConvenioEmpresaCarreraService {

    private final ConvenioEmpresaCarreraRepository repository;

    @Transactional(readOnly = true)
    public boolean existeConvenioActivo(Long empresaId, Long carreraId) {
        return !repository.findByEmpresaIdAndCarreraIdAndEstado(empresaId, carreraId, "ACTIVO").isEmpty()
            && repository.findByEmpresaIdAndCarreraIdAndEstado(empresaId, carreraId, "ACTIVO").stream()
                .anyMatch(c -> c.getVacantesDisponibles() == null || c.getVacantesDisponibles() > 0);
    }

    @Transactional(readOnly = true)
    public List<ConvenioEmpresaCarrera> listar() {
        return repository.findAll();
    }

    @Transactional
    public void descontarVacante(Long empresaId, Long carreraId) {
        repository.findByEmpresaIdAndCarreraIdAndEstado(empresaId, carreraId, "ACTIVO").stream().findFirst().ifPresent(c -> {
            if (c.getVacantesDisponibles() != null && c.getVacantesDisponibles() > 0) {
                c.setVacantesDisponibles(c.getVacantesDisponibles() - 1);
                repository.save(c);
            }
        });
    }

    @Transactional
    public void asegurarConvenio(Long empresaId, Long carreraId, Integer vacantes) {
        if (repository.findByEmpresaIdAndCarreraId(empresaId, carreraId).isEmpty()) {
            ConvenioEmpresaCarrera c = new ConvenioEmpresaCarrera();
            c.setEmpresaId(empresaId);
            c.setCarreraId(carreraId);
            c.setVacantesDisponibles(vacantes == null ? 0 : vacantes);
            c.setEstado("ACTIVO");
            repository.save(c);
        }
    }

    @Transactional
    public void incrementarVacantesEmpresa(Long empresaId, int cantidad) {
        for (ConvenioEmpresaCarrera c : repository.findByEmpresaId(empresaId)) {
            int actual = c.getVacantesDisponibles() == null ? 0 : c.getVacantesDisponibles();
            c.setVacantesDisponibles(actual + cantidad);
            repository.save(c);
        }
    }
}