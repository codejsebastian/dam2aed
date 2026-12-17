package org.ejemplo.modelo;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "empleadodatosprof", schema = "empresaorm")
public class EmpleadoDatosProf {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String categoria;

    @Column(name = "sueldo_bruto_anual", nullable = false, precision = 10, scale = 2)
    private BigDecimal sueldoBrutoAnual;

    @OneToOne
    @JoinColumn(name = "id_empleado", unique = true)
    private Empleado empleado;

    public EmpleadoDatosProf() {
    }

    public EmpleadoDatosProf(String categoria, BigDecimal sueldoBrutoAnual, Empleado empleado) {
        this.empleado = empleado;
        this.categoria = categoria;
        this.sueldoBrutoAnual = sueldoBrutoAnual;
    }

    public Long getId() {
        return id;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public BigDecimal getSueldoBrutoAnual() {
        return sueldoBrutoAnual;
    }

    public void setSueldoBrutoAnual(BigDecimal sueldoBrutoAnual) {
        this.sueldoBrutoAnual = sueldoBrutoAnual;
    }

    public Empleado getEmpleado() {
        return empleado;
    }

    public void setEmpleado(Empleado empleado) {
        this.empleado = empleado;
    }

    @Override
    public String toString() {
        return "EmpleadoDatosProf{" +
                "id=" + id +
                ", categoria='" + categoria + '\'' +
                ", sueldoBrutoAnual=" + sueldoBrutoAnual +
                ", empleado=" + empleado +
                '}';
    }
}
