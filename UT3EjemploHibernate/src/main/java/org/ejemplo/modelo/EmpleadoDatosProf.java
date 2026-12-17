package org.ejemplo.modelo;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "empleados_datos_prof", schema = "empresaorm")
public class EmpleadoDatosProf {
    @Id
    private Long id;

    @Column(name = "num_emp", nullable = false, unique = true)
    private Long numEmp;

    @Column(nullable = false, length = 12)
    private String categ;

    @Column(name = "sueldo_bruto_anual", nullable = false, precision = 10, scale = 2)
    private BigDecimal sueldoBrutoAnual;

    @OneToOne
    @MapsId
    @JoinColumn(name = "id")
    private Empleado empleado;

    public EmpleadoDatosProf() {
    }

    public EmpleadoDatosProf(Long numEmp, String categ, BigDecimal sueldoBrutoAnual) {
        this.numEmp = numEmp;
        this.categ = categ;
        this.sueldoBrutoAnual = sueldoBrutoAnual;
    }

    public EmpleadoDatosProf(Empleado empleado, Long numEmp, String categ, BigDecimal sueldoBrutoAnual) {
        this(numEmp, categ, sueldoBrutoAnual);
        this.empleado = empleado;
    }

    public Long getId() {
        return id;
    }

    public Long getNumEmp() {
        return numEmp;
    }

    public void setNumEmp(Long numEmp) {
        this.numEmp = numEmp;
    }

    public String getCateg() {
        return categ;
    }

    public void setCateg(String categ) {
        this.categ = categ;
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
                ", numEmp=" + numEmp +
                ", categ='" + categ + '\'' +
                ", sueldoBrutoAnual=" + sueldoBrutoAnual +
                ", empleado=" + empleado +
                '}';
    }
}
