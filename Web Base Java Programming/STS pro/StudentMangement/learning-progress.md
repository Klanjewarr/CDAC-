# Learning Progress (`StudentMangement`)

Tracks completed concepts, verified labs, and upcoming practicals aligned with the **CDAC PGCP-AC Web Based Java Programming** syllabus.

## Current Status
- **Baseline:** Spring Boot 4.2.0 + Java 21 + JSP CRUD (`StudentController`, `StudentService`, `Student` with in-memory `List<Student>`).
- **Next Active Lab:** **Lab 2 — Hibernate & Spring Data JPA (Sessions 8–11, 20–21)** (`@Entity`, `JpaRepository`, derived query methods, `@Query`).

## Syllabus Practical Roadmap
- [x] **Lab 0: Harness & Baseline Verification** — `AGENTS.md`, `learning-progress.md`, JDK 21 `JAVA_HOME` fix, `mvnw.cmd test` passing.
- [x] **Lab 1: Spring Core (IoC & DI) & Optional Safety** — Refactored field `@Autowired` to constructor injection (`private final StudentService`) in `StudentController`, replaced `Optional.get()` with `orElseThrow()` in `StudentService`, and added unit tests in `StudentServiceTest` (`mvnw.cmd test` passing: 3/3).
- [ ] **Lab 2: Hibernate & Spring Data JPA (Sessions 8–11, 20–21)** — Add `spring-boot-starter-data-jpa` + H2/MySQL, convert `Student` to `@Entity`, create `StudentRepository extends JpaRepository`, use derived query methods / `@Query`.
- [ ] **Lab 3: Validations & Exception Handling (Sessions 12–15)** — Add Bean Validation (`@NotBlank`, `@Email`) and `@ControllerAdvice`.
- [x] **Lab 4: Spring AOP (Session 22)** — Implemented `StudentAspect` (`@Aspect`, `@Pointcut`, `@Before`, `@After`, `@AfterReturning`, `@AfterThrowing`, `@Around`) to log controller and service layer execution and timing (`mvnw.cmd test` passing: 6/6).
- [ ] **Lab 5: RESTful Web Services (Sessions 23–24)** — Add `@RestController` JSON endpoints (`/api/students`) + OpenAPI/Swagger.
- [ ] **Lab 6: Testing in Spring (Session 25)** — Unit & integration tests for Repository, Service, and Controller.
- [ ] **Lab 7: Spring Security & JWT (Sessions 26–27)** — Authentication and authorization.
