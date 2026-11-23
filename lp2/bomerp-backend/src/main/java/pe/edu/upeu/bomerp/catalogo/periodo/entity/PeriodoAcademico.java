package pe.edu.upeu.bomerp.catalogo.periodo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "PERIODOS_ACADEMICOS", schema = "BOM_CATALOGO")
@Getter
@Setter
@NoArgsConstructor
public class PeriodoAcademico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "CODIGO", nullable = false, unique = true, length = 30)
    private String codigo;

    @Column(name = "NOMBRE", nullable = false, length = 150)
    private String nombre;

    @Column(name = "FECHA_INICIO", nullable = false)
    private java.time.LocalDate fechaInicio;

    @Column(name = "FECHA_FIN", nullable = false)
    private java.time.LocalDate fechaFin;

    @Column(name = "ES_ACTUAL", nullable = false)
    private Boolean esActual = false;

    @Column(name = "ESTADO", nullable = false, length = 20)
    private String estado = "ACTIVO";
}