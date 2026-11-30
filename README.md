# Gestion distribuée des commandes — Examen ENSET

Solution suivant les 11 points du sujet fourni. Java 21, Spring Boot 3.3.5, Spring Cloud 2023.0.3, Axon Framework 4.10.3, Axon Server 2024.1.0, MySQL 8.4, Kafka 3.8.1, React, Keycloak 26.0.7.

## Démarrage (Windows / PowerShell)

Prérequis : Docker Desktop en mode conteneurs Linux, Compose V2, Internet pour le premier build. Prévoir environ 12 Go de RAM disponibles pour Docker et suffisamment d'espace disque. Aucun code à modifier pour la démonstration locale.

Ouvrir PowerShell dans le dossier extrait `distributed-orders` :

```powershell
docker compose config
docker compose up --build -d
docker compose ps
docker compose logs -f gateway-service
```

Attendre que les applications soient disponibles et enregistrées dans Eureka. Ctrl+C quitte uniquement les logs. Ouvrir http://localhost:3000. Connexion : `demo` / `Demo123!`.

| Interface | URL |
|---|---|
| React | http://localhost:3000 |
| Gateway | http://localhost:8080 |
| Eureka | http://localhost:8761 |
| Axon Server | http://localhost:8024 |
| Config Server | http://localhost:8888/customer-command/default |
| Keycloak | http://localhost:8180 (admin / admin-dev) |

## Structure

- common : modèle métier, commandes et événements partagés.
- customer-command / customer-query : agrégat client et projection.
- inventory-command / inventory-query : agrégats catégorie, produit, gestion stock et projections.
- order-command / order-query : agrégat commande, lignes, cycle de vie, projection et publication Kafka.
- analytics-service : Kafka Streams, fenêtres fixes de 5 secondes, nombre et somme des commandes créées, API de lecture.
- gateway-service / discovery-service / config-service : routage HTTP par méthode, Eureka et configuration centralisée native.
- frontend : React, OIDC Authorization Code + PKCE, interface clients, catégories, produits, commandes, analytics.
- infra : initialisation MySQL, realm Keycloak. `docs` : diagrammes. `scripts` : test fonctionnel.

## Démonstration

1. Créer un client. Attendre qu'il apparaisse dans la liste.
2. Créer une catégorie, puis un produit associé (prix 100, quantité 20, DISPONIBLE).
3. Créer une commande de deux exemplaires, remise 10 %. Total attendu : 180.
4. Activer, passer en préparation, expédier, livrer. L'abandon est autorisé avant expédition.
5. Ouvrir Analytics : une nouvelle fenêtre de 5 secondes doit apparaître, avec nombre et total des commandes créées.
6. Vérifier les événements dans Axon Server et l'enregistrement des services dans Eureka.

Test automatique réel (après disponibilité des services) :

```powershell
python scripts/smoke_test.py
```

Test négatif 401, création et lecture des projections, mise à jour stock, transitions et fenêtre Kafka. Le test crée des données distinctes à chaque lancement. Les résultats ne sont pas préremplis.

## API (JWT obligatoire)

| Méthode | Route | Fonction |
|---|---|---|
| GET / POST | /api/customers | Lister / créer |
| GET / PUT | /api/customers/{id} | Lire / modifier |
| GET / POST | /api/categories | Lister / créer |
| GET / PUT | /api/categories/{id} | Lire / modifier |
| GET / POST | /api/products | Lister / créer |
| GET / PUT | /api/products/{id} | Lire / modifier |
| PATCH | /api/products/{id}/stock | Quantité et état |
| GET / POST | /api/orders | Lister / créer |
| GET | /api/orders/{id} | Lire |
| PATCH | /api/orders/{id}/status | Changer statut |
| GET | /api/analytics/windows | Fenêtres des dernières 24 h |

Les écritures renvoient 202 après traitement de la commande Axon ; la projection peut arriver légèrement plus tard. Les services vérifient l'existence des références auprès des Query. Le service Order n'effectue pas de réservation automatique de stock : l'énoncé ne demande pas de saga. Le prix unitaire est celui enregistré sur la ligne, la remise est un pourcentage. Les états et attributs métier restent ceux du sujet (identifiants Java sans accents). Le stockage Query utilise des snapshots JSON dans MySQL, par identifiant, avec tokens Axon persistants. Analytics compte les créations, pas les changements de statut ; fenêtres tumbling de 5 s, tolérance 30 s pour les événements tardifs, rétention 24 h et déduplication par identifiant de commande. Le déploiement est mono-instance, destiné à la démonstration.

## Arrêt

`docker compose down` conserve les volumes. `docker compose down -v` supprime toutes les données (destructif). Ne pas utiliser les identifiants de démonstration ni le mode Keycloak dev en production. Le client `orders-test` autorise le password grant uniquement pour le smoke test local. Les ports exposés sont liés à localhost ; le réseau interne est en clair pour cette démonstration.

## Validation

Les fichiers ont été générés et contrôlés statiquement. L'environnement de génération ne dispose pas de Maven, Docker ni d'accès aux dépôts Maven : le build et le test d'intégration doivent être lancés sur votre poste. Aucun résultat d'exécution ni capture réelle n'est revendiqué.

Références techniques : [Axon 4.10](https://docs.axoniq.io/axon-framework-reference/4.10/), [Spring Cloud 2023.0](https://github.com/spring-cloud/spring-cloud-release/wiki/Spring-Cloud-2023.0-Release-Notes), [Kafka 3.8 Docker](https://kafka.apache.org/38/getting-started/docker/).
