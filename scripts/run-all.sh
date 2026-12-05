#!/bin/sh
# ---------------------------------------------------------------------------
# Executa o exemplo de TODAS as versoes em container e coleta a saida.
# Requer ter rodado antes: sh scripts/build-all.sh
#
#   sh scripts/run-all.sh [filtro]
# ---------------------------------------------------------------------------
set -u

RAIZ=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$RAIZ"

FILTRO="${1:-}"
SAIDA="run-all.txt"
: > "$SAIDA"
ok=0
falhou=0

for d in versions/*/; do
  dir=$(basename "$d")
  if [ -n "$FILTRO" ] && ! printf '%s' "$dir" | grep -q -- "$FILTRO"; then
    continue
  fi
  imagem="java-versoes/${dir}:local"
  printf '=== %-24s ' "$dir"
  if saida=$(docker run --rm "$imagem" 2>&1); then
    printf 'OK\n'
    ok=$((ok + 1))
  else
    printf 'FALHOU\n'
    falhou=$((falhou + 1))
  fi
  {
    echo "### $dir"
    echo "$saida"
    echo
  } >> "$SAIDA"
done

echo
echo "resumo: $ok ok, $falhou com falha (saida completa em $SAIDA)"
[ "$falhou" -eq 0 ]
