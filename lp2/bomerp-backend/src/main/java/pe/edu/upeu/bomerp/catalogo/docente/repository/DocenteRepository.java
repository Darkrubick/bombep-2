package pe.edu.upeu.bomerp.catalogo.docente.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.bomerp.catalogo.docente.entity.Docente;

public interface DocenteRepository extends JpaRepository<Docente, Long> {
    boolean existsByCodigo(String codigo);
    boolean existsByCodigoAndIdNot(String codigo, Long id);
    java.util.Optional<Docente> findByKeycloakUserId(String keycloakUserId);
    java.util.Optional<Docente> findByCodigo(String codigo);
}
