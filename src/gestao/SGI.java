package gestao;

import modelo.AplicacaoFinanceira;
import modelo.DADOSPESSOAIS;
import modelo.DiaSemana;
import modelo.OperacaoFinanceira;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * ITEM 7 — SGI (Sistema para Gestão de Investimento).
 *
 * Gerencia até 100 clientes (ContaFinanceira — Item 6), suas aplicações e operações,
 * além de guardar as cotações vindas do servidor do Item 9 (SELICRA, CDIR, DOLAR e EURO).
 *
 * Classe passível de herança.
 */
public class SGI {

    public static final int LIMITE_CLIENTES = 100;
    public static final String ARQUIVO_PADRAO = "dados/sgi_dados.txt";

    // Atributo obrigatório do Item 7: lista de até 100 contas financeiras
    private List<ContaFinanceira> contas = new ArrayList<>();

    // Cotações recebidas do servidor do Item 9 (para usar nas operações do CRUD)
    private double selicra = 0.0; // % ao ano
    private double cdir = 0.0;    // % ao ano
    private double dolar = 0.0;   // R$
    private double euro = 0.0;    // R$
    private boolean cotacoesCarregadas = false;

    public SGI() {
    }

    // Cadastro e CRUD de clientes, aplicações e operações ---------------------

    /** Cadastra um cliente validando limite de 100, CPF único e números únicos de aplicação. */
    public void setCadastro(ContaFinanceira conta) {
        if (conta == null || conta.getDadosPessoais() == null) {
            throw new IllegalArgumentException("A conta financeira é obrigatória.");
        }
        if (this.contas.size() >= LIMITE_CLIENTES) {
            throw new IllegalStateException("Limite máximo de 100 clientes atingido.");
        }
        String cpf = conta.getDadosPessoais().getCpf();
        if (buscarContaPorCpf(cpf) != null) {
            throw new IllegalArgumentException("Já existe um cliente cadastrado com o CPF: " + cpf);
        }
        for (MultiplasOperacoesFinanceiras fluxo : conta.getAplicacoes()) {
            if (existeNumeroAplicacao(fluxo.getAplicacao().getNumeroAplicacao())) {
                throw new IllegalArgumentException(
                        "Número de aplicação já existe no SGI: " + fluxo.getAplicacao().getNumeroAplicacao());
            }
        }
        this.contas.add(conta);
    }

    /** Atalho: cria a ContaFinanceira e já cadastra no SGI. */
    public ContaFinanceira setCadastro(DADOSPESSOAIS dados, int agencia, int conta) {
        ContaFinanceira nova = new ContaFinanceira(dados, agencia, conta);
        setCadastro(nova);
        return nova;
    }

    /** Busca cliente pelo CPF (aceita com ou sem pontuação). Retorna null se não achar. */
    public ContaFinanceira buscarContaPorCpf(String cpf) {
        String cpfLimpo = DADOSPESSOAIS.apenasDigitos(cpf);
        for (ContaFinanceira conta : contas) {
            if (cpfLimpo.equals(conta.getDadosPessoais().getCpf())) {
                return conta;
            }
        }
        return null;
    }

    public void alterarDadosCliente(String cpf, String novoNome, String novoCelular) {
        ContaFinanceira conta = exigirConta(cpf);
        conta.getDadosPessoais().alterarDados(novoNome, novoCelular);
    }

    public boolean removerCliente(String cpf) {
        ContaFinanceira conta = buscarContaPorCpf(cpf);
        return conta != null && contas.remove(conta);
    }

    /** Confere se algum cliente do SGI já usa este número de aplicação (valor único). */
    public boolean existeNumeroAplicacao(String numero) {
        if (numero == null) return false;
        for (ContaFinanceira conta : contas) {
            if (conta.buscarAplicacao(numero) != null) {
                return true;
            }
        }
        return false;
    }

    /** Cadastra uma nova aplicação para o cliente do CPF informado. */
    public MultiplasOperacoesFinanceiras cadastrarAplicacao(String cpf, AplicacaoFinanceira aplicacao) {
        ContaFinanceira conta = exigirConta(cpf);
        if (aplicacao == null) {
            throw new IllegalArgumentException("A aplicação é obrigatória.");
        }
        if (existeNumeroAplicacao(aplicacao.getNumeroAplicacao())) {
            throw new IllegalArgumentException("Já existe aplicação com o número: " + aplicacao.getNumeroAplicacao());
        }
        return conta.adicionarAplicacao(aplicacao);
    }

