package pe.edu.upeu.bomerp.practicas.convocatoria.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.bomerp.practicas.convocatoria.entity.PostulacionPractica;

import java.util.List;

public interface PostulacionRepository extends JpaRepository<PostulacionPractica, Long> {
    List<PostulacionPractica> findByConvocatoriaId(Long convocatoriaId);
    List<PostulacionPractica> findByEstudianteId(Long estudianteId);
}