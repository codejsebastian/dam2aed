package biblioteca.modelo.entidad;

import jakarta.persistence.*;

@Entity
@Table(name = "fichas", schema = "biblioteca_test")
public class Ficha {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @Column(nullable = false, unique = true, length = 200)
    private String resumen;

    @OneToOne
    @JoinColumn(name = "libro_id", nullable = false, unique = true)
    private Libro libro;

    public Ficha() {
    }

    public Ficha(Long id, String resumen) {
        this.id = id;
        this.resumen = resumen;
    }

    public Long getId() {
        return id;
    }

    public String getResumen() {
        return resumen;
    }

    public void setResumen(String resumen) {
        this.resumen = resumen;
    }

    public Libro getLibro() {
        return libro;
    }

    public void setLibro(Libro libro) {
        this.libro = libro;
    }

    @Override
    public String toString() {
        return "Ficha{" +
                "id=" + id +
                ", resumen='" + resumen + '\'' +
                '}';
    }
}
