package org.ejemplo;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import org.ejemplo.modelo.CocheEmpresa;
import org.ejemplo.modelo.Departamento;
import org.ejemplo.modelo.Empleado;

public class Main {
    public static void main(String[] args) {

        String nombrePU = "empresa_pu";
        EntityTransaction t = null;

        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory(nombrePU);
             EntityManager em = emf.createEntityManager()) {
            // Conexión correcta a la BD.
            System.out.println("EntityManager creado correctamente");



            // Operación CREATE --> método persist().
            /*
            t = em.getTransaction();
            t.begin();
            Departamento d = new Departamento("Informática");
            em.persist(d);
            t.commit();
            System.out.printf("Se ha creado el departamento %d - %s.\n",
                    d.getId(), d.getNombre());
             */
            // Operación READ --> método find()
            /*Long idBuscado = 3L;
            Departamento dr = em.find(Departamento.class, idBuscado);
            if (dr != null) {
                System.out.printf("Se ha encontrado el departamento %d - %s.\n",
                        dr.getId(), dr.getNombre());
            }
            else {
                System.out.printf("No se ha encontrado el departamento con ID %d.\n",
                        idBuscado);
                return;
            }*/
            // Operación UPDATE --> método persist()
            /*
            t = em.getTransaction();
            t.begin();
            dr.setNombre("Informática y Comunicaciones");
            em.persist(dr);
            t.commit();
            System.out.printf("Se ha cambiado el nombre al departamento %d - %s.\n",
                    dr.getId(), dr.getNombre());
             */
            // Operación DELETE --> método remove()
            /*t = em.getTransaction();
            t.begin();
            em.remove(dr);
            t.commit();
            System.out.printf("Se ha eliminado el departamento.\n");*/

            /*
            //Ejemplo OneToOne direccional y bidireccional.
            t = em.getTransaction();
            t.begin();

            Departamento d = new Departamento("I+D");
            em.persist(d);
            Empleado e = new Empleado("12345678A", "Javier", d);
            em.persist(e);
            CocheEmpresa c = new CocheEmpresa("1234 AAA");
            c.setEmpleado(e);
            e.setCocheEmpresa(c);
            em.persist(c);

            t.commit();

            em.refresh(e);
            System.out.println("Empleado: " + e);
            System.out.println("Coche asignado: " + e.getCocheEmpresa());
            */
            // Ejemplo OneToMany unidireccional.
            t = em.getTransaction();
            t.begin();

            Departamento d1 = new Departamento("I+D");
            em.persist(d1);
            Departamento d2 = new Departamento("Marketing");
            em.persist(d2);
            Empleado e1 = new Empleado("56789012B", "Samper", d1);
            em.persist(e1);
            Empleado e2 = new Empleado("78901234K", "Nadales", d1);
            em.persist(e2);
            Empleado e3 = new Empleado("89012345E", "Rojas", d2);
            em.persist(e3);
            t.commit();

            System.out.printf("Empleado 1: %s.\n", e1);
            System.out.printf("Empleado 2: %s.\n", e2);
            System.out.printf("Empleado 3: %s.\n", e3);
            // OneToMany bidireccional.
            em.refresh(d1);
            em.refresh(d2);
            System.out.printf("Los empleados del departamento %s son %s.\n", d1, d1.getEmpleados());
            System.out.printf("Los empleados del departamento %s son %s.\n", d2, d2.getEmpleados());

        } catch (Exception e) {
            if (t != null && t.isActive()) {
                t.rollback();
            }
            e.printStackTrace();
        }
    }
}
