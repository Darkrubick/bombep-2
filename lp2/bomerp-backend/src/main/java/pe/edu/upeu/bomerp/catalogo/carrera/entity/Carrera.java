package pe.edu.upeu.bomerp.catalogo.carrera.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "CARRERAS", schema = "BOM_CATALOGO")
@Getter
@Setter
@NoArgsConstructor
public class Carrera {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "NOMBRE", nullable = false, length = 100)
    private String nombre;

    @Column(name = "CODIGO", nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(name = "DESCRIPCION", length = 200)
    private String descripcion;

    @Column(name = "FACULTAD", length = 150)
    private String facultad;

    @Column(name = "HORAS_TOTALES_GRADUACION")
    private Integer horasTotalesGraduacion;

    @Column(name = "ESTADO", nullable = false, length = 20)
    private String estado = "ACTIVO";
}
