package pe.edu.upeu.bomerp.practicas.convocatoria.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.bomerp.practicas.convocatoria.entity.ConvocatoriaCarrera;

import java.util.List;

public interface ConvocatoriaCarreraRepository extends JpaRepository<ConvocatoriaCarrera, Long> {
    List<ConvocatoriaCarrera> findByConvocatoriaId(Long convocatoriaId);
}