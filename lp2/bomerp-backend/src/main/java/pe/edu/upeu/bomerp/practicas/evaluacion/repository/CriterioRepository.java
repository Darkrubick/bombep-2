package pe.edu.upeu.bomerp.practicas.evaluacion.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.bomerp.practicas.evaluacion.entity.CriterioEvaluacion;

import java.util.List;

public interface CriterioRepository extends JpaRepository<CriterioEvaluacion, Long> {
    List<CriterioEvaluacion> findByModalidadIdAndEvaluadorRol(Long modalidadId, String evaluadorRol);
}