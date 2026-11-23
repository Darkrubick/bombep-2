package pe.edu.upeu.bomerp.practicas.expediente.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.bomerp.practicas.expediente.entity.ExpedientePractica;

public interface ExpedienteRepository extends JpaRepository<ExpedientePractica, Long> {
    java.util.Optional<ExpedientePractica> findByPracticaId(Long practicaId);
}