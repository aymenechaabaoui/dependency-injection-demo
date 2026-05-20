# Démo d'injection de dépendances

<p align="center">
  <a href="https://wallpapers.com/background/3d-fish-tank-background-h71arx3rjjo7g410.html">
    <img src="docs/aquarium-thumbnail.jpg" alt="Poissons tropicaux colorés nageant dans un aquarium 3D" width="100%"/>
  </a>
</p>

<p align="center">
  <sub>Fond d'écran par <a href="https://wallpapers.com/">arid</a> sur <a href="https://wallpapers.com/background/3d-fish-tank-background-h71arx3rjjo7g410.html">Wallpapers.com</a></sub>
</p>

[![Java](https://img.shields.io/badge/Java-25-orange)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.6-brightgreen)](https://spring.io/projects/spring-boot)
[![Licence](https://img.shields.io/badge/Licence-Éducatif-blue)](#licence)

> **Projet éducatif** — Apprenez comment Spring Boot assemble les dépendances à travers une métaphore simple : l'entretien d'un aquarium.

**Langues :** [English](README.md) · Français (cette page)

---

## Vue d'ensemble

Ce dépôt est une **introduction pratique à l'injection de dépendances (DI)** avec Spring Boot. Plutôt que des exemples abstraits, il utilise un petit domaine métier : prendre soin des poissons dans un aquarium. Trois classes de service implémentent le même comportement tout en illustrant **trois façons différentes** dont Spring peut injecter des collaborateurs.

Vous verrez :

- Comment Spring découvre et enregistre des **beans** (`@Component`, `@Service`)
- L'**injection par constructeur** (recommandée)
- L'**injection par setter** avec `@Autowired`
- L'**injection par champ** avec `@Autowired` (fréquente mais déconseillée en production)

L'application n'expose pas d'API HTTP ; les collaborateurs écrivent dans la console pour que vous vous concentriez sur **la création et le câblage des objets**, pas sur la couche web.

---

## Objectifs pédagogiques

Après avoir parcouru ce projet, vous devriez être capable de :

1. Expliquer l'**inversion de contrôle (IoC)** et pourquoi le framework crée les objets au lieu de `new`.
2. Reconnaître les **annotations stéréotype** (`@Component`, `@Service`) et le rôle de `@SpringBootApplication`.
3. Comparer l'injection par **constructeur**, **setter** et **champ** dans Spring.
4. Défendre le choix de l'**injection par constructeur** pour les dépendances obligatoires.
5. Lire l'organisation minimale d'un projet Spring Boot (packages `core` et `services`).

---

## Prérequis

| Outil | Version |
|-------|---------|
| JDK | 25 |
| Maven | 3.9+ (ou le wrapper `./mvnw` inclus) |
| IDE | Optionnel (IntelliJ IDEA, VS Code, Eclipse) |

Une base en Java et en programmation orientée objet suffit ; aucune expérience Spring n'est requise.

---

## Démarrage rapide

```bash
# Cloner le dépôt
git clone <url-de-votre-repo>
cd dependency-injection-demo

# Lancer l'application
./mvnw spring-boot:run
```

L'application démarre correctement lorsque le contexte Spring charge tous les beans. Exécuter les tests :

```bash
./mvnw test
```

---

## Structure du projet

```
dependency-injection-demo/
├── pom.xml
├── src/main/java/com/di/demo/
│   ├── DependencyInjectionDemoApplication.java   # Point d'entrée (@SpringBootApplication)
│   ├── core/                                       # Collaborateurs réutilisables (beans)
│   │   ├── FishFeeder.java
│   │   ├── WaterQualityChecker.java
│   │   └── FishHealthJournal.java
│   └── services/                                   # Orchestration — trois styles de DI
│       ├── AquariumCareServiceV1.java              # Injection par constructeur
│       ├── AquariumCareServiceV2.java              # Constructeur + setter
│       └── AquariumCareServiceV3.java              # Injection par champ
└── src/main/resources/
    └── application.yaml
```

| Package | Rôle |
|---------|------|
| `core` | Petits **composants** focalisés sur une tâche (nourrir, contrôler l'eau, journal de santé). |
| `services` | **Services** qui coordonnent les collaborateurs pour un cas d'usage (`takeCareOfFish`). |

---

## Modèle métier (métaphore)

| Classe | Rôle |
|--------|------|
| `WaterQualityChecker` | Vérifie le pH, la température, l'ammoniac, les nitrites et les nitrates. |
| `FishFeeder` | Nourrit un poisson identifié par son nom. |
| `FishHealthJournal` | Enregistre une note de santé pour un poisson. |
| `AquariumCareServiceV*` | Exécute le workflow complet de « soins quotidiens » pour un poisson. |

Les trois variantes de `AquariumCareService` appellent les mêmes collaborateurs dans le même ordre ; seule **la manière d'injecter les dépendances** change.

---

## Les trois styles d'injection

### V1 — Injection par constructeur (recommandée)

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

**Pourquoi la préférer ?**

- Les dépendances sont **obligatoires** et **immuables** (`final`).
- La classe est facile à **tester unitairement** sans Spring (mocks passés au constructeur).
- Depuis Spring 4.3+, un constructeur unique n'a pas besoin de `@Autowired`.
- Les erreurs de bean manquant apparaissent au **démarrage**, pas plus tard sur un chemin d'exécution rare.

---

### V2 — Constructeur + injection par setter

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

**Quand utiliser les setters**

- Dépendances **optionnelles** ou reconfigurables.
- APIs legacy exigeant un constructeur sans argument.

Ici, `fishHealthJournal` est injecté après la construction. Le service vérifie `null` avant d'enregistrer — utile pour l'enseignement ; en production, on rendrait plutôt cette dépendance obligatoire via le constructeur.

---

### V3 — Injection par champ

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

**Inconvénients**

- Tests difficiles sans Spring ou réflexion.
- Les dépendances obligatoires ne sont pas visibles dans le constructeur.
- Favorise des champs mutables et des classes plus difficiles à maintenir.

L'injection par champ reste présente dans les tutoriels et le code ancien ; la comprendre aide à lire l'existant, mais le **nouveau code devrait préférer le constructeur**.

---

## Comparaison

| Critère | V1 Constructeur | V2 Setter | V3 Champ |
|---------|-------------------|-----------|----------|
| Immutabilité | Oui (`final`) | Partielle | Non |
| Tests sans Spring | Excellente | Bonne | Faible |
| Dépendances requises explicites | Oui | Partiel | Non |
| `@Autowired` sur les membres | Non | Sur le setter | Sur les champs |
| Recommandé pour du nouveau code | **Oui** | Parfois | **Non** |

---

## Comment Spring assemble le tout

1. **`@SpringBootApplication`** sur `DependencyInjectionDemoApplication` active le scan des composants sous `com.di.demo` et l'auto-configuration.
2. Les classes **`@Component`** ou **`@Service`** deviennent des **beans singleton** dans le contexte par défaut.
3. Lors de la création de `AquariumCareServiceV1`, Spring lit les paramètres du constructeur, trouve les beans correspondants et les injecte.
4. Les mêmes beans alimentent **V2** et **V3** ; le contexte contient actuellement **trois beans de service** (une version chacun). Dans une vraie application, on ne garderait en général **qu'un seul** style par type de service.

```mermaid
flowchart LR
    subgraph context [Contexte Spring]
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

## Expérimenter en local

Pour **voir l'injection en action**, ajoutez temporairement un bean `@CommandLineRunner` :

```java
@Bean
CommandLineRunner demo(AquariumCareServiceV1 care) {
    return args -> care.takeCareOfFish("Nemo");
}
```

Relancez l'application et observez la sortie console. Remplacez `AquariumCareServiceV1` par `V2` ou `V3` : le comportement reste identique, seul le câblage change.

---

## Configuration

`src/main/resources/application.yaml` :

```yaml
spring:
  application:
    name: dependency-injection-demo
```

Aucun port ni profil personnalisé n'est nécessaire pour cette démo.

---

## Stack technique

- **Spring Boot** 4.0.6
- **spring-boot-starter-webmvc**
- **Java** 25
- **JUnit 5** pour un test de chargement du contexte

---

## Pour aller plus loin

- [Spring Framework — Injection de dépendances](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html)
- [Spring Boot — Structurer votre code](https://docs.spring.io/spring-boot/reference/using/structuring-your-code.html)
- [Baeldung — Constructor Dependency Injection in Spring](https://www.baeldung.com/constructor-injection-in-spring) (anglais)

---

## Licence

Projet destiné à l'**apprentissage et à l'enseignement**. Libre d'utilisation et d'adaptation en cours, ateliers et autoformation.

---

## Contribution

Suggestions, corrections et exemples plus clairs : issues ou pull requests bienvenues.

**English:** [Full documentation in English](README.md)
