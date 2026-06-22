#!/bin/bash

# Récupération de l'ID du compte AWS pour l'unicité des buckets
ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text)
REGION="eu-west-3"

echo "Utilisation du compte AWS : $ACCOUNT_ID dans la région $REGION"

# 1. Création des tables DynamoDB
echo "Création de la table DynamoDB : utopios-events..."
aws dynamodb create-table \
    --table-name utopios-events \
    --attribute-definitions AttributeName=id,AttributeType=S \
    --key-schema AttributeName=id,KeyType=HASH \
    --billing-mode PAY_PER_REQUEST \
    --region $REGION

echo "Création de la table DynamoDB : utopios-bookings..."
aws dynamodb create-table \
    --table-name utopios-bookings \
    --attribute-definitions AttributeName=id,AttributeType=S AttributeName=customerName,AttributeType=S \
    --key-schema AttributeName=id,KeyType=HASH \
    --global-secondary-indexes \
        "[{\"IndexName\": \"customer-index\",\"KeySchema\":[{\"AttributeName\":\"customerName\",\"KeyType\":\"HASH\"}],\"Projection\":{\"ProjectionType\":\"ALL\"}}]" \
    --billing-mode PAY_PER_REQUEST \
    --region $REGION

# 2. Création des buckets S3
BUCKET_TICKETS="utopios-tickets-$ACCOUNT_ID"
BUCKET_REPORTS="utopios-reports-$ACCOUNT_ID"

for BUCKET in $BUCKET_TICKETS $BUCKET_REPORTS; do
    echo "Création du bucket S3 : $BUCKET..."
    aws s3api create-bucket \
        --bucket $BUCKET \
        --region $REGION \
        --create-bucket-configuration LocationConstraint=$REGION

    echo "Activation du chiffrement SSE-S3 pour $BUCKET..."
    aws s3api put-bucket-encryption \
        --bucket $BUCKET \
        --server-side-encryption-configuration '{"Rules": [{"ApplyServerSideEncryptionByDefault": {"SSEAlgorithm": "AES256"}}]}'

    echo "Blocage de l'accès public pour $BUCKET..."
    aws s3api put-public-access-block \
        --bucket $BUCKET \
        --public-access-block-configuration "BlockPublicAcls=true,IgnorePublicAcls=true,BlockPublicPolicy=true,RestrictPublicBuckets=true"
done

echo "Infrastructure AWS prête !"
