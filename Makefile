# ---------------------------------------------------------------------------
# Monorepo java-versoes - orquestra as 29 versoes.
#
#   make list            lista todas as versoes
#   make run    V=21     compila e executa o exemplo da versao 21
#   make build  V=8      so compila a versao 8
#   make docker V=25     constroi a imagem Docker da versao 25
#   make build-all       constroi a imagem Docker de TODAS as versoes
#   make help            ajuda completa
# ---------------------------------------------------------------------------
SHELL := /bin/sh

V ?= 21

.PHONY: help list versions run build clean docker docker-run shell devcontainer build-all run-all clean-all check-version

help:
	@echo "Monorepo java-versoes (29 versoes: 1.0 -> 28)"
	@echo ""
	@echo "  make list                  lista os diretorios de versao"
	@echo "  make run    V=<versao>     compila e executa o exemplo"
	@echo "  make build  V=<versao>     apenas compila"
	@echo "  make clean  V=<versao>     limpa ./out"
	@echo "  make docker V=<versao>     docker build da versao"
	@echo "  make shell  V=<versao>     shell dentro do container da versao"
	@echo "  make devcontainer V=<v>    abre o devcontainer da versao"
	@echo "  make build-all             imagem Docker de todas as versoes"
	@echo "  make clean-all             remove todos os diretorios out/"
	@echo ""
	@echo "Exemplos:  make run V=21   |   make run V=1.0   |   make run V=8"

list:
	@printf '%-14s %-26s %s\n' "VERSAO" "DIRETORIO" "IMAGEM BASE"
	@printf '%-14s %-26s %s\n' "------" "---------" "-----------"
	@for d in versions/*/; do \
	  dir=$${d#versions/}; dir=$${dir%/}; \
	  v=$$(sed -n 's/^VERSION *:= *//p' $$d/version.mk 2>/dev/null | head -n1); \
	  b=$$(sed -n 's/^BASE *:= *//p' $$d/version.mk 2>/dev/null | head -n1); \
	  printf '%-14s %-26s %s\n' "$$v" "$$dir" "$$b"; \
	done

versions: list

DIR = $(firstword $(wildcard versions/*-java-$(V)))

check-version:
	@test -n "$(DIR)" || (echo "ERRO: versao '$(V)' nao encontrada. Rode: make list" >&2; exit 1)
	@echo ">> $(V)  ->  $(DIR)"

run: check-version
	@$(MAKE) --no-print-directory -C $(DIR) run

build: check-version
	@$(MAKE) --no-print-directory -C $(DIR) build

clean: check-version
	@$(MAKE) --no-print-directory -C $(DIR) clean

docker: check-version
	@$(MAKE) --no-print-directory -C $(DIR) docker-build

docker-run: check-version
	@$(MAKE) --no-print-directory -C $(DIR) docker-run

shell: check-version
	@$(MAKE) --no-print-directory -C $(DIR) docker-shell

devcontainer: check-version
	@$(MAKE) --no-print-directory -C $(DIR) devcontainer

build-all:
	@sh scripts/build-all.sh

run-all:
	@sh scripts/run-all.sh

clean-all:
	@find versions -maxdepth 2 -type d -name out -exec rm -rf {} + 2>/dev/null || true
	@echo "ok: diretorios 'out' removidos"
