# SmartCity360 — Urban Infrastructure Management

<img width="1600" height="900" alt="smartcity360-cover" src="https://github.com/user-attachments/assets/26bc15ff-31dd-4dfa-b0ed-8ce0fff11c17" />


## Overview

SmartCity360 is a JavaFX desktop application that demonstrates how five object-oriented design patterns can address practical urban infrastructure management challenges. It integrates energy meter security, hierarchical city zones, citizen complaint escalation, streetlight configuration sharing, and dynamic policy evaluation into a single application.

Developed as an academic project for **Object Oriented Design Patterns II (OODP II)** in the Bachelor of Engineering (Hons) in Software Engineering programme. The system uses simulated city operations and sample data to demonstrate software design principles; it is not a production municipal platform.

## Design patterns and features

| Design pattern | Category | Module | Implementation |
| --- | --- | --- | --- |
| Decorator | Structural | Energy Meter Security | Dynamically compose token authentication, GZIP compression and AES-GCM encryption. Store and recover protected readings. |
| Composite | Structural | Smart Zone Management | Represent cities, districts, streets and buildings as a hierarchy. Perform power shutdown, restoration and aggregate energy reporting. |
| Chain of Responsibility | Behavioral | Complaint Management | Route complaints according to severity and persist assignment and escalation history. |
| Flyweight | Structural | Streetlight Management | Reuse shared light configurations while maintaining individual IDs, locations and power states. |
| Interpreter | Behavioral | City Policy Management | Parse and evaluate a domain-specific language (DSL) for noise limits and parking hours, including AND, OR and parentheses. |

### Implementation highlights

- **Decorator:** `DataStream`, `EnergyMeterStream`, and concrete decorators allow additional processing without modifying the original stream. Saving protected readings requires all three layers.
- **Composite:** `ZoneComponent` provides a common interface for individual buildings and groups of zones. Operations propagate recursively through the hierarchy.
- **Chain of Responsibility:** `LocalStaffHandler` → `SupervisorHandler` → `CityManagerHandler`. Low, medium and high severity complaints are assigned at the appropriate level; critical complaints currently remain unresolved.
- **Flyweight:** `StreetLightFactory` caches `StreetLightType` objects by technology, wattage and color temperature. `StreetLightScaleDemo` creates 10,000 streetlights using three shared configurations to illustrate object reuse.
- **Interpreter:** `PolicyParser` builds expression objects evaluated against a `PolicyContext`. Policy definitions can be saved and retrieved through SQLite.

Example policy:

```text
NOISE <= 60 AND PARKING BETWEEN 8 AND 18
```

With a noise level of 55 dB and current hour 14, this policy evaluates to `true`.

## Screenshots

### Smart City Overview

![Main dashboard](docs/images/dashboard.png)

### Complaint Management

![Complaint management and escalation](docs/images/complaint.png)

### City Policy Interpreter

![Policy editor](docs/images/policy.png)

## Technology stack

| Technology | Purpose |
| --- | --- |
| Java 17 | Application logic and design pattern implementations |
| JavaFX 17.0.16 | Desktop graphical user interface |
| FXML and CSS | UI layouts and styling |
| SQLite | Local persistent storage |
| SQLite JDBC 3.54.1.0 | Database connectivity |
| Apache Maven | Build and dependency management |

## Architecture

The project follows a modular monolithic architecture with domain-based pattern packages, JavaFX controllers, business logic and a separate data access layer. All modules run within one desktop application and share a local SQLite database.

```mermaid
flowchart TD
    A[JavaFX UI - FXML and CSS] --> B[Controllers]
    B --> C[Design pattern implementations]
    B --> D[Service layer]
    D --> C
    B --> E[DAO layer]
    D --> E
    E --> F[(SQLite)]
```

### Project structure

```text
SmartCity360/
├── pom.xml
├── README.md
├── docs/
│   └── images/
└── src/
    └── main/
        ├── java/lk/rasheeda/
        │   ├── MainApp.java
        │   ├── config/
        │   ├── controller/
        │   ├── database/
        │   ├── demo/
        │   ├── model/
        │   ├── patterns/
        │   │   ├── security/
        │   │   ├── zone/
        │   │   ├── complaint/
        │   │   ├── streetlight/
        │   │   └── policy/
        │   └── service/
        └── resources/
            ├── css/
            └── fxml/
```

## Getting started

### Prerequisites

- JDK 17
- Apache Maven (available on your PATH)
- A desktop environment capable of running JavaFX
- IntelliJ IDEA or another Java IDE (optional)

### Run locally

1. Clone the repository using its GitHub **Code** menu, or download and extract the source ZIP.
2. Open a terminal in the project root (the directory containing `pom.xml`).
3. Verify the tools and run the application:

```bash
java -version
mvn -version
mvn clean javafx:run
```

Maven resolves the JavaFX and SQLite JDBC dependencies. The main application class is `lk.rasheeda.MainApp`.

Alternatively, open `pom.xml` as a Maven project in IntelliJ IDEA, set the project SDK to Java 17, reload Maven dependencies and execute the `javafx:run` Maven goal.

### Local storage

No external database server is required. On startup, the application initializes `data/smartcity360.db` and seeds missing zone demonstration records. The demo AES key is generated when needed at `data/demo-aes.key`. These runtime files should remain local and must not be committed. Keep a local backup of the key and database together if encrypted readings need to be recovered later.

## Testing and demonstrations

The project includes standalone demonstration classes under `src/main/java/lk/rasheeda/demo/`. Functional test scenarios documented during the assessment cover:

| Module | Verification scenario |
| --- | --- |
| Security | Process, store and recover a protected meter reading |
| Zones | Shut down a district and verify child building power states |
| Complaints | Submit different severity levels and inspect routing history |
| Streetlights | Verify shared configuration references with repeated light types |
| Policies | Evaluate valid DSL expressions and inspect Boolean results |

The streetlight scaling demonstration can be run from the IDE using `lk.rasheeda.demo.streetlight.StreetLightScaleDemo`. It is an object-sharing demonstration, not a production performance benchmark.

## Learning outcomes

- Applying structural and behavioral design patterns to practical problems.
- Separating UI, business logic, domain behavior and persistence responsibilities.
- Designing reusable, extensible components through interfaces and object composition.
- Integrating local database persistence with a modular JavaFX application.
- Documenting architectural decisions and verifying functionality through demonstrations and functional scenarios.

## Scope and limitations

This project is an educational simulation. Authentication and key storage are demonstration-level implementations, not a production security system. Critical complaint escalation does not yet have a dedicated handler, and the policy interpreter supports a limited DSL grammar. Real-time device integration and production deployment are outside the current scope.

## Academic context and references

Developed for Object Oriented Design Patterns II as part of the Bachelor of Engineering (Hons) in Software Engineering programme. This repository is intended to showcase learning and implementation work, subject to applicable institutional academic integrity and sharing rules. Do not copy or submit this work as your own assessment.

- Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1994). *Design Patterns: Elements of Reusable Object-Oriented Software*. Addison-Wesley.
- [Java SE 17 API documentation](https://docs.oracle.com/en/java/javase/17/docs/api/)
- [OpenJFX documentation](https://openjfx.io/)
- [SQLite documentation](https://www.sqlite.org/docs.html)
- [Apache Maven documentation](https://maven.apache.org/guides/)
