package sistema;

import aplicacao.AplicacaoFinanceira;
import aplicacao.DiaSemana;
import aplicacao.FluxoAplicacao;
import aplicacao.OperacaoFinanceira;
import cliente.ContaCliente;
import cliente.DADOSPESSOAIS;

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
 * ITEM 7 — SGI (Sistema de Gestão de Investimentos): gerencia até 100 clientes e suas aplicações.
 *
 * IMPORTANTE: O nome desta classe ("SGI") foi mantido exatamente como exigido
 * no enunciado oficial da atividade.
 *
 * O que o SGI faz:
 *   - Guarda até 100 ContaCliente (Item 6), garantindo CPF e número de aplicação únicos no sistema.
 *   - Oferece operações CRUD completas (cadastrar, consultar, alterar, excluir).
 *   - Atualiza todas as aplicações de segunda a sexta (usando DiaSemana do Item 3).
 *   - Gera extratos (30 dias ou entre datas) e saldos (individual ou total do SGI).
 *   - Salva e lê tudo em arquivo texto (dados/sgi_dados.txt).
 *   - Guarda as cotações (SELICRA, CDIR, Dólar e Euro) recebidas do servidor (Item 9).
 *
 * Classe passível de herança (não é final).
 */
public class SGI {

    // =========================================================================
    // 1. CONSTANTES
    // =========================================================================
    public static final int LIMITE_CLIENTES = 100;
    public static final String ARQUIVO_PADRAO = "dados/sgi_dados.txt";

    // =========================================================================
    // 2. ATRIBUTOS
    // =========================================================================
    private final List<ContaCliente> contas = new ArrayList<>();

    // Cotações recebidas via TCP do ServidorCotacoes (Item 9)
    private double selicra = 0.0;
    private double cdir = 0.0;
    private double dolar = 0.0;
    private double euro = 0.0;
    private boolean cotacoesCarregadas = false;

    // =========================================================================
    // 3. CONSTRUTOR
    // =========================================================================

    /** Cria um SGI vazio pronto para receber até 100 clientes. */
    public SGI() {
    }

    // =========================================================================
    // 4. REGRAS PRINCIPAIS (CRUD de clientes, aplicações, operações, saldos, extratos)
    // =========================================================================

    /** Cadastra uma nova conta de cliente respeitando o limite de 100 clientes e unicidade de CPF. */
    public void setCadastro(ContaCliente conta) {
        if (conta == null) {
            throw new IllegalArgumentException("A conta do cliente é obrigatória.");
        }
        if (contas.size() >= LIMITE_CLIENTES) {
            throw new IllegalStateException("Limite máximo de " + LIMITE_CLIENTES + " clientes no SGI atingido.");
        }
        String cpf = conta.getDadosPessoais().getCpf();
        if (buscarContaPorCpf(cpf) != null) {
            throw new IllegalArgumentException("Já existe cliente cadastrado com o CPF: " + conta.getDadosPessoais().getCpfFormatado());
        }

        // Garante que nenhum número de aplicação desta conta já existe em outro cliente
        List<FluxoAplicacao> listaApps = conta.getAplicacoes();
        for (int i = 0; i < listaApps.size(); i++) {
            String numero = listaApps.get(i).getAplicacao().getNumeroAplicacao();
            if (existeNumeroAplicacao(numero)) {
                throw new IllegalArgumentException("Número de aplicação já utilizado no SGI: " + numero);
            }
        }
        contas.add(conta);
    }

    /** Polimorfismo (sobrecarga): cria a ContaCliente e cadastra direto no SGI. */
    public void setCadastro(DADOSPESSOAIS dadosPessoais, int numeroAgencia, int numeroConta) {
        setCadastro(new ContaCliente(dadosPessoais, numeroAgencia, numeroConta));
    }

    /** Procura um cliente pelo CPF (com ou sem pontos e traço). Retorna null se não achar. */
    public ContaCliente buscarContaPorCpf(String cpf) {
        String alvo = DADOSPESSOAIS.apenasDigitos(cpf);
        for (int i = 0; i < contas.size(); i++) {
            ContaCliente conta = contas.get(i);
            if (conta.getDadosPessoais().getCpf().equals(alvo)) {
                return conta;
            }
        }
        return null;
    }

    /** Altera nome e celular de um cliente existente localizado pelo CPF. */
    public void alterarDadosCliente(String cpf, String novoNome, String novoCelular) {
        ContaCliente conta = exigirConta(cpf);
        conta.getDadosPessoais().alterarDados(novoNome, novoCelular);
    }

    /** Remove um cliente do SGI pelo CPF. Retorna true se encontrou e removeu. */
    public boolean removerCliente(String cpf) {
        ContaCliente conta = buscarContaPorCpf(cpf);
        if (conta == null) {
            return false;
        }
        return contas.remove(conta);
    }

