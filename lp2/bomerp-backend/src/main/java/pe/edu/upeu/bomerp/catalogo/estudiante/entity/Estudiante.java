package pe.edu.upeu.bomerp.catalogo.estudiante.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pe.edu.upeu.bomerp.catalogo.carrera.entity.Carrera;

@Entity
@Table(name = "ESTUDIANTES", schema = "BOM_CATALOGO")
@Getter
@Setter
@NoArgsConstructor
public class Estudiante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "CODIGO", nullable = false, unique = true, length = 30)
    private String codigo;

    @Column(name = "NOMBRE", nullable = false, length = 150)
    private String nombre;

    @Column(name = "APELLIDOS", length = 150)
    private String apellidos;

    @Column(name = "DOCUMENTO_IDENTIDAD", length = 30, unique = true)
    private String documentoIdentidad;

    @Column(name = "EMAIL", length = 120, unique = true)
    private String email;

    @Column(name = "TELEFONO", length = 30)
    private String telefono;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CARRERA_ID")
    private Carrera carrera;

    @Column(name = "CICLO_ACTUAL")
    private Integer cicloActual;

    @Column(name = "ESTADO", nullable = false, length = 20)
    private String estado = "ACTIVO";

    @Column(name = "KEYCLOAK_USER_ID", length = 36)
    private String keycloakUserId;
}