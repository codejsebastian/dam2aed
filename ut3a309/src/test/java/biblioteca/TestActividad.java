package biblioteca;

import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.*;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.fail;

/**
 * Corrector de la actividad 3.09. Utilizar solo con una base de datos
 * dedicada de pruebas y el esquema indicado en el enunciado.
 */
public class TestActividad {
    private Connection db;
    private String marca;
    private int puntos;

    @FunctionalInterface
    interface Comprobacion { void ejecutar() throws Throwable; }

    private Object llamar(String nombre, Class<?>[] tipos, Object... args) throws Throwable {
        try {
            Class<?> clase = Class.forName("biblioteca.modelo.servicio.GestionBiblioteca");
            Method metodo = clase.getMethod(nombre, tipos);
            return metodo.invoke(null, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    private void exigir(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
    }

    private long id(Object valor) {
        exigir(valor instanceof Long && (Long) valor > 0, "Se esperaba un identificador Long positivo");
        return (Long) valor;
    }

    private void cierto(Object valor) {
        exigir(Boolean.TRUE.equals(valor), "Se esperaba true");
    }

    private long insertar(String sql, Object... valores) throws SQLException {
        try (PreparedStatement p = db.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 0; i < valores.length; i++) p.setObject(i + 1, valores[i]);
            p.executeUpdate();
            try (ResultSet r = p.getGeneratedKeys()) {
                if (!r.next()) throw new SQLException("No se obtuvo identificador");
                return r.getLong(1);
            }
        }
    }

    private long autor() throws SQLException {
        return insertar("INSERT INTO autores(nombre) VALUES (?)", marca + "autor");
    }
    private long libro() throws SQLException {
        return insertar("INSERT INTO libros(titulo) VALUES (?)", marca + "libro");
    }
    private long ejemplar(long libro) throws SQLException {
        return insertar("INSERT INTO ejemplares(codigo,libro_id) VALUES (?,?)", marca + "ejemplar", libro);
    }
    private long ficha(long libro) throws SQLException {
        return insertar("INSERT INTO fichas(resumen,libro_id) VALUES (?,?)", marca + "ficha", libro);
    }
    private long contar(String sql, Object... valores) throws SQLException {
        try (PreparedStatement p = db.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) p.setObject(i + 1, valores[i]);
            try (ResultSet r = p.executeQuery()) { r.next(); return r.getLong(1); }
        }
    }
    private void ejecutar(String sql, Object... valores) throws SQLException {
        try (PreparedStatement p = db.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) p.setObject(i + 1, valores[i]);
            p.executeUpdate();
        }
    }
    private void limpiar() throws SQLException {
        String patron = marca + "%";
        ejecutar("DELETE FROM libro_autor WHERE libro_id IN (SELECT id FROM libros WHERE titulo LIKE ?) OR autor_id IN (SELECT id FROM autores WHERE nombre LIKE ?)", patron, patron);
        ejecutar("DELETE FROM ejemplares WHERE codigo LIKE ? OR libro_id IN (SELECT id FROM libros WHERE titulo LIKE ?)", patron, patron);
        ejecutar("DELETE FROM fichas WHERE resumen LIKE ? OR libro_id IN (SELECT id FROM libros WHERE titulo LIKE ?)", patron, patron);
        ejecutar("DELETE FROM libros WHERE titulo LIKE ?", patron);
        ejecutar("DELETE FROM autores WHERE nombre LIKE ?", patron);
    }
    private void apartado(String nombre, Comprobacion comprobacion) throws SQLException {
        marca = "T" + UUID.randomUUID().toString().replace("-", "") + "_";
        try {
            comprobacion.ejecutar();
            puntos++;
            System.out.println("[1/1] " + nombre);
        } catch (Throwable e) {
            System.out.println("[0/1] " + nombre + ": " + e.getClass().getSimpleName() + " - " + e.getMessage());
        } finally {
            limpiar(); // Un fallo de limpieza es un error de infraestructura, no una nota.
        }
    }