    /** Verifica se um número de aplicação já está em uso em qualquer cliente do SGI. */
    public boolean existeNumeroAplicacao(String numeroAplicacao) {
        for (int i = 0; i < contas.size(); i++) {
            if (contas.get(i).buscarAplicacao(numeroAplicacao) != null) {
                return true;
            }
        }
        return false;
    }

    /** Cadastra uma nova aplicação financeira para um cliente garantindo número único global. */
    public void cadastrarAplicacao(String cpf, AplicacaoFinanceira aplicacao) {
        if (aplicacao == null) {
            throw new IllegalArgumentException("A aplicação financeira é obrigatória.");
        }
        ContaCliente conta = exigirConta(cpf);
        if (existeNumeroAplicacao(aplicacao.getNumeroAplicacao())) {
            throw new IllegalArgumentException("Já existe uma aplicação com o número: " + aplicacao.getNumeroAplicacao());
        }
        conta.adicionarAplicacao(aplicacao);
    }

    /** Lança um depósito ou resgate em uma aplicação específica de um cliente. */
    public void lancarOperacao(String cpf, String numeroAplicacao, OperacaoFinanceira operacao) {
        ContaCliente conta = exigirConta(cpf);
        FluxoAplicacao fluxo = conta.buscarAplicacao(numeroAplicacao);
        if (fluxo == null) {
            throw new IllegalArgumentException("Aplicação não encontrada para este cliente: " + numeroAplicacao);
        }
        fluxo.adicionarOperacao(operacao);
    }

    /** Atualiza todas as aplicações de todos os clientes na data de hoje (apenas segunda a sexta). */
    public void atualizarAplicacao() {
        atualizarAplicacao(LocalDate.now());
    }

    /** Atualiza todas as aplicações de todos os clientes até dataAlvo (bloqueia fim de semana). */
    public void atualizarAplicacao(LocalDate dataAlvo) {
        if (dataAlvo == null) {
            throw new IllegalArgumentException("A data de atualização é obrigatória.");
        }
        if (!DiaSemana.ehDiaUtil(dataAlvo)) {
            throw new IllegalStateException("Atualização permitida apenas de segunda a sexta. Data: " + new DiaSemana(dataAlvo));
        }
        for (int i = 0; i < contas.size(); i++) {
            contas.get(i).atualizarAplicacao(dataAlvo);
        }
    }

    /** Extrato total do SGI (todos os clientes) nos últimos 30 dias. */
    public String getExtrato() {
        LocalDate hoje = LocalDate.now();
        return getExtrato(hoje.minusDays(30), hoje);
    }

    /** Polimorfismo: extrato total do SGI entre duas datas. */
    public String getExtrato(LocalDate dataInicio, LocalDate dataFim) {
        String texto = "==================== EXTRATO GERAL DO SGI ====================\n";
        if (contas.isEmpty()) {
            texto += "(Nenhum cliente cadastrado no SGI)\n";
        } else {
            for (int i = 0; i < contas.size(); i++) {
                texto += "\n" + contas.get(i).getExtrato(dataInicio, dataFim);
            }
        }
        texto += String.format("%nSaldo Total Líquido do SGI: R$ %.2f%n", getSaldo());
        return texto;
    }

    /** Polimorfismo: extrato de UM cliente específico nos últimos 30 dias. */
    public String getExtrato(String cpf) {
        return exigirConta(cpf).getExtrato();
    }

    /** Polimorfismo: extrato de UM cliente específico entre duas datas. */
    public String getExtrato(String cpf, LocalDate dataInicio, LocalDate dataFim) {
        return exigirConta(cpf).getExtrato(dataInicio, dataFim);
    }

    /** Retorna o saldo líquido TOTAL somando todos os clientes do SGI. */
    public double getSaldo() {
        double total = 0.0;
        for (int i = 0; i < contas.size(); i++) {
            total += contas.get(i).getSaldo();
        }
        return AplicacaoFinanceira.arredondar(total);
    }

    /** Polimorfismo: retorna o saldo líquido INDIVIDUAL de um cliente pelo CPF. */
    public double getSaldo(String cpf) {
        return exigirConta(cpf).getSaldo();
    }

    /** Relatório legível com todos os clientes, suas aplicações e o saldo total do SGI. */
    public String getRelatorioSaldo() {
        String texto = "==================== SALDO TOTAL DO SGI ====================\n";
        if (contas.isEmpty()) {
            texto += "(Nenhum cliente cadastrado)\n";
        } else {
            for (int i = 0; i < contas.size(); i++) {
                texto += contas.get(i).getRelatorioSaldo() + "\n";
            }
        }
        texto += String.format("SALDO TOTAL LÍQUIDO DO SGI (%d cliente(s)): R$ %.2f%n",
                contas.size(), getSaldo());
        return texto;
    }

