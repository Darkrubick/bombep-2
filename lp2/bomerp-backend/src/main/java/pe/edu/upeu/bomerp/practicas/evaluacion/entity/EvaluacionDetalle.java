package pe.edu.upeu.bomerp.practicas.evaluacion.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "EVALUACION_DETALLE", schema = "BOM_CATALOGO",
       uniqueConstraints = @UniqueConstraint(columnNames = {"EVALUACION_ID", "CRITERIO_ID"}))
@Getter
@Setter
@NoArgsConstructor
public class EvaluacionDetalle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EVALUACION_ID", nullable = false)
    private EvaluacionPractica evaluacion;

    @Column(name = "CRITERIO_ID", nullable = false)
    private Long criterioId;

    @Column(name = "PESO")
    private Double peso;

    @Column(name = "PUNTAJE_OBTENIDO")
    private Double puntajeObtenido;

    @Column(name = "PUNTAJE_PONDERADO")
    private Double puntajePonderado;

    @Column(name = "COMENTARIO", length = 500)
    private String comentario;
}