package cliente;

import aplicacao.AplicacaoFinanceira;
import aplicacao.DiaSemana;
import aplicacao.FluxoAplicacao;
import aplicacao.OperacaoFinanceira;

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
 * ITEM 6 — Representa a CONTA DE UM CLIENTE no SGI (dados pessoais + agência/conta + até 50 aplicações).
 *
 * Usa diretamente os Itens 4 e 5:
 *   - Item 5 (DADOSPESSOAIS): nome, CPF e celular do titular
 *   - Item 4 (FluxoAplicacao): cada uma das até 50 aplicações do cliente e suas operações
 *
 * Exemplo de uso:
 *   ContaCliente conta = new ContaCliente(dadosPessoais, 1001, 20020);
 *   conta.adicionarAplicacao(cdb);
 *   System.out.println("Saldo total do cliente: R$ " + conta.getSaldo());
 *
 * Classe passível de herança (não é final).
 */
public class ContaCliente {

    // =========================================================================
    // 1. CONSTANTES
    // =========================================================================
    public static final int LIMITE_APLICACOES = 50;

    // =========================================================================
    // 2. ATRIBUTOS
    // =========================================================================
    private DADOSPESSOAIS dadosPessoais;
    private int numeroAgencia;
    private int numeroConta;
    private final List<FluxoAplicacao> aplicacoes = new ArrayList<>();

    // =========================================================================
    // 3. CONSTRUTORES
    // =========================================================================

    /** Construtor vazio (facilita herança e leitura de arquivo). */
    public ContaCliente() {
        this.dadosPessoais = new DADOSPESSOAIS();
    }

    /** Construtor principal informando dados pessoais, agência e conta. */
    public ContaCliente(DADOSPESSOAIS dadosPessoais, int numeroAgencia, int numeroConta) {
        inicializar(dadosPessoais, numeroAgencia, numeroConta);
    }

    private void inicializar(DADOSPESSOAIS dados, int agencia, int conta) {
        if (dados == null) {
            throw new IllegalArgumentException("Os dados pessoais do cliente são obrigatórios.");
        }
        if (agencia <= 0 || conta <= 0) {
            throw new IllegalArgumentException("Agência e conta devem ser números maiores que zero.");
        }
        this.dadosPessoais = dados;
        this.numeroAgencia = agencia;
        this.numeroConta = conta;
    }

    // =========================================================================
    // 4. REGRAS PRINCIPAIS (cadastro, aplicações, atualização, extratos, saldos)
    // =========================================================================

    /** Cadastra ou atualiza os dados do titular, agência e número da conta. */
    public void setCadastro(DADOSPESSOAIS dadosPessoais, int numeroAgencia, int numeroConta) {
        inicializar(dadosPessoais, numeroAgencia, numeroConta);
    }

    /** Adiciona um FluxoAplicacao (Item 4) respeitando o limite de 50 aplicações por cliente. */
    public void adicionarAplicacao(FluxoAplicacao fluxo) {
        if (fluxo == null) {
            throw new IllegalArgumentException("A aplicação é obrigatória.");
        }
        if (aplicacoes.size() >= LIMITE_APLICACOES) {
            throw new IllegalStateException("Limite máximo de " + LIMITE_APLICACOES + " aplicações por cliente atingido.");
        }
        String numero = fluxo.getAplicacao().getNumeroAplicacao();
        if (buscarAplicacao(numero) != null) {
            throw new IllegalArgumentException("Esta conta já possui uma aplicação com o número: " + numero);
        }
        aplicacoes.add(fluxo);
    }

    /** Polimorfismo (sobrecarga): cria o FluxoAplicacao automaticamente a partir da AplicacaoFinanceira. */
    public void adicionarAplicacao(AplicacaoFinanceira aplicacao) {
        adicionarAplicacao(new FluxoAplicacao(aplicacao));
    }

    /** Procura uma aplicação desta conta pelo número único (retorna null se não achar). */
    public FluxoAplicacao buscarAplicacao(String numeroAplicacao) {
        if (numeroAplicacao == null) {
            return null;
        }
        String alvo = numeroAplicacao.trim();
        for (int i = 0; i < aplicacoes.size(); i++) {
            FluxoAplicacao fluxo = aplicacoes.get(i);
            if (fluxo.getAplicacao().getNumeroAplicacao().equalsIgnoreCase(alvo)) {
                return fluxo;
            }
        }
        return null;
    }

    /** Remove uma aplicação desta conta pelo número único. Retorna true se removeu. */
    public boolean removerAplicacao(String numeroAplicacao) {
        FluxoAplicacao fluxo = buscarAplicacao(numeroAplicacao);
        if (fluxo == null) {
            return false;
        }
        return aplicacoes.remove(fluxo);
    }

