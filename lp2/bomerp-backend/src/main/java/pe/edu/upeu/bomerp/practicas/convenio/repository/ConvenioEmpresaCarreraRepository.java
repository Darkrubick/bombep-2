package pe.edu.upeu.bomerp.practicas.convenio.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.bomerp.practicas.convenio.entity.ConvenioEmpresaCarrera;

import java.util.List;

public interface ConvenioEmpresaCarreraRepository extends JpaRepository<ConvenioEmpresaCarrera, Long> {
    List<ConvenioEmpresaCarrera> findByEmpresaIdAndCarreraIdAndEstado(Long empresaId, Long carreraId, String estado);
    List<ConvenioEmpresaCarrera> findByEmpresaIdAndCarreraId(Long empresaId, Long carreraId);

    List<ConvenioEmpresaCarrera> findByEmpresaId(Long empresaId);
}