    private ContaCliente exigirConta(String cpf) {
        ContaCliente conta = buscarContaPorCpf(cpf);
        if (conta == null) {
            throw new IllegalArgumentException("Cliente não encontrado para o CPF informado.");
        }
        return conta;
    }

    // =========================================================================
    // 5. SALVAR E LER ARQUIVO (Item 7: arquivoSalvarDados e arquivoLerDados)
    // =========================================================================

    /** Salva todo o SGI no arquivo padrão (dados/sgi_dados.txt). */
    public void arquivoSalvarDados() throws IOException {
        arquivoSalvarDados(ARQUIVO_PADRAO);
    }

    /** Salva todos os clientes, aplicações e operações no caminho informado. */
    public void arquivoSalvarDados(String caminhoArquivo) throws IOException {
        File arquivo = new File(caminhoArquivo);
        if (arquivo.getParentFile() != null) {
            arquivo.getParentFile().mkdirs();
        }
        try (PrintWriter escritor = new PrintWriter(new FileWriter(arquivo, StandardCharsets.UTF_8))) {
            escritor.println("SGI;VERSAO;1");
            for (int i = 0; i < contas.size(); i++) {
                contas.get(i).escreverNoArquivo(escritor);
            }
        }
    }

    /** Lê todo o SGI a partir do arquivo padrão (dados/sgi_dados.txt). */
    public void arquivoLerDados() throws IOException {
        arquivoLerDados(ARQUIVO_PADRAO);
    }

    /** Lê do arquivo texto todos os clientes, aplicações e operações. */
    public void arquivoLerDados(String caminhoArquivo) throws IOException {
        List<ContaCliente> novasContas = new ArrayList<>();
        ContaCliente contaAtual = null;
        FluxoAplicacao fluxoAtual = null;

        try (BufferedReader leitor = new BufferedReader(new FileReader(caminhoArquivo, StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                linha = linha.trim();
                if (linha.startsWith("CONTA;")) {
                    contaAtual = ContaCliente.fromLinhaArquivo(linha);
                    novasContas.add(contaAtual);
                    fluxoAtual = null;
                } else if (linha.startsWith("APLICACAO;") && contaAtual != null) {
                    fluxoAtual = new FluxoAplicacao(AplicacaoFinanceira.fromLinhaArquivo(linha));
                    contaAtual.adicionarAplicacao(fluxoAtual);
                } else if (linha.startsWith("OPERACAO;") && fluxoAtual != null) {
                    fluxoAtual.restaurarOperacaoDoArquivo(OperacaoFinanceira.fromLinhaArquivo(linha));
                }
            }
        }

        if (novasContas.size() > LIMITE_CLIENTES) {
            throw new IOException("Arquivo excede o limite de " + LIMITE_CLIENTES + " clientes.");
        }
        this.contas.clear();
        this.contas.addAll(novasContas);
    }

    // =========================================================================
    // 6. COTAÇÕES DO SERVIDOR (Item 9) E GETTERS / SETTERS
    // =========================================================================

    /** Guarda as 4 cotações recebidas do ServidorCotacoes (Item 9). */
    public void definirCotacoes(double selicra, double cdir, double dolar, double euro) {
        if (selicra < 0 || cdir < 0 || dolar <= 0 || euro <= 0) {
            throw new IllegalArgumentException("Cotações inválidas.");
        }
        this.selicra = selicra;
        this.cdir = cdir;
        this.dolar = dolar;
        this.euro = euro;
        this.cotacoesCarregadas = true;
    }

    /** Converte taxa anual (%) em taxa mensal simples (%) dividindo por 12. */
    public static double converterTaxaAnualParaMensal(double taxaAnual) {
        return taxaAnual / 12.0;
    }

    public boolean temCotacoesCarregadas() { return cotacoesCarregadas; }
    public double getSelicra()             { return selicra; }
    public double getCdir()                { return cdir; }
    public double getDolar()               { return dolar; }
    public double getEuro()                { return euro; }

    public List<ContaCliente> getContas() {
        return new ArrayList<>(contas);
    }

    public void setContas(List<ContaCliente> novasContas) {
        if (novasContas == null || novasContas.size() > LIMITE_CLIENTES) {
            throw new IllegalArgumentException("Lista de contas inválida ou acima de " + LIMITE_CLIENTES + ".");
        }
        this.contas.clear();
        for (int i = 0; i < novasContas.size(); i++) {
            setCadastro(novasContas.get(i));
        }
    }

    public int getQuantidadeClientes() {
        return contas.size();
    }

    // =========================================================================
    // 7. TEXTO DE EXIBIÇÃO (sobreposição do método toString)
    // =========================================================================

    @Override
    public String toString() {
        return String.format("SGI | Clientes: %d/%d | Saldo Total Líquido: R$ %.2f",
                contas.size(), LIMITE_CLIENTES, getSaldo());
    }
}
