package biblioteca.modelo.repositorio.jpa;

import biblioteca.modelo.entidad.Autor;
import biblioteca.modelo.entidad.Ejemplar;
import biblioteca.modelo.repositorio.EjemplarRepository;
import jakarta.persistence.EntityManager;

public class EjemplarRepositoryJPA implements EjemplarRepository {
    private final EntityManager EM;

    public EjemplarRepositoryJPA(EntityManager em) {
        this.EM = em;
    }

    @Override
    public void guardar(Ejemplar ejemplar) {
        EM.persist(ejemplar);
    }
}
