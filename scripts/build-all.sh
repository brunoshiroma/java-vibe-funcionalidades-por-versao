#!/bin/sh
# ---------------------------------------------------------------------------
# Constroi a imagem Docker de TODAS as versoes do monorepo.
# E o teste mais honesto: cada versao compila o proprio exemplo no JDK certo.
#
#   sh scripts/build-all.sh [filtro]
#
# Ex.:  sh scripts/build-all.sh 2   ->  constroi 2, 20-28 e 21-28...
# ---------------------------------------------------------------------------
set -u

RAIZ=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$RAIZ"

if ! command -v docker >/dev/null 2>&1; then
  echo "ERRO: docker nao encontrado no PATH." >&2
  exit 1
fi

FILTRO="${1:-}"
LOG="build-all.log"
: > "$LOG"
ok=0
falhou=0

for d in versions/*/; do
  dir=$(basename "$d")
  if [ -n "$FILTRO" ] && ! printf '%s' "$dir" | grep -q -- "$FILTRO"; then
    continue
  fi
  imagem="java-versoes/${dir}:local"
  printf '=== %-24s ' "$dir"
  if docker build -q -t "$imagem" "$d" >>"$LOG" 2>&1; then
    printf 'OK\n'
    ok=$((ok + 1))
  else
    printf 'FALHOU (veja %s)\n' "$LOG"
    falhou=$((falhou + 1))
  fi
done

echo
echo "resumo: $ok ok, $falhou com falha (log: $LOG)"
[ "$falhou" -eq 0 ]
