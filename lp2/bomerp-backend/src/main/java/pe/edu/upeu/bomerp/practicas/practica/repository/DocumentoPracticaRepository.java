package pe.edu.upeu.bomerp.practicas.practica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.bomerp.practicas.practica.entity.DocumentoPractica;

import java.util.List;

public interface DocumentoPracticaRepository extends JpaRepository<DocumentoPractica, Long> {
    List<DocumentoPractica> findByPracticaId(Long practicaId);
}