package pe.edu.upeu.bomerp.practicas.practica.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "SEGUIMIENTOS_PRACTICA", schema = "BOM_CATALOGO")
@Getter
@Setter
@NoArgsConstructor
public class SeguimientoPractica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "PRACTICA_ID", nullable = false)
    private Practica practica;

    @Column(name = "FECHA", nullable = false)
    private LocalDate fecha;

    @Column(name = "ESTADO", nullable = false, length = 30)
    private String estado;

    @Column(name = "OBSERVACIONES", length = 1000)
    private String observaciones;

    @Column(name = "SUPERVISOR", length = 150)
    private String supervisor;
}