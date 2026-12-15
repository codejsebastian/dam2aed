package biblioteca.modelo.repositorio.jpa;

import biblioteca.modelo.entidad.Autor;
import biblioteca.modelo.repositorio.AutorRepository;
import jakarta.persistence.EntityManager;

public class AutorRepositoryJPA implements AutorRepository {
    private final EntityManager EM;

    public AutorRepositoryJPA(EntityManager em) {
        this.EM = em;
    }

    @Override
    public void guardar(Autor autor) {
        EM.persist(autor);
    }
}
