# Docker Production Deployment Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add a reproducible, single-server Docker Compose production deployment for the Vue frontend, Spring Boot API, MySQL, Redis, and Nginx.

**Architecture:** A multi-stage frontend image builds Vue and serves it with Nginx, which also proxies `/api` to a multi-stage Spring Boot image. MySQL and Redis stay on an internal Compose network with named volumes; runtime secrets are injected from an ignored `.env` file.

**Tech Stack:** Docker Compose, Docker multi-stage builds, Nginx, Node.js 20, Java 17, Spring Boot, MySQL 8, Redis 7, PowerShell validation.

---

## File map

- `compose.yaml`: production service topology, health checks, volumes, networks, and required environment variables.
- `.env.example`: safe operator-facing environment variable template.
- `.dockerignore`: keeps repository-only and generated content out of build contexts.
- `.gitignore`: prevents real deployment secrets and SQL backups from being committed.
- `frontend/Dockerfile`: Vue production build and Nginx runtime image.
- `frontend/nginx.conf`: SPA fallback, API proxy, upload limit, timeouts, and security headers.
- `backend/Dockerfile`: Maven Wrapper build and non-root JRE runtime.
- `backend/src/main/resources/application.properties`: environment-overridable Redis and production integration properties.
- `deploy/tests/validate-deployment.ps1`: fast static regression checks for deployment contracts.
- `docs/DEPLOYMENT.md`: complete Ubuntu deployment, migration, update, backup, restore, HTTPS, and troubleshooting guide.

### Task 1: Add failing deployment contract tests

**Files:**
- Create: `deploy/tests/validate-deployment.ps1`

- [ ] **Step 1: Write the deployment contract validator**

Create a PowerShell script that:

```powershell
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
$failures = [System.Collections.Generic.List[string]]::new()

function Assert-FileContains {
    param([string]$Path, [string]$Pattern, [string]$Message)
    $fullPath = Join-Path $root $Path
    if (-not (Test-Path -LiteralPath $fullPath)) {
        $failures.Add("Missing file: $Path")
        return
    }
    if (-not (Select-String -LiteralPath $fullPath -Pattern $Pattern -Quiet)) {
        $failures.Add($Message)
    }
}

Assert-FileContains 'compose.yaml' 'services:' 'Compose services are missing'
Assert-FileContains 'compose.yaml' 'internal:\s*true' 'Private backend network is missing'
Assert-FileContains 'compose.yaml' 'MYSQL_PASSWORD:\s*\$\{MYSQL_PASSWORD:\?' 'MySQL password must be required'
Assert-FileContains 'compose.yaml' 'JWT_SECRET:\s*\$\{JWT_SECRET:\?' 'JWT secret must be required'
Assert-FileContains 'frontend/nginx.conf' 'try_files \$uri \$uri/ /index.html;' 'SPA fallback is missing'
Assert-FileContains 'frontend/nginx.conf' 'proxy_pass http://backend:8080;' 'API proxy is missing'
Assert-FileContains 'frontend/nginx.conf' 'client_max_body_size 50m;' 'Upload limit is missing'
Assert-FileContains 'backend/src/main/resources/application.properties' 'spring.data.redis.host=\$\{REDIS_HOST:localhost\}' 'Redis host is not configurable'
Assert-FileContains '.gitignore' '^\.env$' 'Real deployment environment file is not ignored'
Assert-FileContains '.gitignore' '^backups/' 'Database backup directory is not ignored'
Assert-FileContains 'docs/DEPLOYMENT.md' 'docker compose down -v' 'Destructive volume warning is missing'

if ($failures.Count -gt 0) {
    throw ($failures -join [Environment]::NewLine)
}

Write-Output 'Deployment contract validation passed.'
```

- [ ] **Step 2: Run the validator and confirm RED**

Run:

```powershell
powershell -ExecutionPolicy Bypass -File deploy/tests/validate-deployment.ps1
```

Expected: non-zero exit whose collected failures include `Missing file: compose.yaml`.

- [ ] **Step 3: Commit the failing contract test**

```powershell
git add deploy/tests/validate-deployment.ps1
git commit -m "test: define production deployment contracts"
```

### Task 2: Add environment-safe backend configuration

