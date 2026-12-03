export HOST_UID := $(shell id -u)
export HOST_GID := $(shell id -g)

DC       = docker compose
DATA_DIR = .docker/mariadb

$(DATA_DIR):
	mkdir -p $(DATA_DIR)

build: $(DATA_DIR)
	$(DC) pull
	$(DC) build

up: $(DATA_DIR)
	$(DC) up -d --wait

start: build up db

down:
	$(DC) down

stop:
	$(DC) stop

restart: down up

ps:
	$(DC) ps

logs:
	$(DC) logs -f

db:
	$(DC) exec -T mariadb mariadb -uroot -proot --init-command="SET FOREIGN_KEY_CHECKS=0" db_momentjeux < db_moment-jeux.sql

reset:
	$(DC) down -v
	rm -rf $(DATA_DIR)
	$(MAKE) up

db-test:
	$(DC) exec -T mariadb mariadb -uroot -proot -e "DROP DATABASE IF EXISTS db_momentjeux_test; CREATE DATABASE db_momentjeux_test"
	$(DC) exec -T mariadb mariadb -uroot -proot --init-command="SET FOREIGN_KEY_CHECKS=0" db_momentjeux_test < db_moment-jeux.sql

ar:
	JAVA_TOOL_OPTIONS="-Djava.net.preferIPv4Stack=true" ./mvnw allure:serve

test:
	time ./mvnw test

# ---------- Selenium Grid ----------
GRID      = $(DC) -f grid.yaml
GRID_ENV  = GRID_URL=http://localhost:4444 BASE_URL=http://host.docker.internal:8082

grid-up:
	$(GRID) up -d --wait

grid-down:
	$(GRID) down

grid-logs:
	$(GRID) logs -f

BROWSER ?= chrome
test-grid:
	$(MAKE) grid-up
	$(GRID_ENV) BROWSER=$(BROWSER) ./mvnw test
	$(MAKE) grid-down

test-grid-all:
	$(MAKE) grid-up
	$(GRID_ENV) BROWSER=chrome ./mvnw test
	$(GRID_ENV) BROWSER=firefox ./mvnw test
	$(MAKE) grid-down

test-grid-once:
	$(MAKE) test-grid BROWSER=$(BROWSER); status=$$?; $(MAKE) grid-down; exit $$status
