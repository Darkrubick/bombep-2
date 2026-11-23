package pe.edu.upeu.bomerp.catalogo.empresa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "EMPRESAS", schema = "BOM_CATALOGO")
@Getter
@Setter
@NoArgsConstructor
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "CODIGO", nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(name = "NOMBRE", nullable = false, length = 150)
    private String nombre;

    @Column(name = "RAZON_SOCIAL", length = 150)
    private String razonSocial;

    @Column(name = "NOMBRE_COMERCIAL", length = 150)
    private String nombreComercial;

    @Column(name = "RUC", length = 20)
    private String ruc;

    @Column(name = "CORREO", length = 120)
    private String email;

    @Column(name = "TELEFONO", length = 30)
    private String telefono;

    @Column(name = "DIRECCION", length = 200)
    private String direccion;

    @Column(name = "CIUDAD", length = 100)
    private String ciudad;

    @Column(name = "RUBRO", length = 80)
    private String rubro;

    @Column(name = "PERSONA_CONTACTO", length = 150)
    private String personaContacto;

    @Column(name = "WEB_URL", length = 200)
    private String webUrl;

    @Column(name = "CODIGO_CONVENIO", length = 30, unique = true)
    private String codigoConvenio;

    @Column(name = "TIPO_CONVENIO", length = 20)
    private String tipoConvenio;

    @Column(name = "FECHA_INICIO_CONVENIO")
    private java.time.LocalDate fechaInicioConvenio;

    @Column(name = "FECHA_FIN_CONVENIO")
    private java.time.LocalDate fechaFinConvenio;

    @Column(name = "ARCHIVO_CONVENIO_URL", length = 500)
    private String archivoConvenioUrl;

    @Column(name = "VACANTES_TOTALES")
    private Integer vacantesTotales = 0;

    @Column(name = "VACANTES_DISPONIBLES")
    private Integer vacantesDisponibles = 0;

    @Column(name = "ESTADO", nullable = false, length = 20)
    private String estado = "ACTIVO";
}