    /** Lança depósito ou resgate em uma aplicação específica de um cliente. */
    public void lancarOperacao(String cpf, String numeroAplicacao, OperacaoFinanceira operacao) {
        ContaFinanceira conta = exigirConta(cpf);
        MultiplasOperacoesFinanceiras fluxo = conta.buscarAplicacao(numeroAplicacao);
        if (fluxo == null) {
            throw new IllegalArgumentException("Aplicação não encontrada: " + numeroAplicacao);
        }
        fluxo.adicionarOperacao(operacao);
    }

    private ContaFinanceira exigirConta(String cpf) {
        ContaFinanceira conta = buscarContaPorCpf(cpf);
        if (conta == null) {
            throw new IllegalArgumentException("Cliente não encontrado para o CPF informado.");
        }
        return conta;
    }

    // Atualização global de todas as aplicações (somente seg a sex) -----------

    public void atualizarAplicacao(int dia, int mes, int ano) {
        atualizarAplicacao(LocalDate.of(ano, mes, dia));
    }

    /** Atualiza todas as aplicações de todos os clientes (delegando para Item 6 -> Item 4). */
    public void atualizarAplicacao(LocalDate data) {
        if (data == null) {
            throw new IllegalArgumentException("A data de atualização é obrigatória.");
        }
        if (!DiaSemana.ehDiaUtil(data)) {
            throw new IllegalArgumentException(
                    "As aplicações só podem ser atualizadas de segunda a sexta-feira. Data: "
                            + new DiaSemana(data));
        }
        for (ContaFinanceira conta : contas) {
            conta.atualizarAplicacao(data);
        }
    }

    // Extratos (Polimorfismo: 30 dias ou entre datas) e Saldos ----------------

    /** Extrato geral dos ÚLTIMOS 30 DIAS (individual por cliente/aplicação + total). */
    public String getExtrato() {
        LocalDate fim = LocalDate.now();
        LocalDate inicio = fim.minusDays(29);
        return getExtrato(inicio, fim);
    }

    /** Polimorfismo: extrato geral entre duas datas (LocalDate). */
    public String getExtrato(LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null || inicio.isAfter(fim)) {
            throw new IllegalArgumentException("Período de datas inválido.");
        }
        StringBuilder texto = new StringBuilder();
        texto.append("############################################################\n");
        texto.append("EXTRATO GERAL DO SGI\n");
        texto.append("############################################################\n");

