package pe.edu.upeu.bomerp.catalogo.modalidad.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.bomerp.catalogo.modalidad.entity.ModalidadPractica;

public interface ModalidadPracticaRepository extends JpaRepository<ModalidadPractica, Long> {
    boolean existsByNombre(String nombre);
}