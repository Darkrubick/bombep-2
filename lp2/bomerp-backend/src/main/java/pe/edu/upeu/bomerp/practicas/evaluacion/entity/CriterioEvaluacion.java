package pe.edu.upeu.bomerp.practicas.evaluacion.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "CRITERIO_EVALUACION", schema = "BOM_CATALOGO")
@Getter
@Setter
@NoArgsConstructor
public class CriterioEvaluacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "CODIGO", length = 30, unique = true)
    private String codigo;

    @Column(name = "NOMBRE", length = 150)
    private String nombre;

    @Column(name = "NOMBRE_CRITERIO", length = 150)
    private String nombreCriterio;

    @Column(name = "DESCRIPCION", length = 500)
    private String descripcion;

    @Column(name = "MODALIDAD_ID")
    private Long modalidadId;

    @Column(name = "EVALUADOR_ROL", length = 30)
    private String evaluadorRol;

    @Column(name = "PUNTAJE_MAXIMO", precision = 5, scale = 2)
    private java.math.BigDecimal puntajeMaximo;

    @Column(name = "PESO_PORCENTUAL", precision = 5, scale = 2)
    private java.math.BigDecimal pesoPorcentual;

    @Column(name = "ESTADO", length = 20)
    private String estado = "ACTIVO";
}