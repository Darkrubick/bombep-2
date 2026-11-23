package pe.edu.upeu.bomerp.practicas.convenio.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;

@Entity
@Table(name = "CONVENIO_EMPRESA_CARRERA", schema = "BOM_CATALOGO")
@Getter
@Setter
@NoArgsConstructor
public class ConvenioEmpresaCarrera {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "EMPRESA_ID", nullable = false)
    private Long empresaId;

    @Column(name = "CARRERA_ID", nullable = false)
    private Long carreraId;

    @Column(name = "NUMERO_CONVENIO", length = 50)
    private String numeroConvenio;

    @Column(name = "VACANTES_DISPONIBLES")
    private Integer vacantesDisponibles = 0;

    @Column(name = "HORAS_REQUERIDAS")
    private Integer horasRequeridas;

    @Column(name = "FECHA_INICIO")
    private LocalDate fechaInicio;

    @Column(name = "FECHA_FIN")
    private LocalDate fechaFin;

    @Column(name = "ESTADO", nullable = false, length = 20)
    private String estado = "ACTIVO";
}