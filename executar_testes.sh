#!/usr/bin/env bash
set -euo pipefail

# Compila todo o projeto (src/ e test/) em compilado/ e executa todos os testes
cd "$(dirname "$0")"

rm -rf compilado
mkdir -p compilado

echo "[1/2] Compilando src/ e test/..."
javac -encoding UTF-8 -d compilado $(find src test -name '*.java')

echo "[2/2] Executando todos os testes..."
java -ea -cp compilado ExecutarTestes
