# Repository guidance

## Build and verification

- Single Maven project targeting Java 25; there is no Maven wrapper. Run `mvn test` to compile production and test sources.
- The default Surefire 2.12.4 currently reports **0 tests** for the JUnit Jupiter test; a successful `mvn test` does not verify its assertions.
- `AppConsultasJPQLTest` uses the real `empresa_pu` database, commits fixtures, and deletes **all** `EmpleadoDatosProf`, `Empleado`, and `Departamento` rows after each test. Use an isolated database if enabling or running it. Its test bodies catch assertion failures and report them as `[ERR]` instead of failing JUnit; inspect the printed report.

## Persistence and execution

- Entry points are `org.ejemplo.Main` (persistence examples) and `org.ejemplo.AppConsultasJPQL` (interactive JPQL examples); entities are in `src/main/java/org/ejemplo/modelo`.
- `src/main/resources/META-INF/persistence.xml` defines the resource-local `empresa_pu` unit and MariaDB connection at `localhost:3306/empresaorm` (`root`/`root`). Hibernate uses `validate`, so the database and matching schema must already exist.
- `Main` commits two departments and three employees on each run; `AppConsultasJPQL` also attempts a salary update. Do not run them against data you need to preserve.
- Mapping relationships are intentionally demonstrated: `Empleado` owns a required many-to-one department, `CocheEmpresa` owns a one-to-one employee link, `EmpleadoDatosProf` shares its employee primary key via `@MapsId`, and `Proyecto` owns the `proyecto_departamento` many-to-many join table.
