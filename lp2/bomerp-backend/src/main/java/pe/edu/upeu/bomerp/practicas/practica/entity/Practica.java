package pe.edu.upeu.bomerp.practicas.practica.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "PRACTICAS", schema = "BOM_CATALOGO")
@Getter
@Setter
@NoArgsConstructor
public class Practica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "ESTUDIANTE_ID", nullable = false)
    private Long estudianteId;

    @Column(name = "CARRERA_ID", nullable = false)
    private Long carreraId;

    @Column(name = "EMPRESA_ID")
    private Long empresaId;

    @Column(name = "DOCENTE_ID")
    private Long docenteId;

    @Column(name = "DOCENTE_SUPERVISOR_ID")
    private Long docenteSupervisorId;

    @Column(name = "DOCENTE_SEGUIMIENTO_ID")
    private Long docenteSeguimientoId;

    @Column(name = "FECHA_INICIO", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "FECHA_FIN")
    private LocalDate fechaFin;

    @Enumerated(EnumType.STRING)
    @Column(name = "ESTADO", nullable = false, length = 20)
    private EstadoPractica estado;

    @Column(name = "SUPERVISOR", length = 150)
    private String supervisor;

    @Column(name = "OBSERVACIONES", length = 1000)
    private String observaciones;

    @Column(name = "ETAPA", length = 30)
    private String etapa;

    @Column(name = "HORAS_REQUERIDAS")
    private Integer horasRequeridas;

    @Column(name = "HORAS_ACUMULADAS")
    private Integer horasAcumuladas = 0;

    @Column(name = "PERIODO_ACADEMICO_ID")
    private Long periodoAcademicoId;

    @Column(name = "MODALIDAD_ID")
    private Long modalidadId;

    @Column(name = "SUPERVISOR_EMPRESA_ID")
    private Long supervisorEmpresaId;

    @Column(name = "HORAS_ACUMULADAS_APROBADAS")
    private Integer horasAcumuladasAprobadas = 0;

    @OneToMany(mappedBy = "practica", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetallePractica> detalles = new ArrayList<>();
}