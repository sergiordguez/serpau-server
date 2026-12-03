package app.serpau.albumes.dominio;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.springframework.data.domain.Persistable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

/**
 * Foto de un álbum. El id lo asigna el backend al preparar la subida (forma parte de la ruta
 * en Storage), por eso implementa Persistable: así save() inserta sin consultar antes.
 */
@Entity
@Table(name = "foto")
public class Foto implements Persistable<UUID> {

    @Id
    private UUID id;

    @Column(name = "album_id", nullable = false, updatable = false)
    private UUID albumId;

    @Column(nullable = false, updatable = false)
    private String ruta;

    @Column(name = "ruta_miniatura", nullable = false, updatable = false)
    private String rutaMiniatura;

    @Column(nullable = false)
    private int ancho;

    @Column(nullable = false)
    private int alto;

    @Column(name = "tomada_en")
    private OffsetDateTime tomadaEn;

    private Double latitud;

    private Double longitud;

    @Column(name = "lugar_id")
    private UUID lugarId;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private OffsetDateTime creadoEn;

    @Transient
    private boolean nueva = true;

    protected Foto() {
    }

    public Foto(UUID id, UUID albumId, String ruta, String rutaMiniatura, int ancho, int alto,
            OffsetDateTime tomadaEn, Double latitud, Double longitud, UUID lugarId) {
        this.id = id;
        this.albumId = albumId;
        this.ruta = ruta;
        this.rutaMiniatura = rutaMiniatura;
        this.ancho = ancho;
        this.alto = alto;
        this.tomadaEn = tomadaEn;
        this.latitud = latitud;
        this.longitud = longitud;
        this.lugarId = lugarId;
    }

    @PrePersist
    void alCrear() {
        creadoEn = OffsetDateTime.now();
    }

    @PostPersist
    @PostLoad
    void marcarGuardada() {
        nueva = false;
    }

    @Override
    public boolean isNew() {
        return nueva;
    }

    @Override
    public UUID getId() {
        return id;
    }

    public UUID getAlbumId() {
        return albumId;
    }

    public String getRuta() {
        return ruta;
    }

    public String getRutaMiniatura() {
        return rutaMiniatura;
    }

    public int getAncho() {
        return ancho;
    }

    public int getAlto() {
        return alto;
    }

    public OffsetDateTime getTomadaEn() {
        return tomadaEn;
    }

    public Double getLatitud() {
        return latitud;
    }

    public Double getLongitud() {
        return longitud;
    }

    public UUID getLugarId() {
        return lugarId;
    }

    public OffsetDateTime getCreadoEn() {
        return creadoEn;
    }
}
