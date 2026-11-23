package pe.edu.upeu.bomerp.practicas.practica.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "DOCUMENTOS_PRACTICA", schema = "BOM_CATALOGO")
@Getter
@Setter
@NoArgsConstructor
public class DocumentoPractica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "PRACTICA_ID", nullable = false)
    private Practica practica;

    @Column(name = "NOMBRE", nullable = false, length = 150)
    private String nombre;

    @Column(name = "DESCRIPCION", length = 500)
    private String descripcion;

    @Column(name = "ARCHIVO_NOMBRE", length = 255)
    private String archivoNombre;

    @Lob
    @Column(name = "ARCHIVO")
    private byte[] archivo;

    @Column(name = "ESTADO", nullable = false, length = 20)
    private String estado = "PENDIENTE";

    @Column(name = "FECHA", nullable = false)
    private LocalDateTime fecha;
}