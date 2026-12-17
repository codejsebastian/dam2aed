# Repository guidance

## Build and verification

- This is a single Maven project targeting Java 25; there is no Maven wrapper. Run `mvn test` for the available compile/test verification (there are no test sources or configured lint/format/typecheck tasks).

## Persistence and execution

- The runnable entry point is `org.ejemplo.Main`; JPA entities are in `src/main/java/org/ejemplo/modelo`.
- `src/main/resources/META-INF/persistence.xml` defines the resource-local `empresa_pu` unit and local MariaDB connection (`empresaorm`, `root`/`root`). Database runs require that MariaDB and the database exist.
- Hibernate uses `hibernate.hbm2ddl.auto=update`, so running the app or changing mappings can alter the local schema.
- `Main` currently creates and persists an `I+D` department, its employee, and a company car. It writes data on every run; its CRUD examples are otherwise commented out.
- Mapping relationships are intentionally demonstrated: `Empleado` owns a required many-to-one department, `CocheEmpresa` owns a one-to-one employee link, `EmpleadoDatosProf` shares its employee primary key via `@MapsId`, and `Proyecto` owns the `proyecto_departamento` many-to-many join table.
