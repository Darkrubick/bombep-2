package pe.edu.upeu.bomerp.practicas.expediente.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "EXPEDIENTE_PRACTICA", schema = "BOM_CATALOGO")
@Getter
@Setter
@NoArgsConstructor
public class ExpedientePractica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "CODIGO_EXPEDIENTE", length = 50, unique = true)
    private String codigoExpediente;

    @Column(name = "PRACTICA_ID", nullable = false, unique = true)
    private Long practicaId;

    @Column(name = "FECHA_CREACION")
    private LocalDateTime fechaCreacion;

    @Column(name = "TOTAL_ITEMS")
    private Integer totalItems = 0;

    @Column(name = "ITEMS_APROBADOS")
    private Integer itemsAprobados = 0;

    @Column(name = "PORCENTAJE_CUMPLIMIENTO")
    private Double porcentajeCumplimiento = 0.0;

    @Column(name = "ESTADO", length = 20)
    private String estado = "INCOMPLETO";

    @OneToMany(mappedBy = "expediente", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ExpedienteDetalle> detalles = new ArrayList<>();
}