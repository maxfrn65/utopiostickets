# UtopiosTickets — TP Microservices Cloud & Kubernetes

Ce TP présente une architecture microservices résiliente et conteneurisée, déployée sur un cluster Kubernetes local (Kind) et intégrée avec les services managés d'Amazon Web Services (AWS S3 & DynamoDB).

---

## 🛠️ Prérequis

Avant de démarrer, assurez-vous d'avoir les outils suivants installés et configurés :
* **Java 21** & **Maven 3.x**
* **Docker**
* **Kind** (v0.24+)
* **kubectl**
* **AWS CLI v2** configuré avec des accès valides (`aws configure` avec région `eu-west-3`)

---

## 🚀 Guide de démarrage pas-à-pas

### Étape 1 : Préparation de l'infrastructure AWS
Créez les tables DynamoDB et les buckets S3 requis sur votre compte AWS :
```bash
chmod +x scripts/*.sh
./scripts/aws-setup.sh
```
*Note : Le script récupère dynamiquement votre ID de compte AWS pour nommer de façon unique les buckets S3 (`utopios-tickets-<ACCOUNT_ID>` et `utopios-reports-<ACCOUNT_ID>`).*

### Étape 2 : Création du cluster Kind
Instanciez un cluster Kubernetes local à 3 nœuds (1 control-plane, 2 workers) configuré avec des règles de redirection de ports :
```bash
kind create cluster --config kind/kind-config.yaml --name utopios
```

### Étape 3 : Compilation et conteneurisation applicative

1. **Compilation des packages Java** (à la racine) :
   ```bash
   (cd event-service && mvn clean package -DskipTests)
   (cd ticket-service && mvn clean package -DskipTests)
   (cd booking-service && mvn clean package -DskipTests)
   ```

2. **Construction des images Docker** :
   ```bash
   docker build -t utopios/event-service:1.0.0 ./event-service
   docker build -t utopios/ticket-service:1.0.0 ./ticket-service
   docker build -t utopios/booking-service:1.0.0 ./booking-service
   ```

3. **Injection des images dans le cluster Kind** :
   ```bash
   kind load docker-image utopios/event-service:1.0.0 --name utopios
   kind load docker-image utopios/ticket-service:1.0.0 --name utopios
   kind load docker-image utopios/booking-service:1.0.0 --name utopios
   ```

### Étape 4 : Déploiement sur le cluster
Déployez les configurations, secrets et applications en exécutant le script dédié :
```bash
./scripts/deploy.sh
```
Ce script :
1. Crée le namespace `utopios`.
2. Extrait vos credentials AWS locaux et crée le secret Kubernetes `utopios-aws-credentials`.
3. Génère et applique le ConfigMap `utopios-config` avec votre ID de compte AWS.
4. Applique les fichiers de déploiement et de services.

Vérifiez que tous les pods sont prêts :
```bash
kubectl get pods -n utopios -w
```

---

## 🎯 Déroulement de la Démonstration & API

Les services sont accessibles depuis votre poste hôte grâce aux mappings de ports de Kind :
* `event-service` : `http://localhost:8081`
* `ticket-service` : `http://localhost:8082`
* `booking-service` : `http://localhost:8083`

### 1. Créer un événement
```bash
curl -X POST http://localhost:8081/api/events \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Concert Utopios",
    "location": "Bercy, Paris",
    "date": "2026-07-15",
    "capacity": 100,
    "price": 45.00
  }'
```
*Récupérez l'ID de l'événement renvoyé dans la réponse (ex: `a5b7c8...`).*

### 2. Réaliser une réservation (Flux complet multi-services)
```bash
curl -X POST http://localhost:8083/api/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Alice",
    "eventId": "<ID_EVENEMENT_ICI>",
    "quantity": 2
  }'
```
*Le service réservation va interroger l'événement, bloquer 2 places, faire générer le billet sur S3, calculer le montant (90.00 EUR), stocker la réservation et renvoyer l'URL pré-signée S3 de téléchargement.*

### 3. Tester la limite des places (Conflit 409)
Tentez de réserver une quantité de places supérieure à celle disponible (ex: 150 places alors que la capacité est de 100) :
```bash
curl -X POST http://localhost:8083/api/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Bob",
    "eventId": "<ID_EVENEMENT_ICI>",
    "quantity": 150
  }'
```
*Vérifiez que vous obtenez un code HTTP `409 Conflict` avec le message d'erreur.*

### 4. Déclencher manuellement le Batch d'export
```bash
curl -X POST http://localhost:8083/api/bookings/export
```
*Le traitement interroge DynamoDB pour exporter toutes les réservations en JSON dans le bucket S3 des rapports. Vérifiez ensuite sur S3 l'apparition du fichier dans `bookings/YYYY-MM-DD/bookings-export.json`.*

### 5. Test de résilience
Simulez une panne en éteignant le service de billets :
```bash
kubectl scale deployment ticket-service -n utopios --replicas=0
```
Tentez à nouveau une réservation. Elle doit échouer proprement sans bloquer le thread grâce aux timeouts de 5 secondes configurés.

---

## 🧹 Nettoyage
Pour supprimer les ressources Kubernetes et AWS :
```bash
kind delete cluster --name utopios
./scripts/aws-cleanup.sh
```
