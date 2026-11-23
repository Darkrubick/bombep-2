package pe.edu.upeu.bomerp.practicas.practica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.bomerp.practicas.practica.entity.SeguimientoPractica;

import java.util.List;

public interface SeguimientoPracticaRepository extends JpaRepository<SeguimientoPractica, Long> {
    List<SeguimientoPractica> findByPracticaId(Long practicaId);
}