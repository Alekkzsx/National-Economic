import cotacoes.ClienteCotacoes;
import cotacoes.ProtocoloCotacoes.DadosCotacoes;
import cotacoes.ServidorCotacoes;
import gestao.ContaFinanceira;
import gestao.MultiplasOperacoesFinanceiras;
import gestao.SGI;
import modelo.AplicacaoFinanceira;
import modelo.DADOSPESSOAIS;
import modelo.OperacaoFinanceira;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * PONTO DE ENTRADA DO PROJETO — ITENS 8 e 9 (Menu CRUD do SGI no terminal).
 *
 * =============================================================================
 * MAPA DO PROJETO (tudo organizado por módulos dentro de src/):
 *   - src/Main.java                                 -> Itens 8 e 9 (este menu CRUD)
 *   - src/modelo/AplicacaoFinanceira.java           -> Item 1 (19 atributos, juros, IOF, IR)
 *   - src/modelo/OperacaoFinanceira.java            -> Item 2 (1 lançamento financeiro)
 *   - src/modelo/DiaSemana.java                     -> Item 3 (fórmula do dia da semana)
 *   - src/modelo/DADOSPESSOAIS.java                 -> Item 5 (nome, CPF e celular)
 *   - src/gestao/MultiplasOperacoesFinanceiras.java -> Item 4 (1 aplicação + até 100 ops)
 *   - src/gestao/ContaFinanceira.java               -> Item 6 (1 cliente + até 50 aplicações)
 *   - src/gestao/SGI.java                           -> Item 7 (até 100 clientes + arquivo)
 *   - src/cotacoes/BancoCentral.java                -> Item 9 (busca Dólar e Euro reais)
 *   - src/cotacoes/ProtocoloCotacoes.java           -> Item 9 (regras de mensagens TCP)
 *   - src/cotacoes/ServidorCotacoes.java            -> Item 9 (servidor TCP + Thread + main)
 *   - src/cotacoes/ClienteCotacoes.java             -> Item 9 (cliente TCP)
 *   - src/testes/ExecutarTestes.java                -> Testes automatizados (Itens 1 a 9)
 * =============================================================================
 *
 * Como compilar e executar:
 *   javac -encoding UTF-8 -d compilado src/Main.java src/modelo/*.java src/gestao/*.java src/cotacoes/*.java
 *   java -cp compilado Main
 */
public class Main {

    private static final SGI sgi = new SGI();
    private static Scanner teclado;

    public static void main(String[] args) {
        teclado = new Scanner(System.in);
        boolean executando = true;

        while (executando) {
            exibirMenu();
            String opcao = lerTextoOpcional("Escolha uma opção: ", "0");

            // Qualquer erro de validação (ex.: CPF inválido, fim de semana) aparece aqui sem fechar o programa
            try {
                switch (opcao) {
                    case "1":  cadastrarCliente(); break;
                    case "2":  consultarCliente(); break;
                    case "3":  listarClientes(); break;
                    case "4":  alterarCliente(); break;
                    case "5":  excluirCliente(); break;
                    case "6":  cadastrarAplicacao(); break;
                    case "7":  consultarAplicacoesCliente(); break;
                    case "8":  listarClientesEAplicacoes(); break;
                    case "9":  lancarOperacao(); break;
                    case "10": consultarSaldoCliente(); break;
                    case "11": consultarSaldoTotalSGI(); break;
                    case "12": consultarExtrato(); break;
                    case "13": atualizarTodasAplicacoes(); break;
                    case "14": consultarCotacoesServidor(); break;
                    case "15": salvarArquivo(); break;
                    case "16": lerArquivo(); break;
                    case "0":  executando = false; break;
                    default:   System.out.println("Opção inválida. Digite um número de 0 a 16.");
                }
            } catch (Exception e) {
                System.out.println("\n[ERRO] " + e.getMessage());
            }
        }

        teclado.close();
        System.out.println("Sistema SGI encerrado. Até logo!");
    }

