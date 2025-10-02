# Projet de Gestion de Personnes en Microservices

Ce projet est une application de démonstration illustrant une architecture de microservices pour la gestion de personnes. Il utilise la communication asynchrone via Apache Kafka et la sérialisation de données avec Avro et Confluent Schema Registry.

## Architecture

Le système est composé de deux microservices principaux, chacun avec sa propre base de données, qui communiquent via des événements Kafka.

### Flux de données

1.  Un utilisateur envoie une requête `POST /persons` à `ms-a` avec les informations d'une personne.
2.  **MS-A** :
    *   Sauvegarde la personne dans sa base de données MySQL (`msa_db`) avec le statut `EN_ATTENTE`.
    *   Publie un événement `PersonEvent` sur le topic Kafka `person-created-topic`.
3.  **MS-B** :
    *   Consomme l'événement `PersonEvent`.
    *   Calcule l'âge de la personne à partir de sa date de naissance.
    *   Sauvegarde le résultat du calcul (ID personne, âge, statut) dans sa propre base de données (`msb_db`).
    *   Publie un événement `AgeCalculationResult` sur le topic Kafka `age-calculation-result-topic` avec le résultat (`TERMINE` ou `ECHEC`).
4.  **MS-A** :
    *   Consomme l'événement `AgeCalculationResult`.
    *   Met à jour l'âge et le statut de la personne dans sa base de données.

### Schéma de l'architecture

```
[Client] -> [POST /persons] -> [MS-A] --(PersonEvent)--> [Kafka] --(PersonEvent)--> [MS-B]
                                  ^                                                     |
                                  |                                                     v
                                  |                                               (Calcule l'âge)
                                  |
                                  '--(AgeCalculationResult)-- [Kafka] <--(AgeCalculationResult)--'
```

## Modules du Projet

*   `avro-schemas`: Un module Maven qui contient les schémas Avro (`.avsc`) pour les événements partagés entre les microservices. La compilation de ce module génère les classes Java correspondantes.
*   `ms-a`: Microservice Spring Boot qui expose l'API REST pour la gestion des personnes. Il est responsable de la création et de la mise à jour des données des personnes.
*   `ms-b`: Microservice Spring Boot qui est responsable de la logique métier de calcul de l'âge. Il n'expose pas d'API pour la création mais pour la consultation des âges calculés.

## Technologies Utilisées

*   **Langage**: Java 21
*   **Framework**: Spring Boot 3
*   **Gestion de projet**: Maven
*   **Bases de données**: MySQL (une par microservice)
*   **Messagerie**: Apache Kafka
*   **Sérialisation**: Avro & Confluent Schema Registry
*   **Conteneurisation**: Docker & Docker Compose
*   **ORM**: Spring Data JPA / Hibernate
*   **Utilitaires**: Lombok
*   **Documentation API**: SpringDoc (Swagger UI)

## Prérequis

Avant de commencer, assurez-vous d'avoir installé les outils suivants :

*   JDK 21 ou une version supérieure
*   Apache Maven 3.8+
*   Docker et Docker Compose

## Comment lancer le projet

1.  **Démarrer l'infrastructure**

    À la racine du projet, exécutez la commande suivante pour démarrer tous les services d'infrastructure (Kafka, Zookeeper, Schema Registry, et les deux bases de données MySQL) en arrière-plan :

    ```bash
    docker-compose up -d
    ```

2.  **Compiler le projet**

    Utilisez le wrapper Maven pour compiler l'ensemble des modules et générer les classes Avro :

    ```bash
    ./mvnw clean install
    ```
    (Sur Windows, utilisez `mvnw.cmd clean install`)

3.  **Lancer les microservices**

    Ouvrez deux terminaux distincts et lancez chaque microservice.

    *   **Terminal 1 : Lancer MS-A**
        ```bash
        java -jar ms-a/target/ms-a-0.0.1-SNAPSHOT.jar
        ```

    *   **Terminal 2 : Lancer MS-B**
        ```bash
        java -jar ms-b/target/ms-b-0.0.1-SNAPSHOT.jar
        ```

## Endpoints de l'API

Une fois les services démarrés, vous pouvez interagir avec eux via leurs interfaces Swagger.

### MS-A (Service de Personnes)

*   **Port**: `8082`
*   **Swagger UI**: [http://localhost:8082/swagger-ui.html](http://localhost:8082/swagger-ui.html)

| Méthode | Endpoint         | Description                                      |
|---------|------------------|--------------------------------------------------|
| `POST`  | `/persons`       | Crée une nouvelle personne.                      |
| `GET`   | `/persons/{id}`  | Récupère les informations d'une personne par son ID. |

**Exemple de corps pour `POST /persons`** :
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "address": "123 Main St",
  "birthDate": "1990-01-15",
  "phone": "555-1234"
}
```

### MS-B (Service de Calcul d'Âge)

*   **Port**: `8081`
*   **Swagger UI**: [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html)

| Méthode | Endpoint           | Description                                                |
|---------|--------------------|------------------------------------------------------------|
| `GET`   | `/ages/{personId}` | Récupère l'âge calculé pour une personne par son ID.       |

