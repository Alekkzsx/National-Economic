# National Economic — SGI (Sistema de Gestão de Investimentos)

Sistema completo de gestão de investimentos implementado em **Java SE puro** (zero bibliotecas externas, zero frameworks, zero valores mockados), estruturado com código simples, direto e didático para fácil leitura e manutenção.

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
- **Rodar em 2 terminais separados** (servidor e cliente em processos independentes):
  ```bash
  # Terminal 1 — Servidor de Cotações (porta, SELICRA, CDIR)
  java -cp compilado servidor.ServidorCotacoes 5050 10.50 10.40

  # Terminal 2 — SGI (detecta o servidor já aberto na porta 5050 e conecta via TCP)
  java -cp compilado Main
  ```
- **Rodar todos os testes automatizados:**
  ```bash
  ./executar_testes.sh
  ```

---

## Estrutura do Projeto (Tudo em `src/`)

```text
National-Economic/
├── README.md                                  # Guia de uso e visão geral da arquitetura
├── executar_testes.sh                         # Compila tudo com -Xlint:all -Werror e roda testes
├── dados/                                     # Criada ao salvar arquivos .txt do SGI
└── src/
    ├── Main.java                              # Inicia servidor TCP + abre MenuCRUD + encerra limpo
    │
    ├── aplicacao/                             # Aplicações, Operações e Calendário
    │   ├── AplicacaoFinanceira.java           # Investimento (taxas 30d, juros, IOF, IR, prazos)
    │   ├── OperacaoFinanceira.java            # 1 lançamento financeiro (depósito ou resgate)
    │   ├── DiaSemana.java                     # Cálculo do dia da semana (0=Sábado..6=Sexta)
    │   └── FluxoAplicacao.java                # 1 aplicação + até 100 operações financeiras
    │
    ├── cliente/                               # Dados Pessoais e Conta do Cliente
    │   ├── DADOSPESSOAIS.java                 # Nome, CPF validado (módulo 11) e celular
    │   └── ContaCliente.java                  # 1 cliente + agência/conta + até 50 aplicações
    │
    ├── sistema/                               # SGI e Menu CRUD no Terminal
    │   ├── SGI.java                           # Até 100 clientes, saldos, extratos e arquivo
    │   ├── MenuCRUD.java                      # Menu interativo com 16 opções + cotações
    │   └── Teclado.java                       # Auxiliar simples para ler texto, número e data
    │
    ├── servidor/                              # Cliente/Servidor TCP + Banco Central Real
    │   ├── ApiBancoCentral.java               # Busca Dólar e Euro REAIS no BCB (sem regex)
    │   ├── Protocolo.java                     # Comandos: SELICRA, CDIR, DOLAR, EURO, TODAS
    │   ├── ServidorCotacoes.java              # Servidor TCP multithread (extends Thread)
    │   └── ClienteCotacoes.java               # Cliente TCP (Socket) que consulta o servidor
    │
    └── testes/                                # Testes automatizados (1 arquivo por classe)
        ├── RodarTestes.java
        ├── TesteAplicacao.java
        ├── TesteOperacao.java
        ├── TesteDiaSemana.java
        ├── TesteFluxoAplicacao.java
        ├── TesteDadosPessoais.java
        ├── TesteContaCliente.java
        ├── TesteSGI.java
        └── TesteServidorCliente.java
```

---

## Arquitetura e Conceitos de POO Aplicados

| Conceito de POO | Onde encontrar no código |
|---|---|
| **Classe, Atributos e Encapsulamento** | `AplicacaoFinanceira` (19 atributos privados + getters/setters validados), `DADOSPESSOAIS`, `OperacaoFinanceira` |
| **Herança (`extends`)** | `ServidorCotacoes.ThreadAceitar extends Thread`, `ServidorCotacoes.ThreadAtendimento extends Thread`, `TesteAplicacao.AplicacaoIsenta extends AplicacaoFinanceira` (todas as classes de domínio são abertas à herança) |
| **Sobreposição de Métodos (`@Override`)** | `@Override run()` nas `Thread`s do `ServidorCotacoes`, `@Override toString()` em todas as classes de domínio, `@Override calcularValorIOF()` e `calcularValorIR()` em `AplicacaoIsenta` |
| **Polimorfismo (Sobrecarga)** | `DiaSemana.calcularDiaSemana(...)` (3 versões), `AplicacaoFinanceira.setCadastro(...)` e `atualizarSaldo(...)`, `OperacaoFinanceira.setCadastro(...)`, `FluxoAplicacao.getExtrato(...)`, `DADOSPESSOAIS.cadastrarDados(...)` e `alterarDados(...)`, `ContaCliente.getSaldo(...)` e `getExtrato(...)`, `SGI.getSaldo(...)` e `getExtrato(...)` |
| **Composição** | `SGI` (até 100 `ContaCliente`) → `ContaCliente` (`DADOSPESSOAIS` + até 50 `FluxoAplicacao`) → `FluxoAplicacao` (`AplicacaoFinanceira` + até 100 `OperacaoFinanceira` + `DiaSemana`) |
| **CRUD Completo** | `MenuCRUD.java` (opções 1 a 16) + `SGI.java` (cadastrar, consultar, listar, alterar, excluir, lançar operações, atualizar, extratos e saldos) |
| **Persistência em Arquivo** | `arquivoSalvarDados` e `arquivoLerDados` em `FluxoAplicacao`, `ContaCliente` e `SGI` usando texto simples separado por `;` |
| **Servidor de Serviços + Protocolo + Thread** | `ServidorCotacoes.java` (`ServerSocket` + `ThreadAceitar` + `ThreadAtendimento`), `ClienteCotacoes.java` (`Socket`), `Protocolo.java` (`SELICRA`, `CDIR`, `DOLAR`, `EURO`, `TODAS`), `ApiBancoCentral.java` (API PTAX real) |

---

## CPFs Válidos para Testes

Como `DADOSPESSOAIS` aplica a validação oficial da Receita Federal (módulo 11), você pode usar estes CPFs fictícios matematicamente válidos ao testar o sistema:
- `52998224725` (`529.982.247-25`)
- `11144477735` (`111.444.777-35`)
- `71428793860` (`714.287.938-60`)