    private static void exibirMenu() {
        System.out.println("\n==============================================================");
        System.out.println("        SGI - SISTEMA DE GESTÃO DE INVESTIMENTOS");
        System.out.println("==============================================================");
        if (sgi.temCotacoesCarregadas()) {
            System.out.printf("Cotações ativas -> SELICRA: %.2f%% a.a. | CDIR: %.2f%% a.a. | DÓLAR: R$ %.4f | EURO: R$ %.4f%n",
                    sgi.getSelicra(), sgi.getCdir(), sgi.getDolar(), sgi.getEuro());
            System.out.println("--------------------------------------------------------------");
        }
        System.out.println("[Clientes]");
        System.out.println("  1. Cadastrar cliente");
        System.out.println("  2. Consultar dados de um cliente específico");
        System.out.println("  3. Listar clientes");
        System.out.println("  4. Alterar dados de um cliente");
        System.out.println("  5. Excluir cliente");
        System.out.println("[Aplicações e Operações]");
        System.out.println("  6. Cadastrar aplicação financeira para um cliente");
        System.out.println("  7. Consultar aplicações de um cliente específico");
        System.out.println("  8. Listar clientes e suas aplicações");
        System.out.println("  9. Cadastrar lançamento de operação financeira (depósito/resgate)");
        System.out.println("[Saldos, Extratos e Atualização]");
        System.out.println(" 10. Consultar saldo de um cliente específico");
        System.out.println(" 11. Consultar saldo total do SGI");
        System.out.println(" 12. Consultar extrato (últimos 30 dias ou entre datas)");
        System.out.println(" 13. Atualizar valores de todas as aplicações (segunda a sexta)");
        System.out.println("[Cotações (Item 9) e Arquivos]");
        System.out.println(" 14. Consultar cotações no servidor (SELICRA, CDIR, DÓLAR, EURO)");
        System.out.println(" 15. Armazenar (salvar) dados em arquivo");
        System.out.println(" 16. Ler dados de arquivo");
        System.out.println("  0. Sair");
        System.out.println("==============================================================");
    }

    // -------------------------------------------------------------------------
    // [1 a 5] Clientes
    // -------------------------------------------------------------------------

    private static void cadastrarCliente() {
        System.out.println("\n--- Cadastrar Cliente ---");
        String nome = lerTexto("Nome completo: ");
        String cpf = lerTexto("CPF (somente números ou 000.000.000-00): ");
        String celular = lerTextoOpcional("Celular com DDD (Enter para pular): ", "");
        int agencia = lerInteiro("Número da agência: ", 1, Integer.MAX_VALUE);
        int conta = lerInteiro("Número da conta: ", 1, Integer.MAX_VALUE);

        DADOSPESSOAIS dados = new DADOSPESSOAIS(nome, cpf, celular);
        sgi.setCadastro(dados, agencia, conta);
        System.out.println("Cliente cadastrado com sucesso!");
    }

    private static void consultarCliente() {
        System.out.println("\n--- Consultar Cliente ---");
        ContaFinanceira conta = sgi.buscarContaPorCpf(lerTexto("CPF do cliente: "));
        if (conta == null) {
            System.out.println("Cliente não encontrado.");
            return;
        }
        System.out.println(conta);
    }

    private static void listarClientes() {
        System.out.println("\n--- Lista de Clientes ---");
        List<ContaFinanceira> contas = sgi.getContas();
        if (contas.isEmpty()) {
            System.out.println("Nenhum cliente cadastrado.");
            return;
        }
        for (int i = 0; i < contas.size(); i++) {
            System.out.println((i + 1) + ") " + contas.get(i));
        }
    }

    private static void alterarCliente() {
        System.out.println("\n--- Alterar Dados do Cliente ---");
        String cpf = lerTexto("CPF do cliente: ");
        ContaFinanceira conta = sgi.buscarContaPorCpf(cpf);
        if (conta == null) {
            System.out.println("Cliente não encontrado.");
            return;
        }
        System.out.println("Dados atuais: " + conta.getDadosPessoais());
        String novoNome = lerTexto("Novo nome: ");
        String novoCelular = lerTextoOpcional("Novo celular com DDD (Enter para vazio): ", "");
        sgi.alterarDadosCliente(cpf, novoNome, novoCelular);
        System.out.println("Dados atualizados com sucesso!");
    }

    private static void excluirCliente() {
        System.out.println("\n--- Excluir Cliente ---");
        if (sgi.removerCliente(lerTexto("CPF do cliente a excluir: "))) {
            System.out.println("Cliente removido com sucesso.");
        } else {
            System.out.println("Cliente não encontrado.");
        }
    }

    // -------------------------------------------------------------------------
    // [6 a 9] Aplicações e Operações Financeiras
    // -------------------------------------------------------------------------

