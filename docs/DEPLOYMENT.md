# Deployment Guide

Production deployment instructions for the 3 Apps platform.

## Deployment Options

| Platform | Use Case | Complexity |
|----------|----------|------------|
| Docker Compose | Development, Small scale | Low |
| Kubernetes | Production, Auto-scaling | High |
| Cloud VMs | Simple production | Medium |

---

## Docker Compose Deployment

### Prerequisites

- Docker 24+
- Docker Compose v2
- 4GB RAM minimum
- 20GB disk space

### Quick Start

```bash
# Clone repository
git clone https://github.com/yourusername/3apps.git
cd 3apps

# Configure environment
cp .env.example .env
nano .env  # Edit with your API keys

# Start all services
docker-compose up -d

# Verify
curl http://localhost:8080/api/health
```

### docker-compose.yml

```yaml
version: '3.8'

services:
  backend:
    build: ./backend
    ports:
      - "8080:8080"
    environment:
      - DATABASE_URL=jdbc:postgresql://postgres:5432/threeapps
      - DATABASE_USER=threeapps
      - DATABASE_PASSWORD=${DATABASE_PASSWORD}
      - REDIS_URL=redis://redis:6379
      - PERPLEXITY_API_KEY=${PERPLEXITY_API_KEY}
      - GEMINI_API_KEY=${GEMINI_API_KEY}
      - GOOGLE_PLACES_API_KEY=${GOOGLE_PLACES_API_KEY}
    depends_on:
      - postgres
      - redis
    restart: unless-stopped

  postgres:
    image: postgres:15-alpine
    environment:
      - POSTGRES_DB=threeapps
      - POSTGRES_USER=threeapps
      - POSTGRES_PASSWORD=${DATABASE_PASSWORD}
    volumes:
      - postgres_data:/var/lib/postgresql/data
    restart: unless-stopped

  redis:
    image: redis:7-alpine
    volumes:
      - redis_data:/data
    restart: unless-stopped

volumes:
  postgres_data:
  redis_data:
```

---

## Cloud Deployment

### AWS

#### Architecture

```
┌─────────────────────────────────────────────────────────┐
│                        AWS Cloud                         │
├─────────────────────────────────────────────────────────┤
│                                                          │
│  ┌─────────────┐     ┌─────────────────────────────┐   │
│  │ CloudFront  │────▶│    Application Load Balancer │   │
│  │   (CDN)     │     └──────────────┬──────────────┘   │
│  └─────────────┘                    │                   │
│                          ┌──────────┴──────────┐        │
│                          ▼                     ▼        │
│                    ┌──────────┐          ┌──────────┐   │
│                    │   ECS    │          │   ECS    │   │
│                    │ Task 1   │          │ Task 2   │   │
│                    └────┬─────┘          └────┬─────┘   │
│                         │                     │         │
│                         └──────────┬──────────┘         │
│                                    │                    │
│                    ┌───────────────┼───────────────┐    │
│                    ▼               ▼               ▼    │
│              ┌──────────┐   ┌──────────┐   ┌──────────┐ │
│              │   RDS    │   │ElastiCache│  │    S3    │ │
│              │PostgreSQL│   │  Redis   │   │ (Static) │ │
│              └──────────┘   └──────────┘   └──────────┘ │
│                                                          │
└─────────────────────────────────────────────────────────┘
```

#### Terraform Configuration

```hcl
# main.tf
provider "aws" {
  region = "eu-central-1"  # Frankfurt
}

module "vpc" {
  source = "terraform-aws-modules/vpc/aws"
  
  name = "threeapps-vpc"
  cidr = "10.0.0.0/16"
  
  azs             = ["eu-central-1a", "eu-central-1b"]
  private_subnets = ["10.0.1.0/24", "10.0.2.0/24"]
  public_subnets  = ["10.0.101.0/24", "10.0.102.0/24"]
  
  enable_nat_gateway = true
}

resource "aws_ecs_cluster" "main" {
  name = "threeapps-cluster"
}

resource "aws_ecs_service" "backend" {
  name            = "backend"
  cluster         = aws_ecs_cluster.main.id
  task_definition = aws_ecs_task_definition.backend.arn
  desired_count   = 2
  
  load_balancer {
    target_group_arn = aws_lb_target_group.backend.arn
    container_name   = "backend"
    container_port   = 8080
  }
}
```

