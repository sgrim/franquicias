# ═══════════════════════════════════════════════════════════════════════════════
#  Franchise API - Makefile
#  Java 21 | Spring Boot | WebFlux | MongoDB | Docker
# ═══════════════════════════════════════════════════════════════════════════════

.PHONY: help build test clean run stop logs shell ps health \
        docker-build docker-push infra-plan infra-apply infra-destroy

# ─── Variables ─────────────────────────────────────────────────────────────────
APP_NAME       := franchise-api
VERSION        := $(shell git describe --tags --always --dirty 2>/dev/null || echo "1.0.0")
DOCKER_REPO    := $(or $(DOCKER_REPO), your-registry)
IMAGE_TAG      := $(DOCKER_REPO)/$(APP_NAME):$(VERSION)
COMPOSE_FILE   := docker-compose.yml
MAVEN          := $(shell command -v mvn 2>/dev/null || echo ./mvnw)

# Colors
CYAN  := \033[0;36m
GREEN := \033[0;32m
YELLOW:= \033[1;33m
RED   := \033[0;31m
RESET := \033[0m

# ─── Help ──────────────────────────────────────────────────────────────────────
help: ## Show this help message
	@echo ""
	@echo "  $(CYAN)Franchise API — Available Commands$(RESET)"
	@echo ""
	@awk 'BEGIN {FS = ":.*##"; printf ""} \
		/^[a-zA-Z_-]+:.*?##/ { printf "  $(GREEN)%-22s$(RESET) %s\n", $$1, $$2 }' $(MAKEFILE_LIST)
	@echo ""

# ─── Local Development ─────────────────────────────────────────────────────────
install: ## Install dependencies (offline)
	@echo "$(CYAN)Installing dependencies...$(RESET)"
	$(MAVEN) dependency:go-offline -B

build: ## Compile and package the application (skip tests)
	@echo "$(CYAN)Building application...$(RESET)"
	$(MAVEN) clean package -DskipTests -B
	@echo "$(GREEN)Build complete!$(RESET)"

test: ## Run all tests
	@echo "$(CYAN)Running tests...$(RESET)"
	$(MAVEN) test
	@echo "$(GREEN)Tests complete!$(RESET)"

test-coverage: ## Run tests with coverage report
	@echo "$(CYAN)Running tests with coverage...$(RESET)"
	$(MAVEN) verify
	@open target/site/jacoco/index.html 2>/dev/null || true

clean: ## Clean build artifacts
	@echo "$(YELLOW)Cleaning build artifacts...$(RESET)"
	$(MAVEN) clean
	@echo "$(GREEN)Clean complete!$(RESET)"

run-local: ## Run the application locally (requires MongoDB running)
	@echo "$(CYAN)Starting application locally...$(RESET)"
	$(MAVEN) spring-boot:run -Dspring-boot.run.profiles=local

# ─── Docker operations ─────────────────────────────────────────────────────────
docker-build: ## Build Docker image
	@echo "$(CYAN)Building Docker image: $(IMAGE_TAG)$(RESET)"
	docker build -t $(APP_NAME):latest -t $(IMAGE_TAG) .
	@echo "$(GREEN)Docker image built!$(RESET)"

docker-push: docker-build ## Build and push Docker image to registry
	@echo "$(CYAN)Pushing Docker image: $(IMAGE_TAG)$(RESET)"
	docker push $(IMAGE_TAG)
	@echo "$(GREEN)Image pushed!$(RESET)"

# ─── Docker Compose ────────────────────────────────────────────────────────────
up: ## Start all services (build if needed)
	@echo "$(CYAN)Starting all services...$(RESET)"
	DOCKER_BUILDKIT=1 docker compose -f $(COMPOSE_FILE) up -d --build
	@echo "$(GREEN)Services started!$(RESET)"
	@make health

up-no-build: ## Start all services without rebuilding
	@echo "$(CYAN)Starting services (no rebuild)...$(RESET)"
	docker compose -f $(COMPOSE_FILE) up -d

down: ## Stop all services
	@echo "$(YELLOW)Stopping services...$(RESET)"
	docker compose -f $(COMPOSE_FILE) down

stop: ## Stop all services (preserve volumes)
	@echo "$(YELLOW)Stopping services...$(RESET)"
	docker compose -f $(COMPOSE_FILE) stop

restart: ## Restart all services
	@echo "$(CYAN)Restarting services...$(RESET)"
	docker compose -f $(COMPOSE_FILE) restart

logs: ## Follow logs from all services
	docker compose -f $(COMPOSE_FILE) logs -f

logs-api: ## Follow API logs only
	docker compose -f $(COMPOSE_FILE) logs -f franchise-api

logs-mongo: ## Follow MongoDB logs only
	docker compose -f $(COMPOSE_FILE) logs -f mongo

ps: ## Show running containers status
	docker compose -f $(COMPOSE_FILE) ps

shell: ## Open a shell inside the API container
	docker compose -f $(COMPOSE_FILE) exec franchise-api sh

shell-mongo: ## Open MongoDB shell
	docker compose -f $(COMPOSE_FILE) exec mongo mongosh -u admin -p admin123 --authenticationDatabase admin franchisedb

# ─── Health & Status ───────────────────────────────────────────────────────────
health: ## Check API health endpoint
	@echo "$(CYAN)Checking API health...$(RESET)"
	@sleep 2
	@curl -s http://localhost:8080/actuator/health | python3 -m json.tool 2>/dev/null || \
		echo "$(YELLOW)API not ready yet. Try: make logs-api$(RESET)"

# ─── Cleanup ───────────────────────────────────────────────────────────────────
purge: ## Stop services AND remove volumes (data loss!)
	@echo "$(RED)WARNING: This will delete all data!$(RESET)"
	@read -p "Are you sure? [y/N] " confirm && [ "$$confirm" = "y" ]
	docker compose -f $(COMPOSE_FILE) down -v --remove-orphans
	@echo "$(GREEN)All containers and volumes removed.$(RESET)"

prune: ## Remove unused Docker resources
	docker system prune -f

# ─── Terraform (IaC) ───────────────────────────────────────────────────────────
infra-init: ## Initialize Terraform
	@echo "$(CYAN)Initializing Terraform...$(RESET)"
	cd terraform && terraform init

infra-plan: ## Plan Terraform infrastructure changes
	@echo "$(CYAN)Planning infrastructure...$(RESET)"
	cd terraform && terraform plan -out=tfplan

infra-apply: ## Apply Terraform infrastructure
	@echo "$(CYAN)Applying infrastructure...$(RESET)"
	cd terraform && terraform apply tfplan

infra-destroy: ## Destroy Terraform infrastructure (careful!)
	@echo "$(RED)WARNING: This will destroy all cloud resources!$(RESET)"
	cd terraform && terraform destroy

# ─── API Quick Tests (requires running API) ────────────────────────────────────
api-demo: ## Run demo API calls to test all endpoints
	@echo "$(CYAN)Running API demo calls...$(RESET)"
	@bash scripts/demo.sh

.DEFAULT_GOAL := help
