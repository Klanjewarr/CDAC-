# Spring & Hibernate Learning Harness (`AGENTS.md`)

This workspace applies **Harness Engineering** principles (`walkinglabs/learn-harness-engineering`) to master the CDAC PGCP-AC *Web Based Java Programming* syllabus through practical, test-verified Spring & Hibernate modules.

## 5 Harness Subsystems
1. **Instructions (`AGENTS.md`)**: Read this file and `progress.md` before starting any session.
2. **State (`progress.md`)**: Tracks the current module, completed syllabus topics, and next atomic step.
3. **Verification**: A module is **NOT** complete until `.\mvnw.cmd test` passes with zero failures.
4. **Atomic Scope**: Work on **one module at a time**. Do not jump ahead to Security or Microservices until the current module's tests pass.
5. **Session Lifecycle (`init.ps1`)**: Run `.\init.ps1` at the start of every session to verify JDK/Maven and run existing tests.

## Project Domain: Library Management System
Directly aligns with the CDAC Lab exercises (Sessions 2–27):
- Entities: `Book`, `Author`, `Member`, `BorrowRecord`
- Architecture: Controller (REST/MVC) → Service (Business Logic + DI) → Repository (Spring Data JPA / Hibernate) → H2 / MySQL
