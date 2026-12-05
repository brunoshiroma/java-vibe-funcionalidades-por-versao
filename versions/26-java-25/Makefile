# Java 25 (LTS) - atalhos de desenvolvimento.
#
# Tudo funciona em dois cenarios:
#   1) no host, com Docker  -> as metas docker-* empacotam o ambiente
#   2) dentro do container  -> build/run/clean chamam o scripts/run.sh
#
# Nao existe Maven nem Gradle neste repositorio: javac + java direto.

NAME   := 26-java-25
IMAGE  := java-versoes/26-java-25:local
V      ?= 25
HERE   := $(dir $(abspath $(lastword $(MAKEFILE_LIST))))

.DEFAULT_GOAL := help
.PHONY: help build run clean docker-build docker-run docker-shell devcontainer

help: ## mostra esta ajuda
	@echo "Java 25 (LTS)"
	@echo ""
	@echo "Alvos disponiveis:"
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | \
	  awk 'BEGIN {FS=":.*?## "} {printf "  %-14s %s\n", $$1, $$2}'

build: ## compila o exemplo (gera ./out)
	@sh scripts/run.sh build

run: ## compila e executa o exemplo
	@sh scripts/run.sh run

clean: ## apaga ./out
	@sh scripts/run.sh clean

docker-build: ## constroi a imagem Docker desta versao
	docker build -t $(IMAGE) "$(HERE)."

docker-run: ## executa o exemplo dentro do container
	docker run --rm -v "$(HERE).":/workspace $(IMAGE)

docker-shell: ## abre um shell dentro do container
	docker run --rm -it -v "$(HERE).":/workspace --entrypoint sh $(IMAGE)

devcontainer: ## abre o ambiente no VS Code / devcontainer CLI
	@command -v devcontainer >/dev/null 2>&1 \
	  && devcontainer up --workspace-folder "$(HERE)." \
	  || echo "Instale o devcontainer CLI ou use VS Code: Command Palette > Dev Containers: Reopen in Container"
