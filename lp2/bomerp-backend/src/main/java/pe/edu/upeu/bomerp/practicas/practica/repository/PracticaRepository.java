package pe.edu.upeu.bomerp.practicas.practica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.bomerp.practicas.practica.entity.Practica;
import java.util.List;

public interface PracticaRepository extends JpaRepository<Practica, Long> {
    List<Practica> findByEstudianteIdOrderByFechaInicioDesc(Long estudianteId);
    List<Practica> findByDocenteId(Long docenteId);
}
