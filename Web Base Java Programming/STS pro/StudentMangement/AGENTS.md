# StudentManagement Learning Harness (`AGENTS.md`)

This repository uses a **Harness Engineering** setup (inspired by `walkinglabs/learn-harness-engineering`) to learn **Spring, Hibernate, and Web-Based Java** (CDAC PGCP-AC syllabus) through small, verified practicals.

## 1. Teaching & Workflow Rules
- **Teach the important thing first:** Before implementing a new topic, explain the core concept, why it exists, and how it fits the Spring request pipeline.
- **One lab at a time:** Only implement the current active lab in `learning-progress.md`. Do not jump ahead or rewrite unrelated layers.
- **Keep state updated:** After finishing and verifying a lab, update `learning-progress.md` with what was learned and the next lab.

## 2. Environment & Verification Gate
- **JDK:** Java 21 is required (`C:\Program Files\Java\jdk-21.0.12`).
- **Mandatory Verification Command (PowerShell):**
  ```powershell
  $env:JAVA_HOME = 'C:\Program Files\Java\jdk-21.0.12'; .\mvnw.cmd test
  ```
- **Definition of Done:** A practical/lab is only complete when `mvnw.cmd test` compiles cleanly and passes with `0` failures and `0` errors.

## 3. Project Conventions
- **Stack:** Spring Boot 4.2.0, Java 21, Spring Web MVC, JSP (`tomcat-embed-jasper`), Maven Wrapper (`mvnw.cmd`).
- **Layers:** `controller` -> `service` -> `repository` (Spring Data JPA) -> `model` (`@Entity`).
- **Dependency Injection:** Prefer **constructor injection** over field `@Autowired` in new or refactored classes so dependencies are explicit and unit-testable.
- **Safety:** Do not call `.get()` on an `Optional` without checking or throwing a meaningful exception (`orElseThrow`).