**Files:**
- Modify: `backend/src/main/resources/application.properties`
- Modify: `backend/src/test/java/com/guangxi/guangxitravel/config/SecurityConfigTest.java`
- Test: `deploy/tests/validate-deployment.ps1`

- [ ] **Step 1: Extend the validator with backend runtime checks**

Add assertions for:

```powershell
Assert-FileContains 'backend/src/main/resources/application.properties' 'spring.data.redis.port=\$\{REDIS_PORT:6379\}' 'Redis port is not configurable'
Assert-FileContains 'backend/src/main/resources/application.properties' 'aliyun.vision.region=\$\{ALIYUN_VISION_REGION:cn-shanghai\}' 'Vision region is not configurable'
Assert-FileContains 'backend/src/main/resources/application.properties' 'app.cors.allowed-origins=\$\{CORS_ALLOWED_ORIGINS:http://localhost:5173\}' 'CORS origins are not configurable'
```

- [ ] **Step 2: Run the validator and confirm RED**

Run the validator. Expected: collected failures include `Redis port is not configurable`.

- [ ] **Step 3: Make runtime properties environment-overridable**

Change the relevant properties to:

```properties
spring.data.redis.host=${REDIS_HOST:localhost}
spring.data.redis.port=${REDIS_PORT:6379}
aliyun.vision.region=${ALIYUN_VISION_REGION:cn-shanghai}
app.cors.allowed-origins=${CORS_ALLOWED_ORIGINS:http://localhost:5173}
```

Update `CorsConfig` to inject `app.cors.allowed-origins`, split the comma-separated value, and pass it to `allowedOrigins(...)`, retaining the existing methods, headers, credentials, and max-age behavior.

- [ ] **Step 4: Add a focused CORS configuration test**

Extend `backend/src/test/java/com/guangxi/guangxitravel/config/SecurityConfigTest.java`. Add this value to its existing `@TestPropertySource`:

```java
"app.cors.allowed-origins=https://travel.example.com"
```

Add two tests using `MockMvcRequestBuilders.options`: one performs `OPTIONS /api/test` with origin `https://travel.example.com` and asserts `Access-Control-Allow-Origin` equals that origin; the other uses `https://untrusted.example.com` and asserts the header is absent.

- [ ] **Step 5: Run backend tests**

Run:

```powershell
cd backend
.\mvnw.cmd test
```

Expected: exit code 0 and all tests pass.

- [ ] **Step 6: Commit backend production configuration**

```powershell
git add backend/src/main/resources/application.properties backend/src/main/java/com/guangxi/guangxitravel/config/CorsConfig.java backend/src/test/java/com/guangxi/guangxitravel/config/SecurityConfigTest.java deploy/tests/validate-deployment.ps1
git commit -m "feat: make backend production settings configurable"
```

### Task 3: Add production container images

**Files:**
- Create: `.dockerignore`
- Create: `frontend/Dockerfile`
- Create: `frontend/nginx.conf`
- Create: `backend/Dockerfile`
- Test: `deploy/tests/validate-deployment.ps1`

- [ ] **Step 1: Extend contract tests for container hardening**

Add checks that frontend and backend Dockerfiles use multi-stage builds, the backend runtime contains `USER app`, and Nginx includes SPA fallback, proxy headers, health endpoint, security headers, 50 MB upload limit, and 120-second proxy timeouts.

- [ ] **Step 2: Run the validator and confirm RED**

Expected: failure with `Missing file: frontend/Dockerfile`.

- [ ] **Step 3: Create the frontend multi-stage image**

Use `node:20-alpine` to run `npm ci` and `npm run build`, then copy `dist` and `nginx.conf` into `nginx:1.27-alpine`. Add:

```dockerfile
HEALTHCHECK --interval=30s --timeout=5s --start-period=10s --retries=3 \
  CMD wget -q -O /dev/null http://127.0.0.1/healthz || exit 1
```

- [ ] **Step 4: Create the Nginx site configuration**

Configure:

```nginx
server {
    listen 80;
    server_name _;
    root /usr/share/nginx/html;
    index index.html;
    client_max_body_size 50m;

    add_header X-Content-Type-Options "nosniff" always;
    add_header X-Frame-Options "SAMEORIGIN" always;
    add_header Referrer-Policy "strict-origin-when-cross-origin" always;

    location = /healthz {
        access_log off;
        return 200 "ok\n";
        add_header Content-Type text/plain;
    }

    location /api/ {
        proxy_pass http://backend:8080;
        proxy_http_version 1.1;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_connect_timeout 10s;
        proxy_send_timeout 120s;
        proxy_read_timeout 120s;
    }

    location / {
        try_files $uri $uri/ /index.html;
    }
}
```