### Google Cloud Platform

```bash
# Build container
gcloud builds submit --tag gcr.io/PROJECT_ID/threeapps-backend

# Deploy to Cloud Run
gcloud run deploy threeapps-backend \
  --image gcr.io/PROJECT_ID/threeapps-backend \
  --platform managed \
  --region europe-west1 \
  --allow-unauthenticated \
  --set-env-vars="PERPLEXITY_API_KEY=xxx,GEMINI_API_KEY=xxx"
```

### Azure

```bash
# Create resource group
az group create --name threeapps-rg --location westeurope

# Create container registry
az acr create --name threeappsregistry --resource-group threeapps-rg --sku Basic

# Deploy to Container Apps
az containerapp create \
  --name threeapps-backend \
  --resource-group threeapps-rg \
  --image threeappsregistry.azurecr.io/backend:latest \
  --target-port 8080 \
  --ingress external
```

---

## Kubernetes Deployment

### Kubernetes Manifests

```yaml
# deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: threeapps-backend
spec:
  replicas: 3
  selector:
    matchLabels:
      app: backend
  template:
    metadata:
      labels:
        app: backend
    spec:
      containers:
      - name: backend
        image: threeapps/backend:latest
        ports:
        - containerPort: 8080
        env:
        - name: DATABASE_URL
          valueFrom:
            secretKeyRef:
              name: threeapps-secrets
              key: database-url
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /api/health
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /api/health
            port: 8080
          initialDelaySeconds: 5
          periodSeconds: 5
---
# service.yaml
apiVersion: v1
kind: Service
metadata:
  name: backend-service
spec:
  selector:
    app: backend
  ports:
  - port: 80
    targetPort: 8080
  type: ClusterIP
---
# ingress.yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: threeapps-ingress
  annotations:
    kubernetes.io/ingress.class: nginx
    cert-manager.io/cluster-issuer: letsencrypt-prod
spec:
  tls:
  - hosts:
    - api.threeapps.com
    secretName: threeapps-tls
  rules:
  - host: api.threeapps.com
    http:
      paths:
      - path: /
        pathType: Prefix
        backend:
          service:
            name: backend-service
            port:
              number: 80
```

### Helm Chart

```yaml
# Chart.yaml
apiVersion: v2
name: threeapps
version: 1.0.0

# values.yaml
replicaCount: 3

image:
  repository: threeapps/backend
  tag: latest

resources:
  requests:
    memory: 512Mi
    cpu: 250m
  limits:
    memory: 1Gi
    cpu: 500m

postgresql:
  enabled: true
  auth:
    database: threeapps

redis:
  enabled: true
```

```bash
# Install
helm install threeapps ./helm/threeapps -f values-prod.yaml
```

---

## SSL/TLS Configuration

### Let's Encrypt with Certbot

```bash
# Install certbot
apt install certbot python3-certbot-nginx

# Get certificate
certbot --nginx -d api.threeapps.com

# Auto-renewal (cron)
0 12 * * * /usr/bin/certbot renew --quiet
```

### Nginx Configuration

```nginx
server {
    listen 443 ssl http2;
    server_name api.threeapps.com;

    ssl_certificate /etc/letsencrypt/live/api.threeapps.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/api.threeapps.com/privkey.pem;

    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers ECDHE-ECDSA-AES128-GCM-SHA256:ECDHE-RSA-AES128-GCM-SHA256;
    ssl_prefer_server_ciphers off;

    location / {
        proxy_pass http://localhost:8080;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection 'upgrade';
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_cache_bypass $http_upgrade;
    }
}

server {
    listen 80;
    server_name api.threeapps.com;
    return 301 https://$server_name$request_uri;
}
```

