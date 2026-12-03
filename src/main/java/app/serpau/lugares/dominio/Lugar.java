package app.serpau.lugares.dominio;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "lugar")
public class Lugar {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Categoria categoria;

    private String direccion;

    @Column(nullable = false)
    private double latitud;

    @Column(nullable = false)
    private double longitud;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private OffsetDateTime creadoEn;

    protected Lugar() {
    }

    public Lugar(String nombre, Categoria categoria, String direccion, double latitud, double longitud) {
        actualizar(nombre, categoria, direccion, latitud, longitud);
    }

    public void actualizar(String nombre, Categoria categoria, String direccion, double latitud, double longitud) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.direccion = direccion;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    @PrePersist
    void alCrear() {
        creadoEn = OffsetDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public String getDireccion() {
        return direccion;
    }

    public double getLatitud() {
        return latitud;
    }

    public double getLongitud() {
        return longitud;
    }

    public OffsetDateTime getCreadoEn() {
        return creadoEn;
    }
}