- [ ] **Step 5: Create the backend multi-stage image**

Use `eclipse-temurin:17-jdk-alpine` for the Maven Wrapper build and `eclipse-temurin:17-jre-alpine` for runtime. Create an unprivileged `app` user, copy the packaged JAR to `/app/app.jar`, expose 8080, and execute:

```dockerfile
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
```

- [ ] **Step 6: Create the repository Docker ignore file**

Exclude `.git`, IDE folders, all `node_modules`, `dist`, `target`, logs, `.env`, backups, screenshots, and test assets while preserving Maven Wrapper files and source code.

- [ ] **Step 7: Run contract tests**

Run the validator. Expected: it advances past all image and Nginx checks; it may still fail because `compose.yaml` is absent.

- [ ] **Step 8: Build both images directly**

Run:

```powershell
docker build -f frontend/Dockerfile -t guangxi-travel-frontend:test .
docker build -f backend/Dockerfile -t guangxi-travel-backend:test .
```

Expected: both commands exit 0.

- [ ] **Step 9: Commit container images**

```powershell
git add .dockerignore frontend/Dockerfile frontend/nginx.conf backend/Dockerfile deploy/tests/validate-deployment.ps1
git commit -m "feat: add production application images"
```

### Task 4: Add Compose orchestration and secret template

**Files:**
- Create: `compose.yaml`
- Create: `.env.example`
- Modify: `.gitignore`
- Test: `deploy/tests/validate-deployment.ps1`

- [ ] **Step 1: Extend contract tests for service topology**

Assert the Compose file defines `frontend`, `backend`, `mysql`, and `redis`; only frontend publishes a port; backend depends on healthy MySQL and Redis; MySQL and Redis have health checks and named volumes; Redis enables AOF; the `data` network is internal; and required passwords/JWT values use `${NAME:?message}`.

- [ ] **Step 2: Run the validator and confirm RED**

Expected: failure with `Missing file: compose.yaml`.

- [ ] **Step 3: Add Compose services**

Create:

```yaml
name: guangxi-travel

services:
  frontend:
    build:
      context: .
      dockerfile: frontend/Dockerfile
    ports:
      - "${HTTP_PORT:-80}:80"
    depends_on:
      backend:
        condition: service_healthy
    restart: unless-stopped
    networks: [web]

  backend:
    build:
      context: .
      dockerfile: backend/Dockerfile
    environment:
      DB_URL: "jdbc:mysql://mysql:3306/${MYSQL_DATABASE:-guangxi_travel}?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true"
      DB_USERNAME: "${MYSQL_USER:-guangxi}"
      DB_PASSWORD: "${MYSQL_PASSWORD:?Set MYSQL_PASSWORD in .env}"
      REDIS_HOST: redis
      REDIS_PORT: 6379
      JWT_SECRET: "${JWT_SECRET:?Set JWT_SECRET in .env}"
      CORS_ALLOWED_ORIGINS: "${CORS_ALLOWED_ORIGINS:-http://localhost}"
      AMAP_API_KEY: "${AMAP_API_KEY:-}"
      QWEATHER_API_KEY: "${QWEATHER_API_KEY:-}"
      DASHSCOPE_API_KEY: "${DASHSCOPE_API_KEY:-}"
      ALIYUN_OSS_ENDPOINT: "${ALIYUN_OSS_ENDPOINT:-oss-cn-beijing.aliyuncs.com}"
      ALIYUN_OSS_ACCESS_KEY_ID: "${ALIYUN_OSS_ACCESS_KEY_ID:-}"
      ALIYUN_OSS_ACCESS_KEY_SECRET: "${ALIYUN_OSS_ACCESS_KEY_SECRET:-}"
      ALIYUN_OSS_BUCKET_NAME: "${ALIYUN_OSS_BUCKET_NAME:-}"
      ALIYUN_OSS_DOMAIN: "${ALIYUN_OSS_DOMAIN:-}"
      ALIYUN_VISION_REGION: "${ALIYUN_VISION_REGION:-cn-shanghai}"
    depends_on:
      mysql:
        condition: service_healthy
      redis:
        condition: service_healthy
    healthcheck:
      test: ["CMD-SHELL", "wget -q -O /dev/null http://127.0.0.1:8080/actuator/health || exit 1"]
      interval: 15s
      timeout: 5s
      start_period: 60s
      retries: 5
    restart: unless-stopped
    networks: [web, data]

  mysql:
    image: mysql:8.4
    environment:
      MYSQL_ROOT_PASSWORD: "${MYSQL_ROOT_PASSWORD:?Set MYSQL_ROOT_PASSWORD in .env}"
      MYSQL_DATABASE: "${MYSQL_DATABASE:-guangxi_travel}"
      MYSQL_USER: "${MYSQL_USER:-guangxi}"
      MYSQL_PASSWORD: "${MYSQL_PASSWORD:?Set MYSQL_PASSWORD in .env}"
      TZ: Asia/Shanghai
    command: ["--character-set-server=utf8mb4", "--collation-server=utf8mb4_unicode_ci"]
    volumes:
      - mysql_data:/var/lib/mysql
    healthcheck:
      test: ["CMD-SHELL", "mysqladmin ping -h 127.0.0.1 -uroot -p$$MYSQL_ROOT_PASSWORD --silent"]
      interval: 10s
      timeout: 5s
      start_period: 30s
      retries: 10
    restart: unless-stopped
    networks: [data]

  redis:
    image: redis:7.4-alpine
    command: ["redis-server", "--appendonly", "yes"]
    volumes:
      - redis_data:/data
    healthcheck:
      test: ["CMD", "redis-cli", "ping"]
      interval: 10s
      timeout: 5s
      retries: 5
    restart: unless-stopped
    networks: [data]

volumes:
  mysql_data:
  redis_data:

networks:
  web:
  data:
    internal: true
```

