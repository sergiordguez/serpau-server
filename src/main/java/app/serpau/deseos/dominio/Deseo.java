package app.serpau.deseos.dominio;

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
@Table(name = "deseo")
public class Deseo {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String titulo;

    private String notas;

    @Column(name = "lugar_id")
    private UUID lugarId;

    @Column(name = "cumplido_en")
    private LocalDate cumplidoEn;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private OffsetDateTime creadoEn;

    protected Deseo() {
    }

    public Deseo(String titulo, String notas, UUID lugarId) {
        actualizar(titulo, notas, lugarId);
    }

    public void actualizar(String titulo, String notas, UUID lugarId) {
        this.titulo = titulo;
        this.notas = notas;
        this.lugarId = lugarId;
    }

    public void cumplir(LocalDate fecha) {
        this.cumplidoEn = fecha;
    }

    public void reabrir() {
        this.cumplidoEn = null;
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

    public String getNotas() {
        return notas;
    }

    public UUID getLugarId() {
        return lugarId;
    }

    public LocalDate getCumplidoEn() {
        return cumplidoEn;
    }

    public OffsetDateTime getCreadoEn() {
        return creadoEn;
    }
}
