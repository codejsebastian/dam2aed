package es.dam2aed.ut3a309;

import java.util.List;

public class GestionBiblioteca {
    public static Long crearAutor(String nombre) {
        return 0L;
    };

    public static Long crearLibro(String titulo) {
        return 0L;
    };

    public static Long crearEjemplar(String codigo, Long libroId) {
        return 0L;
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
