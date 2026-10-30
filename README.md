# Airline Management System

A JavaFX coursework application for flight search, seat reservations, tickets and staff operations. The project also includes a separate simulation for comparing synchronized and unsynchronized seat access.

[Türkçe](README.tr.md)

## Structure

- `src/main/java/com/airline/model/`: flights, planes, seats, users and reservations.
- `service/`: search, pricing, reservation and text-file operations.
- `ui/`: JavaFX screens.
- `concurrency/`: passenger threads, coordinated simulation and reports.
- `src/test/java/com/airline/service/`: JUnit 5 service tests.
- `data/`: the application's text files.

The concurrency demonstration uses CountDownLatch to start passenger threads together. It compares the available reservation methods; it is not a claim that every application operation is safe under concurrent access.

## Build and test

Use JDK 17 or newer with JAVA_HOME pointing to the JDK. JavaFX dependencies and Maven are resolved by the Maven wrapper.

```sh
./mvnw test
./mvnw javafx:run
```

On Windows, use `mvnw.cmd` instead of `./mvnw`. Run from the repository root so the relative data paths resolve correctly. Tests do not require opening the graphical interface.

On 30 October 2026, the Maven test run passed **36 tests**: 13 pricing, 11 search and 12 seat-management tests. That run used OpenJDK 27 with the project's Java 17 source/target settings. The graphical interface and every concurrency scenario were not part of that test run.

## Scope

This is an educational desktop project with text-file persistence. It is not a production airline booking system, payment service or production authentication design. There is no packaged installer or automated CI workflow in this repository.
