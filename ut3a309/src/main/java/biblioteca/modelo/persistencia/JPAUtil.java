package biblioteca.modelo.persistencia;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

public class JPAUtil {
    private static final EntityManagerFactory FACTORY = crearFactory();

    public static EntityManagerFactory crearFactory() {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("biblioteca_pu");
        return emf;
    }

    public static EntityManager crearEntityManager() {
        return FACTORY.createEntityManager();
    }

    public static void cerrar() {
        if (FACTORY.isOpen()) {
            FACTORY.close();
        }
    }

}
