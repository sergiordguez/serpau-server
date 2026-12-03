package app.serpau.albumes.dominio;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "album")
public class Album {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String titulo;

    private String descripcion;

    private LocalDate fecha;

    @Column(name = "portada_foto_id")
    private UUID portadaFotoId;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private OffsetDateTime creadoEn;

    protected Album() {
    }

    public Album(String titulo, String descripcion, LocalDate fecha) {
        actualizar(titulo, descripcion, fecha);
    }

    public void actualizar(String titulo, String descripcion, LocalDate fecha) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.fecha = fecha;
    }

    public void cambiarPortada(UUID fotoId) {
        this.portadaFotoId = fotoId;
    }

    @PrePersist
    void alCrear() {
        creadoEn = OffsetDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public UUID getPortadaFotoId() {
        return portadaFotoId;
    }

    public OffsetDateTime getCreadoEn() {
        return creadoEn;
    }
}
