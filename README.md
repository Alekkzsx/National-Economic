# SGI — Sistema de Gestão de Investimentos (Atividade 011)

Projeto em **Java puro** (sem bibliotecas externas), feito para ser **simples, direto e fácil de ler para qualquer iniciante**, atendendo todos os **9 itens da Atividade 011** (classes, atributos, métodos, encapsulamento, herança, polimorfismo, sobreposição, persistência em arquivo, CRUD e sistema cliente/servidor TCP).

---

## Estrutura de Pastas e Arquivos

Cada pasta tem um papel único e cada arquivo corresponde diretamente a um item do enunciado:

```text
National-Economic/
├── README.md                                  # Este guia
├── executar_testes.sh                         # Compila tudo e roda todos os testes
├── dados/                                     # Criada ao salvar arquivos (.txt)
│
├── src/
│   ├── modelo/                                # Classes base de dados e cálculos
│   │   ├── AplicacaoFinanceira.java           # Item 1 — 19 atributos, taxas 30d, juros, IOF e IR
│   │   ├── OperacaoFinanceira.java            # Item 2 — 1 lançamento (dia, mês, ano, valor, descrição)
│   │   ├── DiaSemana.java                     # Item 3 — Fórmula do dia da semana (0..6 + nome + dia útil)
│   │   └── DADOSPESSOAIS.java                 # Item 5 — Nome, CPF validado e celular
│   │
│   ├── gestao/                                # Classes que agrupam listas, extratos e arquivos
│   │   ├── MultiplasOperacoesFinanceiras.java # Item 4 — 1 aplicação + até 100 operações + arquivo
│   │   ├── ContaFinanceira.java               # Item 6 — 1 cliente + agência/conta + até 50 aplicações
│   │   └── SGI.java                           # Item 7 — Sistema completo para até 100 clientes
│   │
│   ├── cotacoes/                              # Sistema Cliente/Servidor de taxas e moedas (Item 9)
│   │   ├── CotacoesBancoCentral.java          # Busca Dólar e Euro reais na API PTAX do Banco Central
│   │   ├── ProtocoloCotacoes.java             # Protocolo próprio (SELICRA, CDIR, DOLAR, EURO, TODAS)
│   │   ├── ServidorCotacoes.java              # Servidor TCP multithread
│   │   └── ClienteCotacoes.java               # Cliente TCP
│   │
│   └── app/                                   # Programas executáveis (main) no terminal
│       ├── LeitorTeclado.java                 # Leitura validada de texto, número e data (dd/MM/aaaa)
│       ├── MenuSGI.java                       # Itens 8 e 9 — Menu CRUD interativo completo
│       └── IniciarServidorCotacoes.java       # Item 9 — Programa para ligar o servidor de cotações
│
└── test/                                      # Testes automatizados (1 arquivo por item)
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

## Como Compilar e Executar

### 1. Compilar o projeto

```bash
rm -rf compilado && mkdir -p compilado
javac -encoding UTF-8 -d compilado $(find src -name '*.java')
```

### 2. Ligar o Servidor de Cotações (Item 9 — Terminal 1)

Você pode informar porta, `SELICRA` (% ao ano) e `CDIR` (% ao ano) diretamente na linha de comando:

```bash
java -cp compilado app.IniciarServidorCotacoes 5050 10.50 10.40
```

Ou rodar sem argumentos para digitar tudo no terminal:

```bash
java -cp compilado app.IniciarServidorCotacoes
```

> O servidor consulta automaticamente o **Dólar** e o **Euro** na API pública do Banco Central (PTAX). Se você estiver sem internet na hora da apresentação, o programa avisa e permite digitar valores manuais de fallback para continuar funcionando normalmente.

### 3. Abrir o Menu CRUD do SGI (Itens 8 e 9 — Terminal 2)

```bash
java -cp compilado app.MenuSGI
```

Dentro do menu, use a **opção 14** para conectar no servidor e carregar `SELICRA`, `CDIR`, `DÓLAR` e `EURO`. Depois disso:
- Ao cadastrar uma aplicação (**opção 6**), você pode escolher usar a taxa `SELICRA` ou `CDIR` (convertidas para `% ao mês`) e informar o aporte em Reais, Dólar ou Euro;
- Ao lançar operações (**opção 9**), também pode informar o valor em Reais, Dólar ou Euro;
- Ao consultar saldos (**opções 10 e 11**), o sistema mostra o valor em `R$` e a equivalência em Dólar e Euro.

### 4. Rodar todos os testes automatizados

```bash
./executar_testes.sh
```

---

## Protocolo Próprio de Cotações (Item 9)

Comunicação TCP por linhas de texto em UTF-8:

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

Os arquivos salvos pelos Itens 4, 6 e 7 usam texto simples separado por `;`, legível em qualquer editor de texto:

```text
# SGI - SISTEMA DE GESTAO DE INVESTIMENTOS
CLIENTE;Maria Silva;52998224725;11987654321;1001;20001
APLICACAO;CDB Rapidopolis;APP-01;1000.00;...
OPERACAO;15;4;2026;500.00;DEPOSITO;Aporte mensal
```

---

## CPFs Válidos para Demonstração Rápida

A classe `DADOSPESSOAIS` valida os dígitos verificadores oficiais do CPF. Para testar rapidamente durante apresentações, você pode usar:
- `52998224725`
- `11144477735`
- `71428793860`
