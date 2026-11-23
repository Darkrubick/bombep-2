package pe.edu.upeu.bomerp.auditoria.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "AUDITORIA", schema = "BOM_CATALOGO")
@Getter
@Setter
@NoArgsConstructor
public class Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "ACTOR", length = 150)
    private String actor;

    @Column(name = "FECHA_HORA")
    private LocalDateTime fechaHora;

    @Column(name = "ACCION", length = 80)
    private String accion;

    @Column(name = "ENTIDAD", length = 80)
    private String entidad;

    @Column(name = "ENTIDAD_ID")
    private Long entidadId;

    @Column(name = "DETALLE_CAMBIO", length = 1000)
    private String detalleCambio;
}