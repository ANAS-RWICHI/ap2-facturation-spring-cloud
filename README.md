# Activité pratique n°2 — Facturation avec Spring Cloud

L'application crée des factures associant un client à des lignes de produits. Le service de facturation utilise OpenFeign pour récupérer les clients et les produits, puis enregistre le nom du client, les libellés et les prix unitaires au moment de la facturation.

## Architecture

```mermaid
flowchart LR
    UI["Angular · 4201"] --> GW["Spring Cloud Gateway · 9998"]
    GW --> C["Customer Service · 8181"]
    GW --> I["Inventory Service · 8182"]
    GW --> B["Billing Service · 8183"]
    B -->|"OpenFeign"| C
    B -->|"OpenFeign"| I
    E["Eureka · 8762"] -.-> GW
    E -.-> B
    CFG["Config Server · 8889"] -.-> GW
    CFG -.-> C
    CFG -.-> I
    CFG -.-> B
```

Chaque service métier a sa propre base H2. Eureka enregistre les instances. Le serveur de configuration utilise le profil natif. Les ports, les sources de données, les routes de la passerelle et la devise de facturation sont dans son répertoire `src/main/resources/config-repo`.

## Lancer

Utiliser Java 21 et Node.js 24. Depuis la racine du dépôt, construire les six applications avec `./mvnw package` ou `.\mvnw.cmd package` sous Windows.

Dans des terminaux séparés, lancer les JAR dans cet ordre. Attendre le démarrage du serveur de configuration et d'Eureka avant de lancer les autres services.

| Ordre | Commande depuis la racine |
|---|---|
| 1 | `java -jar config-service/target/config-service-0.0.1-SNAPSHOT.jar` |
| 2 | `java -jar discovery-service/target/discovery-service-0.0.1-SNAPSHOT.jar` |
| 3 | `java -jar customer-service/target/customer-service-0.0.1-SNAPSHOT.jar` |
| 4 | `java -jar inventory-service/target/inventory-service-0.0.1-SNAPSHOT.jar` |
| 5 | `java -jar billing-service/target/billing-service-0.0.1-SNAPSHOT.jar` |
| 6 | `java -jar gateway-service/target/gateway-service-0.0.1-SNAPSHOT.jar` |

Attendre que les services apparaissent dans [Eureka](http://localhost:8762). Dans `frontend`, exécuter `npm ci` puis `npm start`. Ouvrir [l'application Angular](http://localhost:4201).

## Vérifier

| Service | Route statique | Route dynamique |
|---|---|---|
| Clients | `/customers` | `/customer-service/customers` |
| Produits | `/products` | `/inventory-service/products` |
| Factures | `/invoices` | `/billing-service/invoices` |

Toutes les routes ci-dessus passent par `http://localhost:9998`. Spring Data REST expose le CRUD des clients et des produits. Le service de facturation expose `GET /invoices`, `GET /invoices/{id}` et `POST /invoices`. Les prix unitaires et les totaux sont calculés en décimal, et la devise est lue dans la configuration centrale.

Dans Angular, sélectionner un client, deux produits et leurs quantités, puis créer la facture. La liste présente les lignes et le total. Le fichier `billing.http` fournit des requêtes pour vérifier la configuration, les deux types de routage et l'API de facturation.