    private static void cadastrarAplicacao() {
        System.out.println("\n--- Cadastrar Aplicação Financeira ---");
        String cpf = lerTexto("CPF do cliente: ");
        if (sgi.buscarContaPorCpf(cpf) == null) {
            System.out.println("Cliente não encontrado.");
            return;
        }

        String nome = lerTexto("Nome da aplicação (ex.: CDB Rapidópolis): ");
        String numero = lerTexto("Número único da aplicação (ex.: APP-01): ");
        double valorReais = lerValorEmReais("Valor inicial aplicado");
        double taxaMensal = lerTaxaMensalEscolhida();

        System.out.println("Tipo de rendimento: 0=Diário, 1=Mensal(30d), 2=Trimestral(90d), 3=Semestral(180d), 4=Anual(365d), 5=No prazo");
        int tipoRend = lerInteiro("Tipo de rendimento (0 a 5): ", 0, 5);
        int vencimento = lerInteiro("Vencimento em dias (0 = sem vencimento): ", 0, 36500);
        int permanencia = lerInteiro("Permanência mínima em dias (0 = sem carência): ", 0, 36500);

        System.out.println("Tipo de resgate: 0=Diário, 1=Mensal(30d), 2=Trimestral(90d), 3=Semestral(180d), 4=Anual(365d)");
        int tipoResg = lerInteiro("Tipo de resgate (0 a 4): ", 0, 4);

        System.out.println("IOF: 0=Isento, 1=3.5% até 30 dias, 2=3.5% sempre");
        int iof = lerInteiro("IOF (0 a 2): ", 0, 2);

        System.out.println("Imposto de Renda: 0=Isento, 1=Tabela Regressiva");
        int tipoIR = lerInteiro("IR (0 ou 1): ", 0, 1);

        LocalDate dataCadastro = lerData("Data de cadastro");

        AplicacaoFinanceira app = new AplicacaoFinanceira(
                nome, numero, valorReais, taxaMensal,
                tipoRend, vencimento, permanencia, tipoResg, iof, tipoIR, dataCadastro);

        sgi.cadastrarAplicacao(cpf, app);
        System.out.println("Aplicação cadastrada com sucesso!");
        System.out.println("Resumo: " + app);
    }

    private static void consultarAplicacoesCliente() {
        System.out.println("\n--- Aplicações de um Cliente ---");
        ContaFinanceira conta = sgi.buscarContaPorCpf(lerTexto("CPF do cliente: "));
        if (conta == null) {
            System.out.println("Cliente não encontrado.");
            return;
        }
        System.out.println(conta.getRelatorioSaldo());
    }

    private static void listarClientesEAplicacoes() {
        System.out.println("\n--- Clientes e suas Aplicações ---");
        List<ContaFinanceira> contas = sgi.getContas();
        if (contas.isEmpty()) {
            System.out.println("Nenhum cliente cadastrado.");
            return;
        }
        for (ContaFinanceira conta : contas) {
            System.out.println(conta.getRelatorioSaldo());
        }
    }

    private static void lancarOperacao() {
        System.out.println("\n--- Cadastrar Operação Financeira ---");
        String cpf = lerTexto("CPF do cliente: ");
        ContaFinanceira conta = sgi.buscarContaPorCpf(cpf);
        if (conta == null) {
            System.out.println("Cliente não encontrado.");
            return;
        }
        String numeroApp = lerTexto("Número da aplicação: ");
        MultiplasOperacoesFinanceiras fluxo = conta.buscarAplicacao(numeroApp);
        if (fluxo == null) {
            System.out.println("Aplicação não encontrada para este cliente.");
            return;
        }

        int tipoOp = lerInteiro("Tipo (1 = Depósito, 2 = Resgate): ", 1, 2);
        String tipo = (tipoOp == 1) ? OperacaoFinanceira.TIPO_DEPOSITO : OperacaoFinanceira.TIPO_RESGATE;
        LocalDate data = lerData("Data da operação");
        double valorReais = lerValorEmReais("Valor da operação");
        String descricao = lerTexto("Descrição da operação: ");

        OperacaoFinanceira op = new OperacaoFinanceira(
                data.getDayOfMonth(), data.getMonthValue(), data.getYear(),
                valorReais, descricao, tipo);

        sgi.lancarOperacao(cpf, numeroApp, op);
        System.out.println("Operação registrada com sucesso!");
        System.out.println("Novo estado: " + fluxo.getAplicacao());
    }

    // -------------------------------------------------------------------------
    // [10 a 13] Saldos, Extratos e Atualização (segunda a sexta)
    // -------------------------------------------------------------------------

    private static void consultarSaldoCliente() {
        System.out.println("\n--- Saldo de um Cliente ---");
        ContaFinanceira conta = sgi.buscarContaPorCpf(lerTexto("CPF do cliente: "));
        if (conta == null) {
            System.out.println("Cliente não encontrado.");
            return;
        }
        System.out.println(conta.getRelatorioSaldo());
        exibirEquivalenciaCambial(conta.getSaldo());
    }

