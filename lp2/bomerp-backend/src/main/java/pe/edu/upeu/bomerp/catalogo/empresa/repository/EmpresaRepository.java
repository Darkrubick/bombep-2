package pe.edu.upeu.bomerp.catalogo.empresa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.bomerp.catalogo.empresa.entity.Empresa;

public interface EmpresaRepository extends JpaRepository<Empresa, Long> {
    boolean existsByCodigo(String codigo);
    boolean existsByCodigoAndIdNot(String codigo, Long id);
}
