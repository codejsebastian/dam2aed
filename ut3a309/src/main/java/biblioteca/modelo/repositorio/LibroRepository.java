package biblioteca.modelo.repositorio;

import biblioteca.modelo.entidad.Autor;
import biblioteca.modelo.entidad.Libro;

public interface LibroRepository {
    void guardar(Libro libro);
    Libro buscarPorId(Long libroId);
}
