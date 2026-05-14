# 🍔 Franchise API

API reactiva para gestión de franquicias construida con **Spring Boot 3**, **WebFlux** y **MongoDB**.

## Stack Tecnológico

| Capa | Tecnología |
|------|-----------|
| Lenguaje | Java 21 |
| Framework | Spring Boot 3.3 + WebFlux (reactivo) |
| Persistencia | MongoDB (Docker) / AWS DocumentDB (nube) |
| Contenedores | Docker + Docker Compose |
| IaC | Terraform (AWS ECS Fargate + DocumentDB) |
| Build | Maven 3.9 + Makefile |

---

## Quickstart

```bash
# 1. Clonar y entrar al proyecto
git clone <repo-url> && cd franchise-api

# 2. Levantar todo (API + MongoDB + Mongo Express)
make up

# 3. Verificar salud
make health

# 4. Ver API en: http://localhost:8080
# 5. Mongo Express en: http://localhost:8081
```

---

## Comandos Make

```bash
make help           # Lista todos los comandos disponibles
make up             # Levanta todos los servicios con Docker Compose
make down           # Detiene los servicios
make logs           # Sigue los logs de todos los servicios
make logs-api       # Solo logs del API
make test           # Ejecuta los tests
make build          # Compila el proyecto
make health         # Verifica el health endpoint
make api-demo       # Ejecuta demo completo de todos los endpoints
make infra-plan     # Planifica cambios de infraestructura (Terraform)
make infra-apply    # Aplica infraestructura en AWS
```

---

## Endpoints

### Franquicias

| Método | Ruta | Descripción |
|--------|------|-------------|
| `POST` | `/api/v1/franchises` | Crear franquicia |
| `GET` | `/api/v1/franchises` | Listar todas |
| `GET` | `/api/v1/franchises/{id}` | Obtener por ID |
| `PATCH` | `/api/v1/franchises/{id}/name` | ✨ Actualizar nombre |

### Sucursales

| Método | Ruta | Descripción |
|--------|------|-------------|
| `POST` | `/api/v1/franchises/{id}/branches` | Agregar sucursal |
| `PATCH` | `/api/v1/franchises/{id}/branches/{branchId}/name` | ✨ Actualizar nombre |

### Productos

| Método | Ruta | Descripción |
|--------|------|-------------|
| `POST` | `/api/v1/franchises/{id}/branches/{branchId}/products` | Agregar producto |
| `DELETE` | `/api/v1/franchises/{id}/branches/{branchId}/products/{productId}` | Eliminar producto |
| `PATCH` | `…/products/{productId}/stock` | Modificar stock |
| `PATCH` | `…/products/{productId}/name` | ✨ Actualizar nombre |

### Reportes

| Método | Ruta | Descripción |
|--------|------|-------------|
| `GET` | `/api/v1/franchises/{id}/top-products` | Producto con más stock por sucursal |

---

## Ejemplos de uso

### Crear franquicia
```bash
curl -X POST http://localhost:8080/api/v1/franchises \
  -H "Content-Type: application/json" \
  -d '{"name": "McDonald'\''s Colombia"}'
```

### Agregar sucursal
```bash
curl -X POST http://localhost:8080/api/v1/franchises/{franchiseId}/branches \
  -H "Content-Type: application/json" \
  -d '{"name": "Sede Unicentro"}'
```

### Agregar producto
```bash
curl -X POST http://localhost:8080/api/v1/franchises/{franchiseId}/branches/{branchId}/products \
  -H "Content-Type: application/json" \
  -d '{"name": "Big Mac", "stock": 150}'
```

### Producto con más stock por sucursal
```bash
curl http://localhost:8080/api/v1/franchises/{franchiseId}/top-products
```

Respuesta:
```json
[
  {
    "branchId": "abc123",
    "branchName": "Sede Unicentro",
    "productId": "xyz789",
    "productName": "Big Mac",
    "stock": 150
  }
]
```

---

## Despliegue en AWS

```bash
# Configurar variables
cp terraform/terraform.tfvars.example terraform/terraform.tfvars
# Editar terraform.tfvars con tus valores

# Inicializar Terraform
make infra-init

# Planificar cambios
make infra-plan

# Aplicar infraestructura
make infra-apply

# Subir imagen al ECR
make docker-push DOCKER_REPO=$(terraform -chdir=terraform output -raw ecr_repository_url | cut -d/ -f1)
```

### Arquitectura AWS

```
Internet → ALB → ECS Fargate (franchise-api) → DocumentDB (MongoDB)
                      ↕
                CloudWatch Logs
```

---

## Estructura del Proyecto

```
franchise-api/
├── src/
│   ├── main/java/com/franchise/api/
│   │   ├── config/          # MongoDB, WebFlux CORS config
│   │   ├── controller/      # REST endpoints
│   │   ├── dto/             # Request/Response DTOs
│   │   ├── exception/       # Custom exceptions
│   │   ├── handler/         # Global exception handler
│   │   ├── model/           # Domain models (Franchise, Branch, Product)
│   │   ├── repository/      # Reactive MongoDB repositories
│   │   └── service/         # Business logic (reactive)
│   └── test/                # Unit tests con StepVerifier
├── terraform/               # IaC - AWS ECS + DocumentDB
├── mongo-init/              # MongoDB initialization script
├── scripts/demo.sh          # Demo script
├── docker-compose.yml       # Producción
├── Dockerfile               # Multi-stage build
├── Makefile                 # Automatización
└── pom.xml                  # Maven dependencies
```

---

## Criterios de Aceptación ✅

| # | Criterio | Estado |
|---|----------|--------|
| 1 | Spring Boot | ✅ Spring Boot 3.3 |
| 2 | Agregar franquicia | ✅ `POST /franchises` |
| 3 | Agregar sucursal | ✅ `POST /franchises/{id}/branches` |
| 4 | Agregar producto | ✅ `POST …/products` |
| 5 | Eliminar producto | ✅ `DELETE …/products/{id}` |
| 6 | Modificar stock | ✅ `PATCH …/products/{id}/stock` |
| 7 | Top producto por sucursal | ✅ `GET /franchises/{id}/top-products` |
| 8 | Persistencia de datos | ✅ MongoDB |
| + | Docker | ✅ Multi-stage Dockerfile + Compose |
| + | Programación reactiva | ✅ WebFlux + Project Reactor |
| + | Actualizar nombre franquicia | ✅ `PATCH /franchises/{id}/name` |
| + | Actualizar nombre sucursal | ✅ `PATCH …/branches/{id}/name` |
| + | Actualizar nombre producto | ✅ `PATCH …/products/{id}/name` |
| + | IaC | ✅ Terraform (AWS ECS + DocumentDB) |
