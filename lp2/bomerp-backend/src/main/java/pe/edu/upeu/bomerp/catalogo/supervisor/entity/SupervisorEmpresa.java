package pe.edu.upeu.bomerp.catalogo.supervisor.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pe.edu.upeu.bomerp.catalogo.empresa.entity.Empresa;

@Entity
@Table(name = "SUPERVISORES_EMPRESA", schema = "BOM_CATALOGO")
@Getter
@Setter
@NoArgsConstructor
public class SupervisorEmpresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "USUARIO_ID", length = 36)
    private String usuarioId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EMPRESA_ID", nullable = false)
    private Empresa empresa;

    @Column(name = "NOMBRES", nullable = false, length = 150)
    private String nombres;

    @Column(name = "APELLIDOS", length = 150)
    private String apellidos;

    @Column(name = "CARGO", length = 100)
    private String cargo;

    @Column(name = "CORREO_CORPORATIVO", nullable = false, unique = true, length = 120)
    private String correoCorporativo;

    @Column(name = "TELEFONO", length = 30)
    private String telefono;

    @Column(name = "ESTADO", nullable = false, length = 20)
    private String estado = "ACTIVO";
}