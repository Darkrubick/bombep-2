package pe.edu.upeu.bomerp.practicas.expediente.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "EXPEDIENTE_DETALLE", schema = "BOM_CATALOGO")
@Getter
@Setter
@NoArgsConstructor
public class ExpedienteDetalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EXPEDIENTE_ID", nullable = false)
    private ExpedientePractica expediente;

    @Column(name = "TIPO_DOCUMENTO_ID", nullable = false)
    private Long tipoDocumentoId;

    @Column(name = "ARCHIVO_URL", length = 500)
    private String archivoUrl;

    @Column(name = "PESO_PORCENTUAL")
    private Double pesoPorcentual;

    @Column(name = "ESTADO_ITEM", length = 20)
    private String estadoItem = "PENDIENTE";

    @Column(name = "OBSERVACION_DOCENTE", length = 500)
    private String observacionDocente;
}