#!/usr/bin/env bash
set -euo pipefail

# Compila todo o projeto dentro de src/ em compilado/ e executa todas as suítes de testes
cd "$(dirname "$0")"

rm -rf compilado
mkdir -p compilado

echo "[1/2] Compilando todo o projeto (src/)..."
javac -encoding UTF-8 -d compilado src/Main.java src/modelo/*.java src/gestao/*.java src/cotacoes/*.java src/testes/*.java

echo "[2/2] Executando todos os testes..."
java -ea -cp compilado testes.ExecutarTestes
