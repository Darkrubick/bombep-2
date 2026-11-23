package pe.edu.upeu.bomerp.practicas.convenio.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.bomerp.practicas.convenio.entity.Convenio;

public interface ConvenioRepository extends JpaRepository<Convenio, Long> {
    boolean existsByCodigoConvenio(String codigo);
    boolean existsByCodigoConvenioAndIdNot(String codigo, Long id);
}