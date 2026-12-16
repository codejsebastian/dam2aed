package biblioteca.modelo.servicio;

import biblioteca.modelo.entidad.Autor;
import biblioteca.modelo.entidad.Ejemplar;
import biblioteca.modelo.entidad.Libro;
import biblioteca.modelo.persistencia.JPAUtil;
import biblioteca.modelo.repositorio.AutorRepository;
import biblioteca.modelo.repositorio.EjemplarRepository;
import biblioteca.modelo.repositorio.FichaRepository;
import biblioteca.modelo.repositorio.LibroRepository;
import biblioteca.modelo.repositorio.jpa.AutorRepositoryJPA;
import biblioteca.modelo.repositorio.jpa.EjemplarRepositoryJPA;
import biblioteca.modelo.repositorio.jpa.LibroRepositoryJPA;
import jakarta.persistence.EntityManager;

import java.util.List;

public class GestionBiblioteca {
    private final AutorRepository mecanicoRepository;
    private final EjemplarRepository vehiculoRepository;
    private final FichaRepository fichaRepository;
    private final LibroRepository libroRepository;

    public GestionBiblioteca(AutorRepository mecanicoRepository, EjemplarRepository vehiculoRepository, FichaRepository fichaRepository, LibroRepository libroRepository) {
        this.mecanicoRepository = mecanicoRepository;
        this.vehiculoRepository = vehiculoRepository;
        this.fichaRepository = fichaRepository;
        this.libroRepository = libroRepository;
    }

    public static Long crearAutor(String nombre) {
        try (EntityManager em = JPAUtil.crearEntityManager()) {
            try {
                em.getTransaction().begin();
                AutorRepository repositorio = new AutorRepositoryJPA(em);
                Autor autor = new Autor(nombre);
                repositorio.guardar(autor);
                em.getTransaction().commit();
                return autor.getId();
            } catch (Exception e) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }
                throw e;
            }
        }
    };

    public static Long crearLibro(String titulo) {
        try (EntityManager em = JPAUtil.crearEntityManager()) {
            try {
                em.getTransaction().begin();
                LibroRepository repositorio = new LibroRepositoryJPA(em);
                Libro libro = new Libro(titulo);
                repositorio.guardar(libro);
                em.getTransaction().commit();
                return libro.getId();
            } catch (Exception e) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }
                throw e;
            }
        }
    };

    public static Long crearEjemplar(String codigo, Long libroId) {

        try (EntityManager em = JPAUtil.crearEntityManager()) {
            try {
                em.getTransaction().begin();

                LibroRepository libroRepository = new LibroRepositoryJPA(em);
                EjemplarRepository repositorio = new EjemplarRepositoryJPA(em);

                Libro libro = libroRepository.buscarPorId(libroId);
                if (libro == null) {
                    throw new IllegalArgumentException("No existe ningún libro con id: " + libroId);
                }

                Ejemplar ejemplar = new Ejemplar(codigo, libro);
                repositorio.guardar(ejemplar);
                em.getTransaction().commit();
                return ejemplar.getId();
            } catch (Exception e) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }
                throw e;
            }
        }
    };

    public static Long crearFicha(String resumen, Long libroId) {
        return 0L;
    };

    public static String leerAutor(Long id) {
        return null;
    };
    public static String leerLibro(Long id) {
        return null;
    };
    public static String leerEjemplar(Long id) {
        return null;
    };
    public static String leerFicha(Long id) {
        return null;
    };
    public List<Long> listarLibros() {
        return null;
    }
    public boolean modificarAutor(Long id, String nombre) {
        return false;
    }
    public boolean modificarLibro(Long id, String titulo) {
        return false;
    }
    public boolean modificarEjemplar(Long id, String codigo) {
        return false;
    }
    public boolean modificarFicha(Long id, String resumen) {
        return false;
    }
    public boolean eliminarAutor(Long id) {
        return false;
    }
    public boolean eliminarLibro(Long id) {
        return false;
    }
    public boolean eliminarEjemplar(Long id) {
        return false;
    }
    public boolean eliminarFicha(Long id) {
        return false;
    }
    public boolean vincularAutor(Long libroId, Long autorId) {
        return false;
    }
    public Long fichaDelLibro(Long libroId) {
        return null;
    }
    public List<Long> ejemplaresDeLibro(Long LibroId) {
        return null;
    }
    public List<Long> autoresDeLibro(Long LibroId) {
        return null;
    }
}
