package pe.edu.upeu.bomerp.practicas.expediente.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.bomerp.practicas.expediente.entity.ExpedienteDetalle;

public interface ExpedienteDetalleRepository extends JpaRepository<ExpedienteDetalle, Long> {
}