---

## Database Migrations

### Initial Setup

```bash
# Connect to PostgreSQL
docker exec -it threeapps-postgres psql -U threeapps

# Create tables (handled by Exposed on startup)
# Verify:
\dt
```

### Backup Strategy

```bash
# Daily backup script
#!/bin/bash
DATE=$(date +%Y%m%d)
BACKUP_DIR=/backups

pg_dump -h localhost -U threeapps threeapps | gzip > $BACKUP_DIR/threeapps_$DATE.sql.gz

# Retain 30 days
find $BACKUP_DIR -name "*.sql.gz" -mtime +30 -delete

# Upload to S3
aws s3 cp $BACKUP_DIR/threeapps_$DATE.sql.gz s3://threeapps-backups/
```

### Restore

```bash
gunzip -c backup.sql.gz | psql -h localhost -U threeapps threeapps
```

---

## Monitoring Setup

### Prometheus + Grafana

```yaml
# prometheus.yml
global:
  scrape_interval: 15s

scrape_configs:
  - job_name: 'threeapps-backend'
    static_configs:
      - targets: ['backend:8080']
    metrics_path: '/metrics'
```

### Health Checks

```bash
# Uptime monitoring script
#!/bin/bash
HEALTH_URL="https://api.threeapps.com/api/health"
SLACK_WEBHOOK="https://hooks.slack.com/services/xxx"

response=$(curl -s -o /dev/null -w "%{http_code}" $HEALTH_URL)

if [ $response -ne 200 ]; then
    curl -X POST -H 'Content-type: application/json' \
        --data '{"text":"🚨 3Apps Backend is DOWN! HTTP '$response'"}' \
        $SLACK_WEBHOOK
fi
```

---

## App Distribution

### Android

```bash
# Build release APK
./gradlew :app-getmystuff:composeApp:assembleRelease

# Sign APK
jarsigner -verbose -sigalg SHA256withRSA -digestalg SHA-256 \
    -keystore release.keystore \
    app-release-unsigned.apk alias_name

# Align APK
zipalign -v 4 app-release-unsigned.apk app-release.apk

# Upload to Play Store
# Use Play Console or fastlane
```

### iOS

```bash
# Build archive
cd app-getmystuff/iosApp
xcodebuild -scheme "App" -archivePath build/App.xcarchive archive

# Export IPA
xcodebuild -exportArchive \
    -archivePath build/App.xcarchive \
    -exportOptionsPlist ExportOptions.plist \
    -exportPath build/

# Upload to App Store Connect
xcrun altool --upload-app -f build/App.ipa -u apple@example.com
```

### Desktop

```bash
# macOS DMG
./gradlew :app-getmystuff:composeApp:packageDmg

# Windows MSI
./gradlew :app-getmystuff:composeApp:packageMsi

# Linux DEB
./gradlew :app-getmystuff:composeApp:packageDeb
```

---

## Rollback Procedures

### Docker Compose

```bash
# Keep previous version tagged
docker tag threeapps/backend:latest threeapps/backend:previous

# Rollback
docker-compose stop backend
docker tag threeapps/backend:previous threeapps/backend:latest
docker-compose up -d backend
```

### Kubernetes

```bash
# View history
kubectl rollout history deployment/threeapps-backend

# Rollback to previous
kubectl rollout undo deployment/threeapps-backend

# Rollback to specific revision
kubectl rollout undo deployment/threeapps-backend --to-revision=2
```

---

## Security Checklist

- [ ] All API keys in environment variables (not code)
- [ ] HTTPS enforced with valid certificates
- [ ] Database passwords are strong (32+ chars)
- [ ] Rate limiting enabled
- [ ] CORS configured for allowed origins only
- [ ] SQL injection protected (using Exposed ORM)
- [ ] Input validation on all endpoints
- [ ] Logs don't contain sensitive data
- [ ] Regular security updates applied
- [ ] Backup encryption enabled
