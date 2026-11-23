package pe.edu.upeu.bomerp.catalogo.supervisor.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.bomerp.catalogo.supervisor.entity.SupervisorEmpresa;

public interface SupervisorEmpresaRepository extends JpaRepository<SupervisorEmpresa, Long> {
    boolean existsByCorreoCorporativo(String correo);
    boolean existsByCorreoCorporativoAndIdNot(String correo, Long id);
}