package org.ejemplo;

import jakarta.persistence.*;
import org.ejemplo.modelo.*;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AppConsultasJPQLTest {

    private static EntityManagerFactory emf;
    private static double notaTotal = 0.0;
    private static final StringBuilder informe = new StringBuilder();

    private EntityManager em;

    // Referencias para validar datos de prueba
    private Departamento depID;
    private Departamento depMarketing;
    private Departamento depVacio;
    private Empleado emp1;
    private Empleado emp2;
    private Empleado emp3;
    private EmpleadoDatosProf dp1;
    private EmpleadoDatosProf dp2;
    private EmpleadoDatosProf dp3;

    @BeforeAll
    static void initFactory() {
        emf = Persistence.createEntityManagerFactory("empresa_pu");
        informe.append("\n========================================\n");
        informe.append("     INFORME DE EVALUACIÓN (JPQL)\n");
        informe.append("========================================\n");
    }

    @AfterAll
    static void closeFactoryYMostrarNota() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
        informe.append("----------------------------------------\n");
        informe.append(String.format("NOTA FINAL: %.2f / 10.00%n", notaTotal));
        informe.append("========================================\n");
        System.out.println(informe.toString());
    }

    @BeforeEach
    void insertarDatosDePrueba() {
        em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            depID = new Departamento("I+D");
            depMarketing = new Departamento("MARKETING");
            depVacio = new Departamento("Recursos Humanos");
            em.persist(depID);
            em.persist(depMarketing);
            em.persist(depVacio);

            emp1 = new Empleado("56789012B", "SAMPER", depID);
            emp2 = new Empleado("78901234K", "NADALES", depID);
            emp3 = new Empleado("89012345E", "ROJAS", depMarketing);
            em.persist(emp1);
            em.persist(emp2);
            em.persist(emp3);

            dp1 = new EmpleadoDatosProf("Analista Senior", new BigDecimal("42000.00"), emp1);
            dp2 = new EmpleadoDatosProf("Desarrollador", new BigDecimal("31000.00"), emp2);
            dp3 = new EmpleadoDatosProf("Especialista SEO", new BigDecimal("35000.00"), emp3);
            em.persist(dp1);
            em.persist(dp2);
            em.persist(dp3);

            tx.commit();
            em.clear();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        }
    }

    @AfterEach
    void eliminarDatosDePrueba() {
        if (em != null && em.isOpen()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                em.createQuery("DELETE FROM EmpleadoDatosProf").executeUpdate();
                em.createQuery("DELETE FROM Empleado").executeUpdate();
                em.createQuery("DELETE FROM Departamento").executeUpdate();
                tx.commit();
            } catch (Exception e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            } finally {
                em.close();
            }
        }
    }

    @Test
    @Order(1)
    @DisplayName("Ejercicio 1 (2 pts): Recuperar todos los empleados")
    void testListarEmpleados() {
        try {
            // TODO: El alumno debe ejecutar la consulta aquí o llamar a su método
            TypedQuery<Empleado> q = em.createQuery("SELECT e FROM Empleado e", Empleado.class);
            List<Empleado> empleados = q.getResultList();

            assertNotNull(empleados, "La lista no puede ser nula.");
            assertEquals(3, empleados.size(), "Deberían recuperarse exactamente 3 empleados.");

            notaTotal += 2.0;
            informe.append("[OK]  Ejercicio 1 (+2.00 pts): Listado completo de empleados.\n");
        } catch (Throwable t) {
            informe.append("[ERR] Ejercicio 1 (0.00 pts): ").append(t.getMessage()).append("\n");
        }
    }

    @Test
    @Order(2)
    @DisplayName("Ejercicio 2 (2 pts): Buscar empleados por nombre de departamento")
    void testBuscarPorDepartamento() {
        try {
            TypedQuery<Empleado> q = em.createQuery(
                    "SELECT e FROM Empleado e WHERE e.departamento.nombre = :nombreDept",
                    Empleado.class
            );
            q.setParameter("nombreDept", "I+D");
            List<Empleado> resultado = q.getResultList();

            assertNotNull(resultado, "La lista no puede ser nula.");
            assertEquals(2, resultado.size(), "El departamento I+D debe tener 2 empleados.");
            assertTrue(resultado.stream().allMatch(e -> e.getDepartamento().getNombre().equals("I+D")));

            notaTotal += 2.0;
            informe.append("[OK]  Ejercicio 2 (+2.00 pts): Búsqueda por departamento.\n");
        } catch (Throwable t) {
            informe.append("[ERR] Ejercicio 2 (0.00 pts): ").append(t.getMessage()).append("\n");
        }
    }

    @Test
    @Order(3)
    @DisplayName("Ejercicio 3 (2 pts): Obtener empleado con mayor sueldo")
    void testMostrarMayorSueldo() {
        try {
            TypedQuery<EmpleadoDatosProf> q = em.createQuery(
                    "SELECT dp FROM EmpleadoDatosProf dp " +
                    "WHERE dp.sueldoBrutoAnual >= ALL (SELECT d2.sueldoBrutoAnual FROM EmpleadoDatosProf d2)",
                    EmpleadoDatosProf.class
            );
            EmpleadoDatosProf maxDp = q.getSingleResult();

            assertNotNull(maxDp, "El resultado no puede ser nulo.");
            assertEquals(0, new BigDecimal("42000.00").compareTo(maxDp.getSueldoBrutoAnual()),
                    "El sueldo máximo debe ser 42000.00");
            assertEquals("SAMPER", maxDp.getEmpleado().getNombre(),
                    "El empleado con mayor sueldo debe ser SAMPER.");

            notaTotal += 2.0;
            informe.append("[OK]  Ejercicio 3 (+2.00 pts): Empleado con mayor sueldo.\n");
        } catch (Throwable t) {
            informe.append("[ERR] Ejercicio 3 (0.00 pts): ").append(t.getMessage()).append("\n");
        }
    }

    @Test
    @Order(4)
    @DisplayName("Ejercicio 4 (2 pts): Listar departamentos sin empleados ni proyectos")
    void testListarDepartamentosVacios() {
        try {
            TypedQuery<Departamento> q = em.createQuery(
                    "SELECT d FROM Departamento d WHERE d.empleados IS EMPTY AND d.proyectos IS EMPTY",
                    Departamento.class
            );
            List<Departamento> vacios = q.getResultList();

            assertNotNull(vacios, "La lista no puede ser nula.");
            assertEquals(1, vacios.size(), "Solo debería existir 1 departamento vacío.");
            assertEquals("Recursos Humanos", vacios.get(0).getNombre());

            notaTotal += 2.0;
            informe.append("[OK]  Ejercicio 4 (+2.00 pts): Departamentos vacíos.\n");
        } catch (Throwable t) {
            informe.append("[ERR] Ejercicio 4 (0.00 pts): ").append(t.getMessage()).append("\n");
        }
    }

    @Test
    @Order(5)
    @DisplayName("Ejercicio 5 (2 pts): Incrementar sueldo en un 5% a los Desarrolladores")
    void testSubirSueldoDesarrolladores() {
        try {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            Query qUpdate = em.createQuery(
                    "UPDATE EmpleadoDatosProf dp " +
                    "SET dp.sueldoBrutoAnual = dp.sueldoBrutoAnual * 1.05 " +
                    "WHERE dp.categoria = :cat"
            );
            qUpdate.setParameter("cat", "Desarrollador");
            int actualizados = qUpdate.executeUpdate();
            tx.commit();

            em.clear();

            assertEquals(1, actualizados, "Debería actualizarse exactamente 1 desarrollador.");

            EmpleadoDatosProf dpActualizado = em.find(EmpleadoDatosProf.class, dp2.getId());
            BigDecimal sueldoEsperado = new BigDecimal("32550.00");
            assertEquals(0, sueldoEsperado.compareTo(dpActualizado.getSueldoBrutoAnual()),
                    "El nuevo sueldo del desarrollador debe ser 32550.00.");

            notaTotal += 2.0;
            informe.append("[OK]  Ejercicio 5 (+2.00 pts): Incremento salarial masivo.\n");
        } catch (Throwable t) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            informe.append("[ERR] Ejercicio 5 (0.00 pts): ").append(t.getMessage()).append("\n");
        }
    }
}
