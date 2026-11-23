package pe.edu.upeu.bomerp.practicas.convenio.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "CONVENIOS", schema = "BOM_CATALOGO")
@Getter
@Setter
@NoArgsConstructor
public class Convenio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "CODIGO_CONVENIO", nullable = false, unique = true, length = 30)
    private String codigoConvenio;

    @Column(name = "EMPRESA_ID", nullable = false)
    private Long empresaId;

    @Column(name = "TIPO_CONVENIO", nullable = false, length = 20)
    private String tipoConvenio;

    @Column(name = "FECHA_INICIO", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "FECHA_VENCIMIENTO", nullable = false)
    private LocalDate fechaVencimiento;

    @Column(name = "ARCHIVO_URL", length = 500)
    private String archivoUrl;

    @Column(name = "ESTADO", nullable = false, length = 20)
    private String estado = "VIGENTE";
}