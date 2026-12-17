package org.ejemplo.modelo;

import jakarta.persistence.*;

@Entity
@Table(name = "coche_empresa", schema = "empresaorm")
public class CocheEmpresa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @Column(nullable = false, unique = true, length = 8)
    private String matricula;

    @OneToOne
    @JoinColumn(name = "id_empleado", unique = true)
    private Empleado empleado;

    public CocheEmpresa() {
    }

    public CocheEmpresa(String matricula) {
        this.matricula = matricula;
    }

    public Long getId() {
        return id;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public Empleado getEmpleado() {
        return empleado;
    }

    public void setEmpleado(Empleado empleado) {
        this.empleado = empleado;
    }

    @Override
    public String toString() {
        return "CocheEmpresa{" +
                "id=" + id +
                ", matricula='" + matricula + '\'' +
                ", empleado=" + empleado +
                '}';
    }
}