Ensure the backend image contains a health-check client; use `wget` supplied by Alpine or install it explicitly if the selected base lacks it.

- [ ] **Step 4: Add the safe environment template**

Document every Compose variable. Use visible replacement markers such as `replace-with-a-long-random-value`, never real credentials. Explain generating a JWT secret with:

```bash
openssl rand -base64 48
```

- [ ] **Step 5: Ignore secrets and backups**

Append:

```gitignore
.env
backups/
*.sql.gz
```

- [ ] **Step 6: Run static and Compose validation**

Create a temporary test `.env` in the command environment without writing secrets to Git, then run:

```powershell
$env:MYSQL_ROOT_PASSWORD='test-root-password'
$env:MYSQL_PASSWORD='test-app-password'
$env:JWT_SECRET='test-only-secret-at-least-thirty-two-characters'
docker compose config --quiet
powershell -ExecutionPolicy Bypass -File deploy/tests/validate-deployment.ps1
```

Expected: both commands exit 0.

- [ ] **Step 7: Commit orchestration**

```powershell
git add compose.yaml .env.example .gitignore deploy/tests/validate-deployment.ps1
git commit -m "feat: orchestrate production services with compose"
```

### Task 5: Add operator deployment documentation

**Files:**
- Create: `docs/DEPLOYMENT.md`
- Modify: `README.md`
- Test: `deploy/tests/validate-deployment.ps1`

- [ ] **Step 1: Extend documentation contract tests**

Assert the guide contains exact commands for Ubuntu Docker installation verification, `.env` creation, local `mysqldump`, secure upload, staged MySQL/Redis startup, SQL import, full startup, health/log inspection, update, backup, restore, HTTPS guidance, firewall ports, and a prominent warning that `docker compose down -v` deletes persistent data.

- [ ] **Step 2: Run the validator and confirm RED**

Expected: failure with `Missing file: docs/DEPLOYMENT.md`.

- [ ] **Step 3: Write the first-deployment guide**

Include exact Linux commands:

```bash
cp .env.example .env
chmod 600 .env
docker compose up -d mysql redis
docker compose exec -T mysql mysql -uroot -p"$MYSQL_ROOT_PASSWORD" "$MYSQL_DATABASE" < backups/guangxi_travel.sql
docker compose up -d --build
docker compose ps
docker compose logs --tail=200 backend
curl -fsS http://127.0.0.1/healthz
curl -fsS http://127.0.0.1/api/test
```

