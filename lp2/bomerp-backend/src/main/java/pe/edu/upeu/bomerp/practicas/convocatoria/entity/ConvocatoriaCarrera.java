package pe.edu.upeu.bomerp.practicas.convocatoria.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "CONVOCATORIA_CARRERA", schema = "BOM_CATALOGO",
       uniqueConstraints = @UniqueConstraint(columnNames = {"CONVOCATORIA_ID", "CARRERA_ID"}))
@Getter
@Setter
@NoArgsConstructor
public class ConvocatoriaCarrera {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CONVOCATORIA_ID", nullable = false)
    private ConvocatoriaPractica convocatoria;

    @Column(name = "CARRERA_ID", nullable = false)
    private Long carreraId;

    @Column(name = "VACANTES_POR_CARRERA")
    private Integer vacantesPorCarrera = 0;

    @Column(name = "CICLO_MINIMO")
    private Integer cicloMinimo;
}