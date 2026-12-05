#!/bin/sh
# ---------------------------------------------------------------------------
# Java 17 (LTS) - compila e executa o exemplo SEM Maven e SEM Gradle.
#
#   sh scripts/run.sh build   -> so compila (gera ./out)
#   sh scripts/run.sh run     -> compila e executa (padrao)
#   sh scripts/run.sh clean   -> apaga ./out
#
# O script descobre o JDK sozinho (as imagens antigas nao expoem JAVA_HOME),
# por isso funciona igual no host, no container e dentro do devcontainer.
# ---------------------------------------------------------------------------
set -eu

PROJ_DIR=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$PROJ_DIR"

find_javac() {
  if command -v javac >/dev/null 2>&1; then command -v javac; return 0; fi
  if [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/javac" ]; then
    printf '%s\n' "$JAVA_HOME/bin/javac"; return 0
  fi
  find /usr/lib/jvm /opt /usr/local /usr/java -type f -name javac 2>/dev/null | head -n 1
}

JAVAC_BIN=$(find_javac || true)
if [ -z "$JAVAC_BIN" ]; then
  echo "ERRO: javac nao encontrado." >&2
  echo "  - no host:      make docker-shell   (compila dentro do container)" >&2
  echo "  - no container: rode 'make build' ou 'sh scripts/run.sh build'" >&2
  exit 1
fi

JAVA_HOME=$(CDPATH= cd -- "$(dirname -- "$JAVAC_BIN")/.." && pwd)
export JAVA_HOME
PATH="$JAVA_HOME/bin:$PATH"
export PATH
JAVA="$JAVA_HOME/bin/java"

OUT=out
MAIN=Novidades17
JAVAC_OPTS="--enable-preview --release 17"
JAVA_OPTS="--enable-preview"
MODE=plain

build() {
  rm -rf "$OUT"
  mkdir -p "$OUT"
  echo "==> JDK: $("$JAVAC_BIN" -version 2>&1)  (JAVA_HOME=$JAVA_HOME)"
  if [ "$MODE" = "module" ]; then
    "$JAVAC_BIN" $JAVAC_OPTS --module-source-path src -d "$OUT" $(find src -name '*.java' | sort)
  else
    "$JAVAC_BIN" $JAVAC_OPTS -d "$OUT" $(find src -name '*.java' | sort)
  fi
  echo "==> classes geradas em ./$OUT"
}

do_run() {
  echo "==> executando Novidades17"
  if [ "$MODE" = "module" ]; then
    exec "$JAVA" $JAVA_OPTS --module-path "$OUT" -m 
  else
    exec "$JAVA" $JAVA_OPTS -cp "$OUT" "$MAIN"
  fi
}

case "${1:-run}" in
  build) build ;;
  run)   build; do_run ;;
  clean) rm -rf "$OUT"; echo "==> ./$OUT removido" ;;
  *)     echo "uso: $0 [build|run|clean]" >&2; exit 2 ;;
esac
