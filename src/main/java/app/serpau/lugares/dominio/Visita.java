package app.serpau.lugares.dominio;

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
@Table(name = "visita")
public class Visita {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "lugar_id", nullable = false, updatable = false)
    private UUID lugarId;

    @Column(nullable = false)
    private LocalDate fecha;

    private String nota;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private OffsetDateTime creadoEn;

    protected Visita() {
    }

    public Visita(UUID lugarId, LocalDate fecha, String nota) {
        this.lugarId = lugarId;
        actualizar(fecha, nota);
    }

    public void actualizar(LocalDate fecha, String nota) {
        this.fecha = fecha;
        this.nota = nota;
    }

    @PrePersist
    void alCrear() {
        creadoEn = OffsetDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getLugarId() {
        return lugarId;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getNota() {
        return nota;
    }

    public OffsetDateTime getCreadoEn() {
        return creadoEn;
    }
}
