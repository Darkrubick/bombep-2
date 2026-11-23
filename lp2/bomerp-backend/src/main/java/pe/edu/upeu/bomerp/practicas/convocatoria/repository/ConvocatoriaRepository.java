package pe.edu.upeu.bomerp.practicas.convocatoria.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.bomerp.practicas.convocatoria.entity.ConvocatoriaPractica;

public interface ConvocatoriaRepository extends JpaRepository<ConvocatoriaPractica, Long> {
}