    @Test
    void calificar() throws Exception {
        String url = System.getenv("BIBLIOTECA_TEST_URL");
        String usuario = System.getenv("BIBLIOTECA_TEST_USER");
        String clave = System.getenv("BIBLIOTECA_TEST_PASSWORD");
        url = "jdbc:mariadb://localhost:3306/biblioteca_test";
        usuario = "root";
        clave = "root";
        if (url == null || usuario == null || clave == null)
            fail("Configure BIBLIOTECA_TEST_URL, BIBLIOTECA_TEST_USER y BIBLIOTECA_TEST_PASSWORD");
        puntos = 0;
        try (Connection conexion = DriverManager.getConnection(url, usuario, clave)) {
            db = conexion;
            // Comprobar el esquema antes de calificar: no confundir errores de preparación con ceros.
            contar("SELECT COUNT(*) FROM autores");
            contar("SELECT COUNT(*) FROM libros");
            contar("SELECT COUNT(*) FROM ejemplares");
            contar("SELECT COUNT(*) FROM fichas");
            contar("SELECT COUNT(*) FROM libro_autor");
            Class<?>[] s = {String.class};
            Class<?>[] l = {Long.class};
            Class<?>[] sl = {String.class, Long.class};
            Class<?>[] ls = {Long.class, String.class};
            Class<?>[] ll = {Long.class, Long.class};

            apartado("Crear autor y libro", () -> {
                long a = id(llamar("crearAutor", s, marca + "autor"));
                long b = id(llamar("crearLibro", s, marca + "libro"));
                exigir(contar("SELECT COUNT(*) FROM autores WHERE id=? AND nombre=?", a, marca + "autor") == 1, "Autor no persistido");
                exigir(contar("SELECT COUNT(*) FROM libros WHERE id=? AND titulo=?", b, marca + "libro") == 1, "Libro no persistido");
            });
            apartado("Crear ejemplar y ficha", () -> {
                long b = libro();
                long e = id(llamar("crearEjemplar", sl, marca + "ejemplar", b));
                long f = id(llamar("crearFicha", sl, marca + "ficha", b));
                exigir(contar("SELECT COUNT(*) FROM ejemplares WHERE id=? AND codigo=? AND libro_id=?", e, marca + "ejemplar", b) == 1, "Ejemplar no persistido");
                exigir(contar("SELECT COUNT(*) FROM fichas WHERE id=? AND resumen=? AND libro_id=?", f, marca + "ficha", b) == 1, "Ficha no persistida");
            });
            apartado("Leer las cuatro entidades", () -> {
                long a = autor(), b = libro(), e = ejemplar(b), f = ficha(b);
                exigir((marca + "autor").equals(llamar("leerAutor", l, a)), "Lectura de autor");
                exigir((marca + "libro").equals(llamar("leerLibro", l, b)), "Lectura de libro");
                exigir((marca + "ejemplar").equals(llamar("leerEjemplar", l, e)), "Lectura de ejemplar");
                exigir((marca + "ficha").equals(llamar("leerFicha", l, f)), "Lectura de ficha");
                exigir(llamar("leerLibro", l, -1L) == null, "Un libro inexistente debe devolver null");
            });
            apartado("Listar libros", () -> {
                long b1 = libro(), b2 = libro();
                Object lista = llamar("listarLibros", new Class<?>[0]);
                exigir(lista instanceof List<?> && ((List<?>) lista).contains(b1) && ((List<?>) lista).contains(b2), "La lista debe contener los identificadores");
            });
            apartado("Modificar autor y libro", () -> {
                long a = autor(), b = libro();
                cierto(llamar("modificarAutor", ls, a, marca + "nuevoAutor"));
                cierto(llamar("modificarLibro", ls, b, marca + "nuevoLibro"));
                exigir(contar("SELECT COUNT(*) FROM autores WHERE id=? AND nombre=?", a, marca + "nuevoAutor") == 1, "Autor no modificado");
                exigir(contar("SELECT COUNT(*) FROM libros WHERE id=? AND titulo=?", b, marca + "nuevoLibro") == 1, "Libro no modificado");
            });
            apartado("Modificar ejemplar y ficha", () -> {
                long b = libro(), e = ejemplar(b), f = ficha(b);
                cierto(llamar("modificarEjemplar", ls, e, marca + "nuevoEjemplar"));
                cierto(llamar("modificarFicha", ls, f, marca + "nuevaFicha"));
                exigir(contar("SELECT COUNT(*) FROM ejemplares WHERE id=? AND codigo=?", e, marca + "nuevoEjemplar") == 1, "Ejemplar no modificado");
                exigir(contar("SELECT COUNT(*) FROM fichas WHERE id=? AND resumen=?", f, marca + "nuevaFicha") == 1, "Ficha no modificada");
            });
            apartado("Eliminar las cuatro entidades", () -> {
                long a = autor(), b = libro(), e = ejemplar(b), f = ficha(b);
                cierto(llamar("eliminarEjemplar", l, e));
                cierto(llamar("eliminarFicha", l, f));
                cierto(llamar("eliminarLibro", l, b));
                cierto(llamar("eliminarAutor", l, a));
                exigir(contar("SELECT COUNT(*) FROM ejemplares WHERE id=?", e) == 0 &&
                       contar("SELECT COUNT(*) FROM fichas WHERE id=?", f) == 0 &&
                       contar("SELECT COUNT(*) FROM libros WHERE id=?", b) == 0 &&
                       contar("SELECT COUNT(*) FROM autores WHERE id=?", a) == 0, "Quedan registros");
                exigir(Boolean.FALSE.equals(llamar("eliminarLibro", l, -1L)), "Eliminar inexistente debe devolver false");
            });
            apartado("Relación uno a uno libro-ficha", () -> {
                long b = libro();
                long f = id(llamar("crearFicha", sl, marca + "ficha", b));
                exigir(contar("SELECT COUNT(*) FROM fichas WHERE id=? AND libro_id=?", f, b) == 1, "Falta la relación");
                Object encontrado = llamar("fichaDeLibro", l, b);
                exigir(Long.valueOf(f).equals(encontrado), "No se recupera la ficha");
            });
            apartado("Relación uno a muchos libro-ejemplares", () -> {
                long b = libro();
                long e1 = id(llamar("crearEjemplar", sl, marca + "ejemplar1", b));
                long e2 = id(llamar("crearEjemplar", sl, marca + "ejemplar2", b));
                Object lista = llamar("ejemplaresDeLibro", l, b);
                exigir(lista instanceof List<?> && ((List<?>) lista).contains(e1) && ((List<?>) lista).contains(e2), "No se recuperan ambos ejemplares");
                exigir(contar("SELECT COUNT(*) FROM ejemplares WHERE libro_id=? AND id IN (?,?)", b, e1, e2) == 2, "Faltan relaciones persistidas");
            });
            apartado("Relación muchos a muchos autores-libros", () -> {
                long a1 = autor(), a2 = autor(), b1 = libro(), b2 = libro();
                cierto(llamar("vincularAutor", ll, b1, a1));
                cierto(llamar("vincularAutor", ll, b1, a2));
                cierto(llamar("vincularAutor", ll, b2, a1));
                exigir(contar("SELECT COUNT(*) FROM libro_autor WHERE (libro_id=? AND autor_id IN (?,?)) OR (libro_id=? AND autor_id=?)", b1, a1, a2, b2, a1) == 3, "Faltan relaciones persistidas");
                Object lista = llamar("autoresDeLibro", l, b1);
                exigir(lista instanceof List<?> && ((List<?>) lista).contains(a1) && ((List<?>) lista).contains(a2), "No se recuperan ambos autores");
            });
            System.out.println("CALIFICACIÓN AUTOMÁTICA: " + puntos + "/10");
        }
    }
}
