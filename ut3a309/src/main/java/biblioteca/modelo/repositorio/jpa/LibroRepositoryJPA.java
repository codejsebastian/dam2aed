package biblioteca.modelo.repositorio.jpa;

import biblioteca.modelo.entidad.Autor;
import biblioteca.modelo.entidad.Libro;
import biblioteca.modelo.repositorio.LibroRepository;
import jakarta.persistence.EntityManager;

public class LibroRepositoryJPA implements LibroRepository {
    private final EntityManager EM;

    public LibroRepositoryJPA(EntityManager EM) {
        this.EM = EM;
    }

    @Override
    public void guardar(Libro libro) {
        EM.persist(libro);
    }

    @Override
    public Libro buscarPorId(Long libroId) {
        return EM.find(Libro.class, libroId);
    }
}