        if (contas.isEmpty()) {
            texto.append("Nenhum cliente cadastrado.\n");
        } else {
            for (ContaFinanceira conta : contas) {
                texto.append(conta.getExtrato(inicio, fim)).append("\n");
            }
        }
        texto.append(String.format("SALDO TOTAL CONSOLIDADO DO SGI: R$ %.2f\n", getSaldo()));
        return texto.toString();
    }

    /** Polimorfismo: extrato geral entre duas datas informadas como (dia, mês, ano). */
    public String getExtrato(int dIni, int mIni, int aIni, int dFim, int mFim, int aFim) {
        return getExtrato(LocalDate.of(aIni, mIni, dIni), LocalDate.of(aFim, mFim, dFim));
    }

    /** Retorna o saldo líquido total somando todos os clientes. */
    public double getSaldo() {
        double total = 0.0;
        for (ContaFinanceira conta : contas) {
            total += conta.getSaldo();
        }
        return AplicacaoFinanceira.arredondar(total);
    }

    /** Polimorfismo: retorna o saldo líquido individual de um cliente específico pelo CPF. */
    public double getSaldo(String cpf) {
        return exigirConta(cpf).getSaldo();
    }

    /** Mostra o saldo individual de cada cliente/aplicação e o total geral. */
    public String getRelatorioSaldo() {
        StringBuilder texto = new StringBuilder();
        texto.append("========== SALDO GERAL DO SGI ==========\n");
        if (contas.isEmpty()) {
            texto.append("Nenhum cliente cadastrado.\n");
        } else {
            for (ContaFinanceira conta : contas) {
                texto.append(conta.getRelatorioSaldo()).append("\n");
            }
        }
        texto.append(String.format("TOTAL GERAL DO SISTEMA (LÍQUIDO): R$ %.2f\n", getSaldo()));
        return texto.toString();
    }

    // Salvar e Ler TODOS os dados do SGI em arquivo texto (Item 7.2) ----------

    /** Salva todos os clientes, aplicações e operações em arquivo .txt legível. */
    public void arquivoSalvarDados(String caminhoArquivo) throws IOException {
        File arquivo = new File(caminhoArquivo);
        if (arquivo.getParentFile() != null) {
            arquivo.getParentFile().mkdirs(); // cria pasta "dados/" automaticamente
        }
        try (PrintWriter escritor = new PrintWriter(new FileWriter(arquivo, StandardCharsets.UTF_8))) {
            escritor.println("# SGI - SISTEMA DE GESTAO DE INVESTIMENTOS");
            for (ContaFinanceira conta : contas) {
                conta.escreverNoArquivo(escritor);
            }
        }
    }

    /** Lê o arquivo .txt e restaura todos os clientes, aplicações e operações. */
    public void arquivoLerDados(String caminhoArquivo) throws IOException {
        List<ContaFinanceira> lidas = new ArrayList<>();
        ContaFinanceira contaAtual = null;
        MultiplasOperacoesFinanceiras fluxoAtual = null;

        try (BufferedReader leitor = new BufferedReader(new FileReader(caminhoArquivo, StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                linha = linha.trim();
                if (linha.isEmpty() || linha.startsWith("#")) {
                    continue;
                }
                if (linha.startsWith("CLIENTE;")) {
                    if (lidas.size() >= LIMITE_CLIENTES) {
                        throw new IllegalStateException("Arquivo excede o limite de 100 clientes.");
                    }
                    contaAtual = ContaFinanceira.fromLinhaArquivo(linha);
                    lidas.add(contaAtual);
                    fluxoAtual = null;
                } else if (linha.startsWith("APLICACAO;")) {
                    if (contaAtual == null) throw new IOException("Aplicação encontrada antes de um cliente.");
                    fluxoAtual = contaAtual.adicionarAplicacao(AplicacaoFinanceira.fromLinhaArquivo(linha));
                } else if (linha.startsWith("OPERACAO;")) {
                    if (fluxoAtual == null) throw new IOException("Operação encontrada antes de uma aplicação.");
                    fluxoAtual.adicionarOperacaoRestaurada(OperacaoFinanceira.fromLinhaArquivo(linha));
                }
            }
        }
        this.contas = lidas;
    }

    // Cotações do Item 9 (SELICRA, CDIR, DOLAR e EURO) ------------------------

    public void definirCotacoes(double selicra, double cdir, double dolar, double euro) {
        if (selicra < 0 || cdir < 0 || dolar <= 0 || euro <= 0) {
            throw new IllegalArgumentException("Valores de cotação inválidos.");
        }
        this.selicra = selicra;
        this.cdir = cdir;
        this.dolar = dolar;
        this.euro = euro;
        this.cotacoesCarregadas = true;
    }

    public boolean temCotacoesCarregadas() { return cotacoesCarregadas; }
    public double getSelicra() { return selicra; }
    public double getCdir() { return cdir; }
    public double getDolar() { return dolar; }
    public double getEuro() { return euro; }

    /** Converte taxa anual (% a.a., como SELICRA ou CDIR) para mensal (% a.m.). */
    public static double converterTaxaAnualParaMensal(double taxaAnual) {
        return taxaAnual / 12.0;
    }

    // Getters e Setters da lista de clientes ----------------------------------

    public List<ContaFinanceira> getContas() { return new ArrayList<>(contas); }
    public void setContas(List<ContaFinanceira> lista) {
        if (lista == null || lista.size() > LIMITE_CLIENTES) {
            throw new IllegalArgumentException("Lista inválida ou acima de 100 clientes.");
        }
        this.contas = new ArrayList<>(lista);
    }

    public int getQuantidadeClientes() { return contas.size(); }

    @Override
    public String toString() {
        return String.format("SGI | Clientes: %d/%d | Saldo Total: R$ %.2f",
                contas.size(), LIMITE_CLIENTES, getSaldo());
    }
}
