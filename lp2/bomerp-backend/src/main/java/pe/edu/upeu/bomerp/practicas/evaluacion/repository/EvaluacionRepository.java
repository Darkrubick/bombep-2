package pe.edu.upeu.bomerp.practicas.evaluacion.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.bomerp.practicas.evaluacion.entity.EvaluacionPractica;

public interface EvaluacionRepository extends JpaRepository<EvaluacionPractica, Long> {
}