    /** Atualiza todas as aplicações do cliente na data de hoje (apenas segunda a sexta). */
    public void atualizarAplicacao() {
        atualizarAplicacao(LocalDate.now());
    }

    /** Atualiza todas as aplicações do cliente até dataAlvo (bloqueia sábado e domingo). */
    public void atualizarAplicacao(LocalDate dataAlvo) {
        if (dataAlvo == null) {
            throw new IllegalArgumentException("A data de atualização é obrigatória.");
        }
        if (!DiaSemana.ehDiaUtil(dataAlvo)) {
            throw new IllegalStateException("Atualização permitida apenas de segunda a sexta. Data: " + new DiaSemana(dataAlvo));
        }
        for (int i = 0; i < aplicacoes.size(); i++) {
            aplicacoes.get(i).atualizarAplicacao(dataAlvo);
        }
    }

    /** Extrato total da conta (todas as aplicações) nos últimos 30 dias. */
    public String getExtrato() {
        LocalDate hoje = LocalDate.now();
        return getExtrato(hoje.minusDays(30), hoje);
    }

    /** Polimorfismo: extrato total da conta entre duas datas. */
    public String getExtrato(LocalDate dataInicio, LocalDate dataFim) {
        String texto = "=== EXTRATO DA CONTA ===\n";
        texto += "Titular: " + dadosPessoais + " | Ag: " + numeroAgencia + " | Cc: " + numeroConta + "\n";

        if (aplicacoes.isEmpty()) {
            texto += "  (Nenhuma aplicação cadastrada nesta conta)\n";
        } else {
            for (int i = 0; i < aplicacoes.size(); i++) {
                texto += "\n" + aplicacoes.get(i).getExtrato(dataInicio, dataFim);
            }
        }

        texto += String.format("%nSaldo Total Líquido da Conta: R$ %.2f%n", getSaldo());
        return texto;
    }

    /** Polimorfismo: extrato de UMA aplicação específica nos últimos 30 dias. */
    public String getExtrato(String numeroAplicacao) {
        FluxoAplicacao fluxo = buscarAplicacao(numeroAplicacao);
        if (fluxo == null) {
            throw new IllegalArgumentException("Aplicação não encontrada: " + numeroAplicacao);
        }
        return fluxo.getExtrato();
    }

    /** Polimorfismo: extrato de UMA aplicação específica entre duas datas. */
    public String getExtrato(String numeroAplicacao, LocalDate dataInicio, LocalDate dataFim) {
        FluxoAplicacao fluxo = buscarAplicacao(numeroAplicacao);
        if (fluxo == null) {
            throw new IllegalArgumentException("Aplicação não encontrada: " + numeroAplicacao);
        }
        return fluxo.getExtrato(dataInicio, dataFim);
    }

    /** Retorna o saldo líquido TOTAL somando todas as aplicações deste cliente. */
    public double getSaldo() {
        double total = 0.0;
        for (int i = 0; i < aplicacoes.size(); i++) {
            total += aplicacoes.get(i).getSaldo();
        }
        return AplicacaoFinanceira.arredondar(total);
    }

    /** Polimorfismo: retorna o saldo líquido INDIVIDUAL de uma aplicação específica. */
    public double getSaldo(String numeroAplicacao) {
        FluxoAplicacao fluxo = buscarAplicacao(numeroAplicacao);
        if (fluxo == null) {
            throw new IllegalArgumentException("Aplicação não encontrada: " + numeroAplicacao);
        }
        return fluxo.getSaldo();
    }

    /** Relatório legível mostrando cada aplicação do cliente e o saldo total consolidado. */
    public String getRelatorioSaldo() {
        String texto = "Cliente: " + dadosPessoais + " | Ag: " + numeroAgencia + " | Cc: " + numeroConta + "\n";
        if (aplicacoes.isEmpty()) {
            texto += "  (Sem aplicações cadastradas)\n";
        } else {
            for (int i = 0; i < aplicacoes.size(); i++) {
                texto += "  - " + aplicacoes.get(i) + "\n";
            }
        }
        texto += String.format("  >> Saldo Total Líquido do Cliente: R$ %.2f%n", getSaldo());
        return texto;
    }

    // =========================================================================
    // 5. SALVAR E LER ARQUIVO (Item 6: arquivoSalvarDados e arquivoLerDados)
    // =========================================================================

    /** Transforma o cabeçalho desta conta em 1 linha de texto para arquivo. */
    public String toLinhaArquivo() {
        String nomeLimpo = dadosPessoais.getNome().replace(";", ",").replace("\n", " ");
        return "CONTA;" + nomeLimpo + ";" + dadosPessoais.getCpf() + ";"
                + dadosPessoais.getCelular() + ";" + numeroAgencia + ";" + numeroConta;
    }

