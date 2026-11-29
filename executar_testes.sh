#!/usr/bin/env bash
set -euo pipefail

rm -rf compilado
mkdir -p compilado

echo "Compilando todo o projeto (src/ + 5 módulos)..."
javac -Xlint:all -Werror -encoding UTF-8 -d compilado \
    src/Main.java \
    src/aplicacao/*.java \
    src/cliente/*.java \
    src/sistema/*.java \
    src/servidor/*.java \
    src/testes/*.java

echo "Executando testes (java -ea)..."
java -ea -cp compilado testes.RodarTestes
