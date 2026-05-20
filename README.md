# Dependency Injection Demo

<p align="center">
  <a href="https://wallpapers.com/background/3d-fish-tank-background-h71arx3rjjo7g410.html">
    <img src="./docs/aquarium-thumbnail.jpg" alt="Colorful tropical fish swimming in a 3D fish tank" width="100%"/>
  </a>
</p>

<p align="center">
  <sub>Wallpaper by <a href="https://wallpapers.com/">arid</a> from <a href="https://wallpapers.com/background/3d-fish-tank-background-h71arx3rjjo7g410.html">Wallpapers.com</a></sub>
</p>

[![Java](https://img.shields.io/badge/Java-25-orange)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.6-brightgreen)](https://spring.io/projects/spring-boot)
[![License](https://img.shields.io/badge/License-Educational-blue)](#license)

> **Educational project** — Learn how Spring Boot wires dependencies using a simple aquarium-care metaphor.

**Languages:** English (this page) · [Français](README.fr.md)

---

## Overview

This repository is a **hands-on introduction to Dependency Injection (DI)** in Spring Boot. Instead of abstract examples, it uses a small domain: caring for fish in an aquarium. Three service classes implement the same behavior while demonstrating **three different ways** Spring can inject collaborators.

You will see:

- How Spring discovers and registers **beans** (`@Component`, `@Service`)
- **Constructor injection** (recommended)
- **Setter injection** with `@Autowired`
- **Field injection** with `@Autowired` (common but discouraged in production code)

The app does not expose HTTP endpoints; collaborators log to the console so you can focus on **how objects are created and linked**, not on web layers.

---

## Learning objectives

After exploring this project, you should be able to:

1. Explain **Inversion of Control (IoC)** and why the framework creates objects instead of `new`.
2. Identify **stereotype annotations** (`@Component`, `@Service`) and the role of `@SpringBootApplication`.
3. Compare **constructor**, **setter**, and **field** injection in Spring.
4. Argue why **constructor injection** is preferred for required dependencies.
5. Read a minimal Spring Boot project layout (`core` vs `services` packages).

---

## Prerequisites

| Tool | Version |
|------|---------|
| JDK | 25 |
| Maven | 3.9+ (or use the included `./mvnw` wrapper) |
| IDE | Optional (IntelliJ IDEA, VS Code, Eclipse) |

Basic familiarity with Java and object-oriented design is enough; no prior Spring experience is required.

---

## Quick start

```bash
# Clone the repository
git clone <your-repo-url>
cd dependency-injection-demo

# Run the application
./mvnw spring-boot:run
```

The application starts successfully when the Spring context loads all beans. Run tests with:

```bash
./mvnw test
```

---

## Project structure

```
dependency-injection-demo/
├── pom.xml
├── src/main/java/com/di/demo/
│   ├── DependencyInjectionDemoApplication.java   # Entry point (@SpringBootApplication)
│   ├── core/                                       # Reusable collaborators (beans)
│   │   ├── FishFeeder.java
│   │   ├── WaterQualityChecker.java
│   │   └── FishHealthJournal.java
│   └── services/                                   # Orchestration — three DI styles
│       ├── AquariumCareServiceV1.java              # Constructor injection
│       ├── AquariumCareServiceV2.java              # Constructor + setter injection
│       └── AquariumCareServiceV3.java              # Field injection
└── src/main/resources/
    └── application.yaml
```

| Package | Responsibility |
|---------|----------------|
| `core` | Small, focused **components** that perform one task (feed, check water, log health). |
| `services` | **Services** that coordinate collaborators to complete a use case (`takeCareOfFish`). |

---

## Domain model (metaphor)

| Class | Role |
|-------|------|
| `WaterQualityChecker` | Verifies pH, temperature, ammonia, nitrites, nitrates. |
| `FishFeeder` | Feeds a named fish. |
| `FishHealthJournal` | Records a health note for a fish. |
| `AquariumCareServiceV*` | Runs the full “daily care” workflow for one fish. |

All three `AquariumCareService` variants call the same collaborators in the same order; only **how dependencies are injected** differs.

---

## The three injection styles

### V1 — Constructor injection (recommended)

```java
@Service
public class AquariumCareServiceV1 {

    private final WaterQualityChecker waterQualityChecker;
    private final FishFeeder fishFeeder;
    private final FishHealthJournal fishHealthJournal;

    public AquariumCareServiceV1(WaterQualityChecker waterQualityChecker,
                               FishFeeder fishFeeder,
                               FishHealthJournal fishHealthJournal) {
        this.waterQualityChecker = waterQualityChecker;
        this.fishFeeder = fishFeeder;
        this.fishHealthJournal = fishHealthJournal;
    }
    // ...
}
```

**Why prefer this?**

- Dependencies are **required** and **immutable** (`final`).
- The class is easy to **unit test** without Spring (pass mocks in the constructor).
- From Spring 4.3+, a single constructor does not need `@Autowired`.
- Failures appear at **startup** if a bean is missing, not at runtime on a code path.

---

### V2 — Constructor + setter injection

```java
@Service
public class AquariumCareServiceV2 {

    private final WaterQualityChecker waterQualityChecker;
    private final FishFeeder fishFeeder;
    private FishHealthJournal fishHealthJournal;

    public AquariumCareServiceV2(WaterQualityChecker waterQualityChecker,
                                 FishFeeder fishFeeder) {
        this.waterQualityChecker = waterQualityChecker;
        this.fishFeeder = fishFeeder;
    }

    @Autowired
    public void setFishHealthJournal(FishHealthJournal fishHealthJournal) {
        this.fishHealthJournal = fishHealthJournal;
    }
    // ...
}
```

**When setter injection is used**

- Optional or **reconfigurable** dependencies.
- Legacy APIs or frameworks that require a no-arg constructor.

Here, `fishHealthJournal` is injected after construction. The service defensively checks for `null` before recording—useful for teaching, but in production you would usually make the dependency required via constructor instead.

---

### V3 — Field injection

```java
@Service
public class AquariumCareServiceV3 {

    @Autowired
    private WaterQualityChecker waterQualityChecker;

    @Autowired
    private FishFeeder fishFeeder;

    @Autowired
    private FishHealthJournal fishHealthJournal;
    // ...
}
```

**Drawbacks**

- Harder to test without Spring or reflection.
- Hides required dependencies (no constructor contract).
- Encourages mutable fields and larger classes.

Field injection still appears in tutorials and older codebases; understanding it helps when reading legacy projects, but **new code should prefer constructor injection**.

---

## Comparison

| Criterion | V1 Constructor | V2 Setter | V3 Field |
|-----------|----------------|-----------|----------|
| Immutability | Yes (`final`) | Partial | No |
| Testability without Spring | Excellent | Good | Poor |
| Required deps explicit | Yes | Partial | No |
| `@Autowired` on members | No | On setter | On fields |
| Recommended for new code | **Yes** | Sometimes | **No** |

---

## How Spring wires everything

1. **`@SpringBootApplication`** on `DependencyInjectionDemoApplication` enables component scanning under `com.di.demo` and auto-configuration.
2. Classes annotated with **`@Component`** or **`@Service`** become **singleton beans** in the application context by default.
3. When creating `AquariumCareServiceV1`, Spring sees the constructor parameters, finds matching beans (`WaterQualityChecker`, `FishFeeder`, `FishHealthJournal`), and passes them in.
4. The same beans can be injected into **V2** and **V3**; you currently have **three service beans** in the context (one per version). In a real app you would typically keep **one** style per service type.

```mermaid
flowchart LR
    subgraph context [Spring Application Context]
        WQC[WaterQualityChecker]
        FF[FishFeeder]
        FHJ[FishHealthJournal]
        V1[AquariumCareServiceV1]
        V2[AquariumCareServiceV2]
        V3[AquariumCareServiceV3]
    end
    WQC --> V1
    FF --> V1
    FHJ --> V1
    WQC --> V2
    FF --> V2
    FHJ -.->|setter| V2
    WQC --> V3
    FF --> V3
    FHJ --> V3
```

---

## Experimenting locally

To **see injection in action**, you can temporarily invoke a service from the application entry point or add a `@CommandLineRunner` bean:

```java
@Bean
CommandLineRunner demo(AquariumCareServiceV1 care) {
    return args -> care.takeCareOfFish("Nemo");
}
```

Run the app and watch the console output from `FishFeeder`, `WaterQualityChecker`, and `FishHealthJournal`.

Try switching the injected type to `AquariumCareServiceV2` or `V3` and observe that behavior stays the same while wiring differs.

---

## Configuration

`src/main/resources/application.yaml`:

```yaml
spring:
  application:
    name: dependency-injection-demo
```

No custom ports or profiles are required for this demo.

---

## Technology stack

- **Spring Boot** 4.0.6
- **spring-boot-starter-webmvc** (context for a typical Spring app; no controllers in this demo)
- **Java** 25
- **JUnit 5** via `spring-boot-starter-webmvc-test` for context-load smoke test

---

## Further reading

- [Spring Framework — Dependency Injection](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html)
- [Spring Boot — Structuring your code](https://docs.spring.io/spring-boot/reference/using/structuring-your-code.html)
- [Baeldung — Constructor Dependency Injection in Spring](https://www.baeldung.com/constructor-injection-in-spring)

---

## License

This project is intended for **learning and teaching**. Use and adapt it freely in courses, workshops, and self-study.

---

## Contributing

Suggestions, typo fixes, and clearer examples are welcome via issues or pull requests.

**Français :** [Documentation complète en français](README.fr.md)
