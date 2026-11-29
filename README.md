# SGI — Sistema de Gestão de Investimentos (Atividade 011)

Projeto em **Java básico e puro** (sem bibliotecas externas, sem frameworks e sem recursos complicados), todo organizado por módulos dentro de **`src/`** com **`src/Main.java`** como ponto de entrada — atendendo 100% dos **9 itens da Atividade 011**.

---

## Onde Fica Cada Coisa

```text
National-Economic/
├── README.md                                       # Este guia
├── executar_testes.sh                              # Compila src/ e roda todos os testes
├── dados/                                          # Criada ao salvar arquivos .txt
└── src/                                            # COMPORTA TODO O CÓDIGO DO PROJETO
    ├── Main.java                                   # Raiz de src/ — Menu CRUD (Itens 8 e 9)
    │
    ├── modelo/                                     # Módulo 1 — Dados e cálculos (Itens 1, 2, 3 e 5)
    │   ├── AplicacaoFinanceira.java                # Item 1 — 19 atributos, taxas 30d, juros, IOF e IR
    │   ├── OperacaoFinanceira.java                 # Item 2 — 1 operação (dia, mês, ano, valor, descrição)
    │   ├── DiaSemana.java                          # Item 3 — Fórmula exata do dia da semana (0..6 e nome)
    │   └── DADOSPESSOAIS.java                      # Item 5 — Nome, CPF validado e celular
    │
    ├── gestao/                                     # Módulo 2 — Listas, extratos, saldos e arquivos (Itens 4, 6 e 7)
    │   ├── MultiplasOperacoesFinanceiras.java      # Item 4 — 1 aplicação + até 100 operações + arquivo
    │   ├── ContaFinanceira.java                    # Item 6 — 1 cliente + agência/conta + até 50 aplicações
    │   └── SGI.java                                # Item 7 — Sistema completo para até 100 clientes
    │
    ├── cotacoes/                                   # Módulo 3 — Cliente/Servidor TCP + Thread + BCB (Item 9)
    │   ├── BancoCentral.java                       # Busca Dólar e Euro reais (sem regex)
    │   ├── ProtocoloCotacoes.java                  # Regras simples de mensagens TCP
    │   ├── ServidorCotacoes.java                   # Servidor TCP multithread (tem main próprio)
    │   └── ClienteCotacoes.java                    # Cliente TCP que consulta o servidor
    │
    └── testes/                                     # Módulo 4 — Testes automatizados (Itens 1 a 9)
        ├── ExecutarTestes.java
        ├── TesteItem1_AplicacaoFinanceira.java
        ├── TesteItem2_OperacaoFinanceira.java
        ├── TesteItem3_DiaSemana.java
        ├── TesteItem4_MultiplasOperacoes.java
        ├── TesteItem5_DadosPessoais.java
        ├── TesteItem6_ContaFinanceira.java
        ├── TesteItem7_SGI.java
        └── TesteItem9_ServidorClienteCotacoes.java
```

---

## Como Compilar e Rodar

### 1. Compilar tudo

```bash
rm -rf compilado && mkdir -p compilado
javac -encoding UTF-8 -d compilado src/Main.java src/modelo/*.java src/gestao/*.java src/cotacoes/*.java
```

### 2. Ligar o Servidor de Cotações (Item 9 — Terminal 1)

Informando porta, `SELICRA` (% ao ano) e `CDIR` (% ao ano):

```bash
java -cp compilado cotacoes.ServidorCotacoes 5050 10.50 10.40
```

Ou rodando sem argumentos para digitar tudo no terminal:

```bash
java -cp compilado cotacoes.ServidorCotacoes
```

> O servidor busca automaticamente **Dólar** e **Euro** reais no Banco Central (PTAX). Se o computador estiver sem internet na hora da apresentação, ele avisa e permite digitar valores manuais para continuar funcionando normalmente.

### 3. Abrir o Menu CRUD do SGI (Itens 8 e 9 — Terminal 2)

```bash
java -cp compilado Main
```

Use a **opção 14** no menu para conectar ao servidor e carregar `SELICRA`, `CDIR`, `DÓLAR` e `EURO` (ou testar cada comando individual do protocolo). Depois disso você pode usar `SELICRA`/`CDIR` ao cadastrar aplicações (opção 6), informar valores em Reais/Dólar/Euro (opções 6 e 9) e ver saldos convertidos (opções 10 e 11).

### 4. Rodar todos os testes automatizados

```bash
./executar_testes.sh
```

---

## Protocolo do Servidor de Cotações (Item 9)

| Comando enviado pelo Cliente | Resposta do Servidor |
|---|---|
| `SELICRA` | `OK;SELICRA=10.5000` |
| `CDIR` | `OK;CDIR=10.4000` |
| `DOLAR` | `OK;DOLAR=5.2500` |
| `EURO` | `OK;EURO=5.7200` |
| `TODAS` | `OK;SELICRA=10.5000;CDIR=10.4000;DOLAR=5.2500;EURO=5.7200` |
| *(qualquer outro texto)* | `ERRO;COMANDO_INVALIDO` |

---

## Formato do Arquivo Salvo (`dados/sgi_dados.txt`)

Texto simples separado por `;` (você pode abrir em qualquer editor e ler diretamente):

```text
# SGI - SISTEMA DE GESTAO DE INVESTIMENTOS
CLIENTE;Maria Silva;52998224725;11987654321;1001;20001
APLICACAO;CDB Rapidopolis;APP-01;1000.00;...
OPERACAO;15;4;2026;500.00;DEPOSITO;Aporte mensal
```

---

## CPFs Válidos para Testes Rápidos

- `52998224725`
- `11144477735`
- `71428793860`
