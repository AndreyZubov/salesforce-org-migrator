.PHONY: help up down build test lint format clean image describe

help:
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*?## "}; {printf "\033[36m%-12s\033[0m %s\n", $$1, $$2}'

up: ## Start local Postgres
	docker compose up -d

down: ## Stop local Postgres
	docker compose down

build: ## Compile and run all tests
	./mvnw -B clean verify

test: ## Run unit + integration tests only
	./mvnw -B test

lint: ## Verify formatting (Spotless)
	./mvnw -B spotless:check

format: ## Auto-format code (Spotless)
	./mvnw -B spotless:apply

clean: ## Remove Maven outputs
	./mvnw -B clean

image: ## Build the Docker image
	docker build -t salesforce-org-migrator:dev .

describe: ## Run `migrator describe --org $${ORG}` against a configured org (override via ORG=...)
	./mvnw -B -pl migrator-app -am spring-boot:run \
		-Dspring-boot.run.arguments="describe --org $${ORG:-source}"
