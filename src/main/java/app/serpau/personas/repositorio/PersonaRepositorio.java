package app.serpau.personas.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import app.serpau.personas.dominio.Persona;

public interface PersonaRepositorio extends JpaRepository<Persona, Short> {

    List<Persona> findAllByOrderByIdAsc();
}
