#!/bin/bash
set -e

# 1. Vérification / Récupération des infos AWS
ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text)
REGION="eu-west-3"

echo "Déploiement sur Kubernetes pour le compte AWS : $ACCOUNT_ID"

# 2. Création du Namespace
kubectl apply -f k8s/namespace.yaml

# 3. Création du Secret AWS
# Extraction des credentials (gestion de SSO / rôles temporaires)
CREDS=$(aws configure export-credentials 2>/dev/null || true)
if [ -n "$CREDS" ]; then
  AWS_KEY=$(echo "$CREDS" | python3 -c "import sys, json; print(json.load(sys.stdin)['AccessKeyId'])")
  AWS_SECRET=$(echo "$CREDS" | python3 -c "import sys, json; print(json.load(sys.stdin)['SecretAccessKey'])")
  AWS_TOKEN=$(echo "$CREDS" | python3 -c "import sys, json; print(json.load(sys.stdin).get('SessionToken', ''))")
else
  AWS_KEY=$(aws configure get aws_access_key_id)
  AWS_SECRET=$(aws configure get aws_secret_access_key)
  AWS_TOKEN=""
fi

echo "Création du secret utopios-aws-credentials..."
kubectl delete secret utopios-aws-credentials -n utopios --ignore-not-found
if [ -n "$AWS_TOKEN" ]; then
  kubectl create secret generic utopios-aws-credentials -n utopios \
    --from-literal=AWS_ACCESS_KEY_ID="$AWS_KEY" \
    --from-literal=AWS_SECRET_ACCESS_KEY="$AWS_SECRET" \
    --from-literal=AWS_SESSION_TOKEN="$AWS_TOKEN"
else
  kubectl create secret generic utopios-aws-credentials -n utopios \
    --from-literal=AWS_ACCESS_KEY_ID="$AWS_KEY" \
    --from-literal=AWS_SECRET_ACCESS_KEY="$AWS_SECRET"
fi

# 4. Génération dynamique du ConfigMap
echo "Génération et application du ConfigMap..."
sed -e "s/AWS_ACCOUNT_ID/$ACCOUNT_ID/g" k8s/configmap.yaml | kubectl apply -n utopios -f -

# 5. Déploiement des microservices et du cronjob
echo "Application des manifestes applicatifs..."
kubectl apply -n utopios -f k8s/event-service.yaml
kubectl apply -n utopios -f k8s/ticket-service.yaml
kubectl apply -n utopios -f k8s/booking-service.yaml
kubectl apply -n utopios -f k8s/report-cronjob.yaml

echo "Déploiement initié avec succès !"