Because Compose does not automatically export `.env` values into the shell, show a safe alternative for import:

```bash
docker compose exec -T mysql sh -c 'exec mysql -uroot -p"$MYSQL_ROOT_PASSWORD" "$MYSQL_DATABASE"' < backups/guangxi_travel.sql
```

Use that alternative as the canonical import command.

- [ ] **Step 4: Document export, backup, and restore**

Local Windows export:

```powershell
mysqldump -u root -p --single-transaction --routines --triggers --events --default-character-set=utf8mb4 guangxi_travel > guangxi_travel.sql
```

Production compressed backup:

```bash
mkdir -p backups
chmod 700 backups
docker compose exec -T mysql sh -c 'exec mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" --single-transaction --routines --triggers --events "$MYSQL_DATABASE"' | gzip > "backups/guangxi_travel-$(date +%F-%H%M%S).sql.gz"
```

Restore:

```bash
gunzip -c backups/FILE.sql.gz | docker compose exec -T mysql sh -c 'exec mysql -uroot -p"$MYSQL_ROOT_PASSWORD" "$MYSQL_DATABASE"'
```

- [ ] **Step 5: Add HTTPS and security instructions**

Document two supported options: a host-level reverse proxy/Certbot terminating TLS before the Compose HTTP port, or a cloud load balancer/CDN terminating TLS. Require opening only 22, 80, and 443; prohibit publishing 3306, 6379, or 8080.

- [ ] **Step 6: Link deployment docs from the root README**

Add a short “Production deployment” section linking to `docs/DEPLOYMENT.md`.

- [ ] **Step 7: Run documentation contract tests**

Run the validator. Expected: `Deployment contract validation passed.`

- [ ] **Step 8: Commit deployment documentation**

```powershell
git add docs/DEPLOYMENT.md README.md deploy/tests/validate-deployment.ps1
git commit -m "docs: add production deployment runbook"
```

### Task 6: Complete end-to-end verification

**Files:**
- Modify only if verification reveals a defect in files from Tasks 1–5.

- [ ] **Step 1: Run backend tests and package**

```powershell
cd backend
.\mvnw.cmd clean test package
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 2: Run frontend production build**

```powershell
cd frontend
npm ci
npm run build
```

Expected: Vite exits 0 and writes `frontend/dist`.

- [ ] **Step 3: Run deployment contract and Compose parsing**

```powershell
$env:MYSQL_ROOT_PASSWORD='test-root-password'
$env:MYSQL_PASSWORD='test-app-password'
$env:JWT_SECRET='test-only-secret-at-least-thirty-two-characters'
powershell -ExecutionPolicy Bypass -File deploy/tests/validate-deployment.ps1
docker compose config --quiet
```

Expected: validator success and Compose exit code 0.

- [ ] **Step 4: Build all Compose images**

```powershell
docker compose build
```

Expected: frontend and backend images build successfully.

- [ ] **Step 5: Start an isolated smoke environment**

Only if Docker is available and local ports permit:

```powershell
$env:HTTP_PORT='18080'
docker compose -p guangxi-travel-smoke up -d
docker compose -p guangxi-travel-smoke ps
```

Wait until services are healthy, then run:

```powershell
Invoke-WebRequest http://127.0.0.1:18080/healthz -UseBasicParsing
Invoke-WebRequest http://127.0.0.1:18080/actuator/health -UseBasicParsing
```

The second request should be made through the public `/api` contract only if a matching API route exists; otherwise inspect backend health inside the container:

```powershell
docker compose -p guangxi-travel-smoke exec -T backend wget -q -O - http://127.0.0.1:8080/actuator/health
```

- [ ] **Step 6: Verify persistence**

Insert a disposable row only into a purpose-built temporary smoke database, restart the stack without `-v`, and confirm the row remains. Do not alter the developer’s existing `guangxi_travel` database.

- [ ] **Step 7: Clean up smoke containers without deleting user data**

```powershell
docker compose -p guangxi-travel-smoke down
```

Do not pass `-v` unless the smoke project uses uniquely named disposable volumes and their resolved names have been verified.

- [ ] **Step 8: Inspect final changes**

```powershell
git diff --check
git status --short
git log --oneline -8
```

Expected: no whitespace errors, only intended files changed, and task commits are present.
