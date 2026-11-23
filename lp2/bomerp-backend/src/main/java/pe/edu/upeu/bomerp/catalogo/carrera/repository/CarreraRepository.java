package pe.edu.upeu.bomerp.catalogo.carrera.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.bomerp.catalogo.carrera.entity.Carrera;

public interface CarreraRepository extends JpaRepository<Carrera, Long> {
    boolean existsByCodigo(String codigo);
}