    private static void consultarSaldoTotalSGI() {
        System.out.println("\n" + sgi.getRelatorioSaldo());
        exibirEquivalenciaCambial(sgi.getSaldo());
    }

    private static void consultarExtrato() {
        System.out.println("\n--- Consultar Extrato ---");
        int escopo = lerInteiro("Escopo (1 = Um cliente, 2 = SGI inteiro): ", 1, 2);
        int periodo = lerInteiro("Período (1 = Últimos 30 dias, 2 = Entre duas datas): ", 1, 2);

        LocalDate inicio = null;
        LocalDate fim = null;
        if (periodo == 2) {
            inicio = lerData("Data inicial");
            fim = lerData("Data final");
        }

        if (escopo == 1) {
            ContaFinanceira conta = sgi.buscarContaPorCpf(lerTexto("CPF do cliente: "));
            if (conta == null) {
                System.out.println("Cliente não encontrado.");
                return;
            }
            System.out.println(periodo == 1 ? conta.getExtrato() : conta.getExtrato(inicio, fim));
        } else {
            System.out.println(periodo == 1 ? sgi.getExtrato() : sgi.getExtrato(inicio, fim));
        }
    }

    private static void atualizarTodasAplicacoes() {
        System.out.println("\n--- Atualizar Valores de Todas as Aplicações ---");
        LocalDate data = lerData("Data da atualização (segunda a sexta)");
        sgi.atualizarAplicacao(data);
        System.out.printf("Todas as aplicações foram atualizadas! Saldo total líquido: R$ %.2f%n", sgi.getSaldo());
    }

    // -------------------------------------------------------------------------
    // [14 a 16] Cotações do Servidor (Item 9) e Arquivos
    // -------------------------------------------------------------------------

    private static void consultarCotacoesServidor() throws IOException {
        System.out.println("\n--- Consultar Cotações no Servidor (Item 9) ---");
        String host = lerTextoOpcional("Host [Enter = localhost]: ", "localhost");
        String txtPorta = lerTextoOpcional("Porta [Enter = 5050]: ", String.valueOf(ServidorCotacoes.PORTA_PADRAO));
        int porta = Integer.parseInt(txtPorta);

        System.out.println("Consulta: 1=Carregar TODAS no SGI [Enter] | 2=Só SELICRA | 3=Só CDIR | 4=Só DÓLAR | 5=Só EURO");
        String escolha = lerTextoOpcional("Opção [Enter = 1]: ", "1");

        ClienteCotacoes cliente = new ClienteCotacoes(host, porta);
        switch (escolha) {
            case "2":
                System.out.printf("SELICRA: %.2f%% a.a.%n", cliente.consultarSelicra());
                break;
            case "3":
                System.out.printf("CDIR: %.2f%% a.a.%n", cliente.consultarCdir());
                break;
            case "4":
                System.out.printf("DÓLAR: R$ %.4f%n", cliente.consultarDolar());
                break;
            case "5":
                System.out.printf("EURO: R$ %.4f%n", cliente.consultarEuro());
                break;
            default:
                DadosCotacoes dados = cliente.consultarTodas();
                sgi.definirCotacoes(dados.getSelicra(), dados.getCdir(), dados.getDolar(), dados.getEuro());
                System.out.println("\nCotações carregadas com sucesso!");
                System.out.println("  " + dados);
                System.out.printf("  Equivalente mensal -> SELICRA: %.4f%%/mês | CDIR: %.4f%%/mês%n",
                        SGI.converterTaxaAnualParaMensal(dados.getSelicra()),
                        SGI.converterTaxaAnualParaMensal(dados.getCdir()));
                break;
        }
    }

    private static void salvarArquivo() throws IOException {
        System.out.println("\n--- Salvar Dados em Arquivo ---");
        String caminho = lerTextoOpcional("Arquivo [Enter = " + SGI.ARQUIVO_PADRAO + "]: ", SGI.ARQUIVO_PADRAO);
        sgi.arquivoSalvarDados(caminho);
        System.out.println("Dados salvos com sucesso em: " + caminho);
    }

    private static void lerArquivo() throws IOException {
        System.out.println("\n--- Ler Dados de Arquivo ---");
        String caminho = lerTextoOpcional("Arquivo [Enter = " + SGI.ARQUIVO_PADRAO + "]: ", SGI.ARQUIVO_PADRAO);
        sgi.arquivoLerDados(caminho);
        System.out.println("Dados carregados com sucesso! " + sgi);
    }

    // -------------------------------------------------------------------------
    // Auxiliares de cotações (SELICRA, CDIR, DÓLAR e EURO)
    // -------------------------------------------------------------------------

