package pe.edu.upeu.bomerp.practicas.evaluacion.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "EVALUACION_PRACTICA", schema = "BOM_CATALOGO")
@Getter
@Setter
@NoArgsConstructor
public class EvaluacionPractica {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "PRACTICA_ID", nullable = false)
    private Long practicaId;

    @Column(name = "DOCENTE_ID")
    private Long docenteId;

    @Column(name = "FECHA_EVALUACION")
    private LocalDateTime fechaEvaluacion;

    @Column(name = "NOTA_FINAL")
    private Double notaFinal;

    @Column(name = "CONDICION", length = 20)
    private String condicion;

    @Column(name = "ESTADO", length = 20)
    private String estado = "REGISTRADA";

    @OneToMany(mappedBy = "evaluacion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EvaluacionDetalle> detalles = new ArrayList<>();
}