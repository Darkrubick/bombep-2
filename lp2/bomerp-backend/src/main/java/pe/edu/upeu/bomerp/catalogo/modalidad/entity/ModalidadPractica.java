package pe.edu.upeu.bomerp.catalogo.modalidad.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "MODALIDADES_PRACTICA", schema = "BOM_CATALOGO")
@Getter
@Setter
@NoArgsConstructor
public class ModalidadPractica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "NOMBRE", nullable = false, length = 100)
    private String nombre;

    @Column(name = "DESCRIPCION", length = 500)
    private String descripcion;

    @Column(name = "HORAS_MINIMAS_REQUERIDAS", nullable = false)
    private Integer horasMinimasRequeridas = 0;

    @Column(name = "ESTADO", nullable = false, length = 20)
    private String estado = "ACTIVO";
}