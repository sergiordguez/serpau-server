package app.serpau.lugares.dominio;

import java.time.OffsetDateTime;
import java.util.UUID;

import app.serpau.personas.dominio.Persona;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/** Reseña de una persona sobre una visita. Como mucho una por persona y visita. */
@Entity
@Table(name = "resena")
public class Resena {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "visita_id", nullable = false, updatable = false)
    private UUID visitaId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "persona_id", nullable = false, updatable = false)
    private Persona persona;

    @Column(nullable = false)
    private Short puntuacion;

    private Short precio;

    private String texto;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private OffsetDateTime creadoEn;

    @Column(name = "actualizado_en", nullable = false)
    private OffsetDateTime actualizadoEn;

    protected Resena() {
    }

    public Resena(UUID visitaId, Persona persona) {
        this.visitaId = visitaId;
        this.persona = persona;
    }

    public void actualizar(short puntuacion, Short precio, String texto) {
        this.puntuacion = puntuacion;
        this.precio = precio;
        this.texto = texto;
        this.actualizadoEn = OffsetDateTime.now();
    }

    @PrePersist
    void alCrear() {
        creadoEn = OffsetDateTime.now();
        if (actualizadoEn == null) {
            actualizadoEn = creadoEn;
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getVisitaId() {
        return visitaId;
    }

    public Persona getPersona() {
        return persona;
    }

    public Short getPuntuacion() {
        return puntuacion;
    }

    public Short getPrecio() {
        return precio;
    }

    public String getTexto() {
        return texto;
    }

    public OffsetDateTime getActualizadoEn() {
        return actualizadoEn;
    }
}