    private static double lerTaxaMensalEscolhida() {
        if (!sgi.temCotacoesCarregadas()) {
            return lerDecimal("Taxa mensal (%, ex.: 1.0 para 1% ao mês): ");
        }
        System.out.printf("Origem da taxa:%n  1. Digitar manualmente%n  2. SELICRA (%.2f%% a.a. = %.4f%%/mês)%n  3. CDIR (%.2f%% a.a. = %.4f%%/mês)%n",
                sgi.getSelicra(), SGI.converterTaxaAnualParaMensal(sgi.getSelicra()),
                sgi.getCdir(), SGI.converterTaxaAnualParaMensal(sgi.getCdir()));
        int escolha = lerInteiro("Escolha (1 a 3): ", 1, 3);
        if (escolha == 2) return SGI.converterTaxaAnualParaMensal(sgi.getSelicra());
        if (escolha == 3) return SGI.converterTaxaAnualParaMensal(sgi.getCdir());
        return lerDecimal("Taxa mensal (%, ex.: 1.0 para 1% ao mês): ");
    }

    private static double lerValorEmReais(String rotulo) {
        if (!sgi.temCotacoesCarregadas()) {
            return lerDecimal(rotulo + " em R$: ");
        }
        System.out.printf("Moeda para '%s': 1 = Reais (R$) | 2 = Dólar (R$ %.4f) | 3 = Euro (R$ %.4f)%n",
                rotulo, sgi.getDolar(), sgi.getEuro());
        int moeda = lerInteiro("Moeda (1 a 3): ", 1, 3);
        double quantia = lerDecimal("Valor na moeda escolhida: ");
        if (moeda == 2) {
            double reais = AplicacaoFinanceira.arredondar(quantia * sgi.getDolar());
            System.out.printf("  -> USD %.2f convertido para R$ %.2f%n", quantia, reais);
            return reais;
        }
        if (moeda == 3) {
            double reais = AplicacaoFinanceira.arredondar(quantia * sgi.getEuro());
            System.out.printf("  -> EUR %.2f convertido para R$ %.2f%n", quantia, reais);
            return reais;
        }
        return quantia;
    }

    private static void exibirEquivalenciaCambial(double reais) {
        if (sgi.temCotacoesCarregadas()) {
            System.out.printf("  Equivalência cambial -> Dólar: USD %.2f | Euro: EUR %.2f%n",
                    reais / sgi.getDolar(), reais / sgi.getEuro());
        }
    }

    // -------------------------------------------------------------------------
    // Auxiliares simples de leitura do teclado (evitam repetir try/catch)
    // -------------------------------------------------------------------------

    private static String lerTexto(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            if (!teclado.hasNextLine()) return "";
            String texto = teclado.nextLine().trim();
            if (!texto.isEmpty()) return texto;
            System.out.println("  Campo obrigatório. Tente novamente.");
        }
    }

    private static String lerTextoOpcional(String mensagem, String padrao) {
        System.out.print(mensagem);
        if (!teclado.hasNextLine()) return padrao;
        String texto = teclado.nextLine().trim();
        return texto.isEmpty() ? padrao : texto;
    }

    private static int lerInteiro(String mensagem, int min, int max) {
        while (true) {
            try {
                int valor = Integer.parseInt(lerTexto(mensagem));
                if (valor >= min && valor <= max) return valor;
                System.out.println("  Digite um número entre " + min + " e " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  Número inteiro inválido.");
            }
        }
    }

    private static double lerDecimal(String mensagem) {
        while (true) {
            try {
                return Double.parseDouble(lerTexto(mensagem).replace(",", "."));
            } catch (NumberFormatException e) {
                System.out.println("  Número inválido (ex.: 1000.50 ou 1000,50).");
            }
        }
    }

    private static LocalDate lerData(String mensagem) {
        LocalDate hoje = LocalDate.now();
        String hojeTexto = String.format("%02d/%02d/%04d",
                hoje.getDayOfMonth(), hoje.getMonthValue(), hoje.getYear());
        while (true) {
            String entrada = lerTextoOpcional(mensagem + " [dd/MM/aaaa, Enter = " + hojeTexto + "]: ", "");
            if (entrada.isEmpty()) return hoje;
            try {
                String[] partes = entrada.split("/");
                int dia = Integer.parseInt(partes[0]);
                int mes = Integer.parseInt(partes[1]);
                int ano = Integer.parseInt(partes[2]);
                return LocalDate.of(ano, mes, dia);
            } catch (Exception e) {
                System.out.println("  Data inválida! Use dd/MM/aaaa (ex.: 15/04/2026).");
            }
        }
    }
}
