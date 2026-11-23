package pe.edu.upeu.bomerp.practicas.practica.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "DETALLE_PRACTICAS", schema = "BOM_CATALOGO")
@Getter
@Setter
@NoArgsConstructor
public class DetallePractica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "PRACTICA_ID", nullable = false)
    private Practica practica;

    @Column(name = "RECURSO_ID", nullable = false)
    private Long recursoId;

    @Column(name = "CANTIDAD", nullable = false)
    private Integer cantidad;

    @Column(name = "FECHA_ASIGNACION", nullable = false)
    private LocalDateTime fechaAsignacion;

    @Column(name = "FECHA_DEVOLUCION")
    private LocalDateTime fechaDevolucion;

    @Column(name = "ESTADO", nullable = false, length = 20)
    private String estado = "ASIGNADO";

    @Column(name = "OBSERVACION", length = 250)
    private String observacion;
}