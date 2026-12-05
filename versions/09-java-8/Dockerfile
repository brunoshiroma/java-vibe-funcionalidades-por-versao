# syntax=docker/dockerfile:1
# ---------------------------------------------------------------------------
# Java 8 (LTS) - Historica (fim do suporte gratuito em 2026)
#
# Imagem base: eclipse-temurin:8-jdk
# Temurin 8: LTS mais usado do mundo, binarios do projeto Adoptium.
#
# O container e somente "o JDK certo na versao certa": nao ha Maven, Gradle,
# wrapper ou download de dependencia. O que roda e o run.sh / o Makefile.
# ---------------------------------------------------------------------------
FROM eclipse-temurin:8-jdk

LABEL org.opencontainers.image.title="java-versoes/09-java-8" \
      org.opencontainers.image.description="Java 8 (LTS) do monorepo java-versoes" \
      org.opencontainers.image.source="bruno/java-versoes" \
      org.opencontainers.image.licenses="MIT"

ENV LANG=C.UTF-8 \
    LC_ALL=C.UTF-8

# make/git sao conveniencia de DX. Em imagens muito antigas o repositorio da
# distro base pode estar morto (EOL): falhamos com aviso, nunca com erro,
# porque `sh scripts/run.sh` nao depende de nada alem do proprio JDK.
RUN set -eux; \
    install_pkgs() { \
      if command -v apt-get >/dev/null 2>&1; then \
        (apt-get update -o Acquire::Check-Valid-Until=false -o Acquire::Retries=0 -qq \
         && apt-get install -y -qq --no-install-recommends make git ca-certificates \
         && rm -rf /var/lib/apt/lists/*) || return 1; \
      elif command -v microdnf >/dev/null 2>&1; then (microdnf install -y make git) || return 1; \
      elif command -v yum >/dev/null 2>&1; then (yum install -y make git) || return 1; \
      elif command -v apk >/dev/null 2>&1; then (apk add --no-cache make git) || return 1; \
      else return 1; fi; \
    }; \
    (install_pkgs && echo "[ok] make instalado") \
      || echo "[aviso] nao foi possivel instalar o make nesta base antiga; use: sh scripts/run.sh"; \
    (make --version | head -n 1) || true

WORKDIR /workspace
COPY . .

# Smoke test: se o exemplo nao compilar, a imagem quebra no build.
RUN sh scripts/run.sh build

CMD ["sh", "scripts/run.sh", "run"]