    /** Reconstrói o cabeçalho de uma ContaCliente a partir de 1 linha do arquivo. */
    public static ContaCliente fromLinhaArquivo(String linha) {
        String[] p = linha.split(";", -1);
        if (p.length < 6 || !"CONTA".equals(p[0])) {
            throw new IllegalArgumentException("Linha de conta inválida no arquivo: " + linha);
        }
        DADOSPESSOAIS dados = new DADOSPESSOAIS(p[1], p[2], p[3]);
        int agencia = Integer.parseInt(p[4]);
        int conta = Integer.parseInt(p[5]);
        return new ContaCliente(dados, agencia, conta);
    }

    /** Uso interno na escrita de arquivos (usado também pelo SGI): escreve conta + aplicações + operações. */
    public void escreverNoArquivo(PrintWriter escritor) {
        escritor.println(toLinhaArquivo());
        for (int i = 0; i < aplicacoes.size(); i++) {
            FluxoAplicacao fluxo = aplicacoes.get(i);
            escritor.println(fluxo.getAplicacao().toLinhaArquivo());
            List<OperacaoFinanceira> listaOps = fluxo.getOperacoes();
            for (int j = 0; j < listaOps.size(); j++) {
                escritor.println(listaOps.get(j).toLinhaArquivo());
            }
        }
    }

    /** Salva esta conta e todas as suas aplicações/operações em um arquivo texto. */
    public void arquivoSalvarDados(String caminhoArquivo) throws IOException {
        File arquivo = new File(caminhoArquivo);
        if (arquivo.getParentFile() != null) {
            arquivo.getParentFile().mkdirs();
        }
        try (PrintWriter escritor = new PrintWriter(new FileWriter(arquivo, StandardCharsets.UTF_8))) {
            escreverNoArquivo(escritor);
        }
    }

    /** Lê de um arquivo texto os dados desta conta, suas aplicações e operações. */
    public void arquivoLerDados(String caminhoArquivo) throws IOException {
        ContaCliente contaLida = null;
        FluxoAplicacao fluxoAtual = null;

        try (BufferedReader leitor = new BufferedReader(new FileReader(caminhoArquivo, StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                linha = linha.trim();
                if (linha.startsWith("CONTA;")) {
                    contaLida = ContaCliente.fromLinhaArquivo(linha);
                    fluxoAtual = null;
                } else if (linha.startsWith("APLICACAO;") && contaLida != null) {
                    fluxoAtual = new FluxoAplicacao(AplicacaoFinanceira.fromLinhaArquivo(linha));
                    contaLida.adicionarAplicacao(fluxoAtual);
                } else if (linha.startsWith("OPERACAO;") && fluxoAtual != null) {
                    fluxoAtual.restaurarOperacaoDoArquivo(OperacaoFinanceira.fromLinhaArquivo(linha));
                }
            }
        }

        if (contaLida == null) {
            throw new IOException("Nenhuma conta encontrada no arquivo: " + caminhoArquivo);
        }
        this.dadosPessoais = contaLida.dadosPessoais;
        this.numeroAgencia = contaLida.numeroAgencia;
        this.numeroConta = contaLida.numeroConta;
        this.aplicacoes.clear();
        this.aplicacoes.addAll(contaLida.aplicacoes);
    }

    // =========================================================================
    // 6. GETTERS E SETTERS
    // =========================================================================

    public DADOSPESSOAIS getDadosPessoais() {
        return dadosPessoais;
    }

    public void setDadosPessoais(DADOSPESSOAIS dadosPessoais) {
        if (dadosPessoais == null) {
            throw new IllegalArgumentException("Os dados pessoais são obrigatórios.");
        }
        this.dadosPessoais = dadosPessoais;
    }

    public int getNumeroAgencia() {
        return numeroAgencia;
    }

    public void setNumeroAgencia(int numeroAgencia) {
        if (numeroAgencia <= 0) {
            throw new IllegalArgumentException("Agência deve ser maior que zero.");
        }
        this.numeroAgencia = numeroAgencia;
    }

    public int getNumeroConta() {
        return numeroConta;
    }

    public void setNumeroConta(int numeroConta) {
        if (numeroConta <= 0) {
            throw new IllegalArgumentException("Conta deve ser maior que zero.");
        }
        this.numeroConta = numeroConta;
    }

    public List<FluxoAplicacao> getAplicacoes() {
        return new ArrayList<>(aplicacoes);
    }

    public int getQuantidadeAplicacoes() {
        return aplicacoes.size();
    }

    // =========================================================================
    // 7. TEXTO DE EXIBIÇÃO (sobreposição do método toString)
    // =========================================================================

    @Override
    public String toString() {
        return String.format("%s | Ag: %d | Cc: %d | Aplicações: %d/%d | Saldo: R$ %.2f",
                dadosPessoais, numeroAgencia, numeroConta,
                aplicacoes.size(), LIMITE_APLICACOES, getSaldo());
    }
}
