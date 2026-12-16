package biblioteca.modelo.repositorio;

import biblioteca.modelo.entidad.Autor;
import biblioteca.modelo.entidad.Ejemplar;

public interface EjemplarRepository {
    void guardar(Ejemplar ejemplar);
}
