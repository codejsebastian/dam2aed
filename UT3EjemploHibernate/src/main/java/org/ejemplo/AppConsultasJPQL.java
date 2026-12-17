package org.ejemplo;

import jakarta.persistence.*;
import org.ejemplo.modelo.*;
import java.util.List;
import java.util.Scanner;

public class AppConsultasJPQL {

    public static void main(String[] args) {
        String nombrePU = "empresa_pu";

        try (
            EntityManagerFactory emf = Persistence.createEntityManagerFactory(nombrePU);
            EntityManager em = emf.createEntityManager();
            Scanner sc = new Scanner(System.in)
        ) {
            System.out.println("=== 1. LISTADO DE EMPLEADOS ===");
            listarEmpleados(em);

            System.out.println("\n=== 2. EMPLEADOS POR DEPARTAMENTO ===");
            System.out.print("Introduce el nombre del departamento: ");
            String dept = sc.nextLine();
            buscarPorDepartamento(em, dept);

            System.out.println("\n=== 3. EMPLEADO CON MAYOR SUELDO ===");
            mostrarMayorSueldo(em);

            System.out.println("\n=== 4. DEPARTAMENTOS VACÍOS ===");
            listarDepartamentosVacios(em);

            System.out.println("\n=== 5. INCREMENTO SALARIAL MASIVO ===");
            subirSueldoDesarrolladores(em);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void listarEmpleados(EntityManager em) {
        // TODO: Implementar Ejercicio 1
        Query q = em.createQuery("select e from Empleado e");
        List<Empleado> empleados = q.getResultList();
        for (Empleado empleado : empleados) {
            System.out.println(empleado);
        }
        System.out.printf("%d empleados recuperados.\n", empleados.size());
    }

    private static void buscarPorDepartamento(EntityManager em, String nombreDept) {
        // TODO: Implementar Ejercicio 2
        Query q = em.createQuery("select e from Empleado e where e.departamento = (" +
                "select d from Departamento d where d.nombre = :nombreDept)");
        q.setParameter("nombreDept", nombreDept);
        List<Empleado> empleados = q.getResultList();
        for (Empleado empleado : empleados) {
            System.out.println(empleado);
        }
        System.out.printf("%d empleados en el departamento %s.\n", empleados.size(), nombreDept);
    }

    private static void mostrarMayorSueldo(EntityManager em) {
        // TODO: Implementar Ejercicio 3
        Query q = em.createQuery("select dp from EmpleadoDatosProf dp where dp.sueldoBrutoAnual >= all (" +
                "select sueldoBrutoAnual from EmpleadoDatosProf)");
        EmpleadoDatosProf datosProf = (EmpleadoDatosProf) q.getSingleResult();
        System.out.printf("Empleado %s, departamento: %s, datos profesionales: %s.\n",
                datosProf.getEmpleado(), datosProf.getEmpleado().getDepartamento(), datosProf);
    }

    private static void listarDepartamentosVacios(EntityManager em) {
        // TODO: Implementar Ejercicio 4
        Query q = em.createQuery("select d from Departamento d where d.empleados is empty and d.proyectos is empty");
        List<Departamento> departamentos = q.getResultList();
        for (Departamento departamento : departamentos) {
            System.out.println(departamento);
        }
        System.out.printf("%d departamentos sin empleados ni proyectos.\n", departamentos.size());
    }

    private static void subirSueldoDesarrolladores(EntityManager em) {
        // TODO: Implementar Ejercicio 5 (recordar abrir y cerrar EntityTransaction)
        EntityTransaction t = null;
        try {
            t = em.getTransaction();
            t.begin();

            Query q = em.createQuery("update EmpleadoDatosProf set sueldoBrutoAnual = 1.005 * sueldoBrutoAnual where categ = 'Desarrolla'");
            int numObj = q.executeUpdate();
            System.out.printf("%d empleados subidos de sueldo.\n", numObj);

            t.commit();
        } catch (Exception e) {
            if (t != null && t.isActive()) {
                t.rollback();
            }
            e.printStackTrace();
        }

    }
}