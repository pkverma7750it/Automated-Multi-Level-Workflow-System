.PHONY: help up down logs build test clean

help:
	@echo "Available commands:"
	@echo "  make up       - Start all services"
	@echo "  make down     - Stop all services"
	@echo "  make logs     - View logs"
	@echo "  make build    - Build all modules"
	@echo "  make test     - Run tests"
	@echo "  make clean    - Clean build artifacts"

up:
	docker-compose up -d
	@echo "Waiting for services to be ready..."
	sleep 5
	@echo "Services started:"
	@echo "  PostgreSQL: localhost:5432"
	@echo "  Redis: localhost:6379"
	@echo "  MinIO: localhost:9000 (Console: localhost:9001)"
	@echo "  Kafka: localhost:9092"
	@echo "  Elasticsearch: localhost:9200"
	@echo "  Kibana: localhost:5601"

down:
	docker-compose down -v

logs:
	docker-compose logs -f

build:
	./mvnw clean compile

test:
	./mvnw test

clean:
	./mvnw clean
	rm -rf */target
