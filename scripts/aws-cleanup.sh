#!/bin/bash

ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text)
REGION="eu-west-3"

echo "Suppression de l'infrastructure pour le compte : $ACCOUNT_ID"

# 1. Suppression des tables DynamoDB
echo "Suppression des tables DynamoDB..."
aws dynamodb delete-table --table-name utopios-events --region $REGION
aws dynamodb delete-table --table-name utopios-bookings --region $REGION

# 2. Suppression des buckets S3 (vidage obligatoire avant suppression)
BUCKET_TICKETS="utopios-tickets-$ACCOUNT_ID"
BUCKET_REPORTS="utopios-reports-$ACCOUNT_ID"

for BUCKET in $BUCKET_TICKETS $BUCKET_REPORTS; do
    echo "Vidage et suppression du bucket S3 : $BUCKET..."
    aws s3 rm "s3://$BUCKET" --recursive
    aws s3api delete-bucket --bucket $BUCKET --region $REGION
done

echo "Infrastructure AWS supprimée !"
