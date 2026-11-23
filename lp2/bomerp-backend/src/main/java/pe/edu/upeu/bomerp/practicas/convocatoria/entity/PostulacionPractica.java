package pe.edu.upeu.bomerp.practicas.convocatoria.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "POSTULACION_PRACTICA", schema = "BOM_CATALOGO",
       uniqueConstraints = @UniqueConstraint(columnNames = {"ESTUDIANTE_ID", "CONVOCATORIA_ID"}))
@Getter
@Setter
@NoArgsConstructor
public class PostulacionPractica {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "ESTUDIANTE_ID", nullable = false)
    private Long estudianteId;

    @Column(name = "CONVOCATORIA_ID", nullable = false)
    private Long convocatoriaId;

    @Column(name = "FECHA_POSTULACION")
    private LocalDate fechaPostulacion;

    @Column(name = "ESTADO", length = 20)
    private String estado = "POSTULADO";

    @Column(name = "OBSERVACION", length = 500)
    private String observacion;
}