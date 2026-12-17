package org.ejemplo.modelo;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;

@Entity
@Table(name = "proyecto", schema = "empresaorm")
public class Proyecto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;


    @ManyToMany
    @JoinTable(
            name = "proyecto_departamento",
            schema = "empresaorm",
            joinColumns = @JoinColumn(name = "id_proyecto", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "id_departamento", referencedColumnName = "id")
    )
    private Collection<Departamento> departamentos = new ArrayList<>();

    public Proyecto() {
    }

    public Proyecto(String nombre) {
        this.nombre = nombre;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Collection<Departamento> getDepartamentos() {
        return departamentos;
    }

    private void setDepartamentos(Collection<Departamento> departamentos) {
        this.departamentos = departamentos;
    }

    @Override
    public String toString() {
        return "Proyecto{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", departamentos=" + departamentos +
                '}';
    }
}
