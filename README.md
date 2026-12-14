# FirstIAappWithOllama

Assistant IA de gestion des commandes développé avec **Spring Boot**, **LangChain4j** et **Ollama**. Il interroge une base **PostgreSQL** au moyen d'outils Java exposés au modèle de langage.

## Fonctionnalités

- Interroger en langage naturel le statut et les informations de livraison d'une commande.
- Demander l'annulation d'une commande via un outil métier.
- Consulter et mettre à jour les commandes stockées dans PostgreSQL.
- Exécuter localement le modèle `qwen2.5:7b` avec Ollama.

> L'annulation modifie les données : les contrôles d'autorisation, les règles métier et la confirmation utilisateur doivent être appliqués côté serveur avant toute utilisation réelle.

## Stack technique

| Composant | Technologie |
|---|---|
| Backend | Java 21, Spring Boot |
| Intégration IA | LangChain4j |
| Modèle local | Ollama, `qwen2.5:7b` |
| Persistance | PostgreSQL 17, Spring Data JPA / Hibernate |
| Infrastructure locale | Docker Compose |
| API | HTTP REST |

## Architecture

```text
Client HTTP / Postman
        |
        v
Spring Boot REST API
        |
        v
Assistant LangChain4j <--> Ollama (qwen2.5:7b)
        |
        v
OrderTools
        |
        v
OrderService
        |
        v
OrderRepository (JPA)
        |
        v
PostgreSQL (Docker Compose)
```

## Prérequis

- Java 21
- Maven ou Maven Wrapper (`mvnw` / `mvnw.cmd`)
- Docker avec le plugin Docker Compose
- Ollama installé et accessible localement

## Démarrage local

### 1. Cloner le dépôt

```bash
git clone <URL_DU_DEPOT>
cd FirstIAappWithOllama
```

### 2. Configurer PostgreSQL

Créer un fichier `.env` à la racine du projet, sans le versionner :

```dotenv
POSTGRES_PASSWORD=<MOT_DE_PASSE_LOCAL>
```

Le fichier `docker-compose.yml` doit utiliser cette variable pour initialiser PostgreSQL, avec la base `orders_db`, l'utilisateur configuré pour le projet (dans l'environnement de développement actuel : `root`) et le port local `5432`.

Démarrer le conteneur :

```bash
docker compose up -d
docker compose ps
```

Vérifier la connexion, en adaptant l'utilisateur à votre Compose :

```bash
docker compose exec postgres psql -U root -d orders_db
```

> Le volume Docker conserve les données entre les redémarrages. `docker compose down -v` les supprime.

### 3. Préparer Ollama

```bash
ollama pull qwen2.5:7b
ollama list
```

Vérifier que le service Ollama est disponible sur `http://localhost:11434`. Si nécessaire, le démarrer avec `ollama serve`.

### 4. Configurer Spring Boot

Dans `src/main/resources/application.properties` :

```properties
spring.application.name=FirstIAappWithOllama
server.port=8080

spring.datasource.url=jdbc:postgresql://localhost:5432/orders_db
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true

app.ai.ollama.base-url=http://localhost:11434
app.ai.ollama.model=qwen2.5:7b
```

Définir la variable d'environnement `DB_PASSWORD` avec **la même valeur** que `POSTGRES_PASSWORD`. Le fichier `.env` de Docker Compose n'est pas automatiquement chargé par Spring Boot.

La stratégie JPA `validate` suppose que la table `orders` existe déjà et correspond à l'entité. Initialiser le schéma avant le premier démarrage si nécessaire ; idéalement, utiliser des migrations Flyway ou Liquibase.

### 5. Démarrer l'application

Sous Windows (PowerShell) :

```powershell
.\mvnw.cmd spring-boot:run
```

Sous Linux / WSL :

```bash
./mvnw spring-boot:run
```

Le backend est accessible sur `http://localhost:8080`.

## Modèle de données

L'entité `OrderEntity` contient :

| Champ | Type Java | Rôle |
|---|---|---|
| `id` | `Long` | Clé primaire générée |
| `orderId` | `String` | Identifiant métier unique |
| `customerName` | `String` | Client |
| `productName` | `String` | Produit |
| `status` | `String` | Statut de commande |
| `currentLocation` | `String` | Localisation actuelle |
| `expectedDelivery` | `LocalDate` | Livraison prévue |
| `totalAmount` | `BigDecimal` | Montant total |
| `paymentStatus` | `String` | Statut du paiement |

## Outils exposés à l'IA

| Outil | Description |
|---|---|
| `getOrderStatus(String orderId)` | Récupère le statut et les informations de livraison |
| `cancelOrder(String orderId)` | Demande l'annulation d'une commande via le service métier |

Les outils appellent `OrderService`, qui utilise `OrderRepository` pour accéder à PostgreSQL. Le modèle n'exécute pas directement de SQL.

## Tester l'API

L'endpoint utilisé dans le projet est :

```http
POST http://localhost:8080/api/assistant/chat
```

Exemple avec un corps JSON, **si le contrôleur accepte `@RequestBody`** :

```http
Content-Type: application/json
```

```json
{
  "message": "Quel est le statut de la commande CMD-001 ?"
}
```

Si le contrôleur utilise `@RequestParam`, envoyer plutôt `message` comme paramètre de requête. Adapter le test à la signature réelle du contrôleur.

Autres scénarios :

- « Quelle est la date de livraison prévue de CMD-001 ? »
- « Où se trouve actuellement CMD-001 ? »
- « Je souhaite annuler CMD-001. » (à tester uniquement sur des données de développement)

## Sécurité et limites

- Ne jamais versionner `.env`, les mots de passe ou les clés d'API.
- Limiter l'exposition de PostgreSQL à `127.0.0.1` en développement local.
- Valider les identifiants de commande et contrôler les droits d'accès côté backend.
- Exiger une confirmation avant une annulation et journaliser les modifications.
- La mémoire conversationnelle n'est pas garantie par la seule présence de LangChain4j : elle nécessite une configuration explicite.
- Le modèle et la base doivent être démarrés avant les tests de bout en bout.

## Évolutions possibles

- Mémoire conversationnelle isolée par session et persistée dans PostgreSQL.
- Authentification et autorisation des utilisateurs.
- Migrations SQL versionnées avec Flyway.
- Tests d'intégration pour les outils et les règles d'annulation.
- Conteneurisation du backend Spring Boot.

## Licence

Aucune licence de redistribution n'est définie pour le moment.
