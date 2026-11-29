# National Economic — SGI (Sistema de Gestão de Investimentos)

Projeto da disciplina **Paradigma e Programação Orientada a Objetos (PUC-Campinas — Atividade 011)** implementado em **Java SE puro** (zero bibliotecas externas, zero frameworks, zero valores mockados), organizado em código simples, direto e didático para que qualquer iniciante entenda cada arquivo no primeiro olhar.

---

## Como Compilar e Rodar (1 único comando!)

Ao iniciar o `Main`, ele **sobe automaticamente o `ServidorCotacoes` em segundo plano (`Thread` própria)** buscando **Dólar e Euro reais na API PTAX do Banco Central**, consulta as cotações via **Socket TCP (`ClienteCotacoes` + `Protocolo`)** e abre o **Menu CRUD do SGI** pronto para uso:

```bash
mkdir -p compilado
javac -encoding UTF-8 -d compilado src/Main.java src/aplicacao/*.java src/cliente/*.java src/sistema/*.java src/servidor/*.java
java -cp compilado Main
```

### Opções extras de execução
- **Definir SELICRA e CDIR customizadas ao iniciar:**
  ```bash
  java -cp compilado Main 12.25 11.75
  ```
- **Rodar em 2 terminais separados** (se quiser demonstrar servidor e cliente separados na apresentação):
  ```bash
  # Terminal 1 — Servidor de Cotações (porta, SELICRA, CDIR)
  java -cp compilado servidor.ServidorCotacoes 5050 10.50 10.40

  # Terminal 2 — SGI (detecta o servidor já aberto na porta 5050 e conecta via TCP)
  java -cp compilado Main
  ```
- **Rodar todos os testes automatizados (Itens 1 a 9):**
  ```bash
  ./executar_testes.sh
  ```

---

## Estrutura Simples do Projeto (Tudo em `src/`)

```text
National-Economic/
├── README.md                                  # Este guia + mapa da apresentação oral
├── executar_testes.sh                         # Compila tudo com -Xlint:all -Werror e roda testes
├── dados/                                     # Criada ao salvar arquivos .txt do SGI
└── src/
    ├── Main.java                              # Inicia servidor TCP + abre MenuCRUD + encerra limpo
    │
    ├── aplicacao/                             # ITENS 1 a 4 — Aplicações, Operações e Calendário
    │   ├── AplicacaoFinanceira.java           # Item 1 — 19 atributos, taxas 30d, juros, IOF e IR
    │   ├── OperacaoFinanceira.java            # Item 2 — 1 lançamento (depósito ou resgate)
    │   ├── DiaSemana.java                     # Item 3 — Fórmula exata do dia da semana (0..6)
    │   └── FluxoAplicacao.java                # Item 4 — 1 aplicação + até 100 operações
    │
    ├── cliente/                               # ITENS 5 e 6 — Dados Pessoais e Conta do Cliente
    │   ├── DADOSPESSOAIS.java                 # Item 5 — Nome, CPF validado (módulo 11) e celular
    │   └── ContaCliente.java                  # Item 6 — 1 cliente + agência/conta + até 50 aplicações
    │
    ├── sistema/                               # ITENS 7 e 8 — SGI e Menu CRUD no Terminal
    │   ├── SGI.java                           # Item 7 — Até 100 clientes, saldos, extratos e arquivo
    │   ├── MenuCRUD.java                      # Item 8 — Menu interativo com 16 opções + Item 9
    │   └── Teclado.java                       # Auxiliar simples para ler texto, número e data
    │
    ├── servidor/                              # ITEM 9 — Cliente/Servidor TCP + Banco Central Real
    │   ├── ApiBancoCentral.java               # Busca Dólar e Euro REAIS no BCB (sem regex)
    │   ├── Protocolo.java                     # Comandos: SELICRA, CDIR, DOLAR, EURO, TODAS
    │   ├── ServidorCotacoes.java              # Servidor TCP multithread (extends Thread)
    │   └── ClienteCotacoes.java               # Cliente TCP (Socket) que consulta o servidor
    │
    └── testes/                                # Testes automatizados (1 arquivo curto por item)
        ├── RodarTestes.java
        └── Teste1_Aplicacao.java ... Teste9_ServidorCliente.java
```

---

## Mapa de Conceitos de POO para a Apresentação Oral

| Conceito cobrado na atividade | Onde mostrar no código |
|---|---|
| **Classe, Atributos e Encapsulamento** | `AplicacaoFinanceira` (19 atributos privados + getters/setters validados), `DADOSPESSOAIS`, `OperacaoFinanceira` |
| **Herança (`extends`)** | `ServidorCotacoes.ThreadAceitar extends Thread`, `ServidorCotacoes.ThreadAtendimento extends Thread`, `Teste1_Aplicacao.AplicacaoIsenta extends AplicacaoFinanceira` (e todas as classes dos Itens 1 a 7 são abertas à herança) |
| **Sobreposição de Métodos (`@Override`)** | `@Override run()` nas `Thread`s do `ServidorCotacoes`, `@Override toString()` em todas as classes de domínio, `@Override calcularValorIOF()` e `calcularValorIR()` em `AplicacaoIsenta` |
| **Polimorfismo (Sobrecarga)** | `DiaSemana.calcularDiaSemana(...)` (3 versões), `AplicacaoFinanceira.setCadastro(...)` e `atualizarSaldo(...)`, `OperacaoFinanceira.setCadastro(...)`, `FluxoAplicacao.getExtrato(...)`, `DADOSPESSOAIS.cadastrarDados(...)` e `alterarDados(...)`, `ContaCliente.getSaldo(...)` e `getExtrato(...)`, `SGI.getSaldo(...)` e `getExtrato(...)` |
| **Composição** | `SGI` (até 100 `ContaCliente`) → `ContaCliente` (`DADOSPESSOAIS` + até 50 `FluxoAplicacao`) → `FluxoAplicacao` (`AplicacaoFinanceira` + até 100 `OperacaoFinanceira` + `DiaSemana`) |
| **CRUD Completo** | `MenuCRUD.java` (opções 1 a 16) + `SGI.java` (cadastrar, consultar, listar, alterar, excluir, lançar operações, atualizar, extratos e saldos) |
| **Persistência em Arquivo** | `arquivoSalvarDados` e `arquivoLerDados` em `FluxoAplicacao` (Item 4), `ContaCliente` (Item 6) e `SGI` (Item 7) usando texto simples separado por `;` |
| **Servidor de Serviços + Protocolo + Thread** | `ServidorCotacoes.java` (`ServerSocket` + `ThreadAceitar` + `ThreadAtendimento`), `ClienteCotacoes.java` (`Socket`), `Protocolo.java` (`SELICRA`, `CDIR`, `DOLAR`, `EURO`, `TODAS`), `ApiBancoCentral.java` (API PTAX real) |

---

## CPFs Válidos para Testes na Demonstração

Como `DADOSPESSOAIS` aplica a validação oficial da Receita Federal (módulo 11), você pode usar estes CPFs fictícios matematicamente válidos ao demonstrar o sistema:
- `52998224725` (`529.982.247-25`)
- `11144477735` (`111.444.777-35`)
- `71428793860` (`714.287.938-60`)
