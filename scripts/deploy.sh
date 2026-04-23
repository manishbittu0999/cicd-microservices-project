#!/bin/bash
set -e

ENVIRONMENT=$1
IMAGE_TAG=$2

if [ -z "$ENVIRONMENT" ] || [ -z "$IMAGE_TAG" ]; then
  echo "Usage: ./deploy.sh <environment> <image_tag>"
  echo "Example: ./deploy.sh staging abc1234-42"
  exit 1
fi

DOCKER_IMAGE_PREFIX=${DOCKER_IMAGE_PREFIX:-"yourdockerhub"}
NAMESPACE="microservices"

echo "=========================================="
echo " Deploying to: $ENVIRONMENT"
echo " Image Tag:    $IMAGE_TAG"
echo "=========================================="

# Create namespace if not exists
kubectl apply -f kubernetes/configmaps/configmaps.yaml

# Update image tags in deployments
SERVICES=("user-service" "product-service" "order-service")

for SVC in "${SERVICES[@]}"; do
  echo ">>> Deploying $SVC:$IMAGE_TAG to $ENVIRONMENT..."
  kubectl set image deployment/$SVC \
    $SVC=${DOCKER_IMAGE_PREFIX}/${SVC}:${IMAGE_TAG} \
    -n $NAMESPACE

  echo ">>> Waiting for $SVC rollout..."
  kubectl rollout status deployment/$SVC -n $NAMESPACE --timeout=120s

  echo ">>> $SVC deployed successfully."
done

# Apply HPA
kubectl apply -f kubernetes/deployments/hpa.yaml

echo ""
echo "=========================================="
echo " All services deployed to $ENVIRONMENT!"
echo "=========================================="
kubectl get pods -n $NAMESPACE
