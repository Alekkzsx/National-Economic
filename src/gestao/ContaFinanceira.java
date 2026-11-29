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
 * ITEM 6 — Conta Financeira de UM cliente.
 *
 * Junta:
 *   - Item 5: DADOSPESSOAIS (nome, CPF e celular)
 *   - Item 4: até 50 aplicações (MultiplasOperacoesFinanceiras)
 *   - Número da agência e número da conta
 *
 * Classe passível de herança.
 */
public class ContaFinanceira {

    public static final int LIMITE_APLICACOES = 50;

    // Atributos obrigatórios do Item 6
    private DADOSPESSOAIS dadosPessoais = new DADOSPESSOAIS();
    private List<MultiplasOperacoesFinanceiras> aplicacoes = new ArrayList<>();
    private int numeroAgencia;
    private int numeroConta;

    // Construtores ------------------------------------------------------------

    /** Construtor vazio (facilita herança e leitura de arquivo). */
    public ContaFinanceira() {
    }

    /** Cria uma conta com dados pessoais, agência e número da conta. */
    public ContaFinanceira(DADOSPESSOAIS dadosPessoais, int numeroAgencia, int numeroConta) {
        aplicarDados(dadosPessoais, numeroAgencia, numeroConta);
    }

    private void aplicarDados(DADOSPESSOAIS dados, int agencia, int conta) {
        if (dados == null) {
            throw new IllegalArgumentException("Os dados pessoais são obrigatórios.");
        }
        if (agencia <= 0 || conta <= 0) {
            throw new IllegalArgumentException("Agência e conta devem ser números positivos.");
        }
        this.dadosPessoais = dados;
        this.numeroAgencia = agencia;
        this.numeroConta = conta;
    }

    // Cadastro e gestão das aplicações (até 50) -------------------------------

    public void setCadastro(DADOSPESSOAIS dadosPessoais, int numeroAgencia, int numeroConta) {
        aplicarDados(dadosPessoais, numeroAgencia, numeroConta);
    }

    /** Adiciona uma aplicação (Item 4) à carteira do cliente (máximo 50). */
    public void adicionarAplicacao(MultiplasOperacoesFinanceiras fluxo) {
        if (fluxo == null || fluxo.getAplicacao() == null) {
            throw new IllegalArgumentException("A aplicação financeira é obrigatória.");
        }
        if (this.aplicacoes.size() >= LIMITE_APLICACOES) {
            throw new IllegalStateException("Limite máximo de 50 aplicações por cliente atingido.");
        }
        String numero = fluxo.getAplicacao().getNumeroAplicacao();
        if (buscarAplicacao(numero) != null) {
            throw new IllegalArgumentException("Já existe uma aplicação com o número: " + numero);
        }
        this.aplicacoes.add(fluxo);
    }

    /** Atalho: recebe AplicacaoFinanceira e já cria o fluxo do Item 4. */
    public MultiplasOperacoesFinanceiras adicionarAplicacao(AplicacaoFinanceira aplicacao) {
        MultiplasOperacoesFinanceiras fluxo = new MultiplasOperacoesFinanceiras(aplicacao);
        adicionarAplicacao(fluxo);
        return fluxo;
    }

    /** Busca uma aplicação do cliente pelo número (retorna null se não existir). */
    public MultiplasOperacoesFinanceiras buscarAplicacao(String numeroAplicacao) {
        if (numeroAplicacao == null) return null;
        String procurado = numeroAplicacao.trim();
        for (MultiplasOperacoesFinanceiras fluxo : aplicacoes) {
            if (fluxo.getAplicacao() != null
                    && procurado.equalsIgnoreCase(fluxo.getAplicacao().getNumeroAplicacao())) {
                return fluxo;
            }
        }
        return null;
    }

    public boolean removerAplicacao(String numeroAplicacao) {
        MultiplasOperacoesFinanceiras encontrada = buscarAplicacao(numeroAplicacao);
        return encontrada != null && aplicacoes.remove(encontrada);
    }

    // Atualização de todas as aplicações do cliente (somente seg a sex) -------

    public void atualizarAplicacao(int dia, int mes, int ano) {
        atualizarAplicacao(LocalDate.of(ano, mes, dia));
    }

    /** Valida dia útil e atualiza todas as aplicações usando o método do Item 4. */
    public void atualizarAplicacao(LocalDate data) {
        if (data == null) {
            throw new IllegalArgumentException("A data de atualização é obrigatória.");
        }
        if (!DiaSemana.ehDiaUtil(data)) {
            throw new IllegalArgumentException(
                    "Atualização permitida apenas de segunda a sexta-feira. Data: " + new DiaSemana(data));
        }
        for (MultiplasOperacoesFinanceiras fluxo : aplicacoes) {
            fluxo.atualizarAplicacao(data);
        }
    }

    // Extrato (Polimorfismo: 30 dias ou entre datas — individual e total) -----

    /** Extrato dos ÚLTIMOS 30 DIAS (individual de cada aplicação + total do cliente). */
    public String getExtrato() {
        LocalDate fim = LocalDate.now();
        LocalDate inicio = fim.minusDays(29);
        return getExtrato(inicio, fim);
    }

    /** Polimorfismo: extrato entre duas datas (LocalDate). */
    public String getExtrato(LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null || inicio.isAfter(fim)) {
            throw new IllegalArgumentException("Período de datas inválido.");
        }
        StringBuilder texto = new StringBuilder();
        texto.append("============================================================\n");
        texto.append("EXTRATO DO CLIENTE: ").append(dadosPessoais.getNome())
             .append(" | CPF: ").append(dadosPessoais.getCpfFormatado())
             .append(" | Ag: ").append(numeroAgencia).append(" | Conta: ").append(numeroConta).append("\n");
        texto.append("============================================================\n");

        double totalDepositos = 0.0;
        double totalResgates = 0.0;

        if (aplicacoes.isEmpty()) {
            texto.append("Nenhuma aplicação cadastrada.\n");
        } else {
            for (MultiplasOperacoesFinanceiras fluxo : aplicacoes) {
                texto.append(fluxo.getExtrato(inicio, fim));
                for (OperacaoFinanceira op : fluxo.listarOperacoesNoPeriodo(inicio, fim)) {
                    if (op.ehDeposito()) totalDepositos += op.getValor();
                    else totalResgates += op.getValor();
                }
            }
        }

        texto.append(String.format(
                "TOTAL DO CLIENTE -> Depósitos: R$ %.2f | Resgates: R$ %.2f | Saldo Total Líquido: R$ %.2f\n",
                totalDepositos, totalResgates, getSaldo()));
        return texto.toString();
    }

    /** Polimorfismo: extrato entre duas datas informadas como (dia, mês, ano). */
    public String getExtrato(int dIni, int mIni, int aIni, int dFim, int mFim, int aFim) {
        return getExtrato(LocalDate.of(aIni, mIni, dIni), LocalDate.of(aFim, mFim, dFim));
    }

    /** Retorna a soma do saldo líquido de todas as aplicações do cliente (total). */
    public double getSaldo() {
        double total = 0.0;
        for (MultiplasOperacoesFinanceiras fluxo : aplicacoes) {
            total += fluxo.getSaldo();
        }
        return AplicacaoFinanceira.arredondar(total);
    }

    /** Polimorfismo: retorna o saldo líquido individual de uma aplicação específica pelo número. */
    public double getSaldo(String numeroAplicacao) {
        MultiplasOperacoesFinanceiras fluxo = buscarAplicacao(numeroAplicacao);
        if (fluxo == null) {
            throw new IllegalArgumentException("Aplicação não encontrada: " + numeroAplicacao);
        }
        return fluxo.getSaldo();
    }

    /** Mostra o saldo individual de cada aplicação e o total consolidado do cliente. */
    public String getRelatorioSaldo() {
        StringBuilder texto = new StringBuilder();
        texto.append("Cliente: ").append(dadosPessoais)
             .append(" | Ag: ").append(numeroAgencia).append(" | Conta: ").append(numeroConta).append("\n");

        double bruto = 0.0;
        double imposto = 0.0;
        double liquido = 0.0;

        if (aplicacoes.isEmpty()) {
            texto.append("  (Sem aplicações cadastradas)\n");
        } else {
            for (MultiplasOperacoesFinanceiras fluxo : aplicacoes) {
                AplicacaoFinanceira app = fluxo.getAplicacao();
                texto.append("  - ").append(app).append("\n");
                bruto += app.getValorAtualBruto();
                imposto += app.getImpostoAtualDevido();
                liquido += app.getValorAtualLiquido();
            }
        }

        texto.append(String.format("  >> TOTAL DO CLIENTE -> Bruto: R$ %.2f | Impostos: R$ %.2f | Líquido: R$ %.2f\n",
                bruto, imposto, liquido));
        return texto.toString();
    }

    // Salvar e Ler dados em arquivo texto simples (Item 6.2) ------------------

    /** Converte o cabeçalho do cliente para 1 linha: CLIENTE;nome;cpf;celular;agencia;conta */
    public String toLinhaArquivo() {
        String nomeLimpo = dadosPessoais.getNome().replace(";", ",").replace("\n", " ");
        return "CLIENTE;" + nomeLimpo + ";" + dadosPessoais.getCpf() + ";"
                + dadosPessoais.getCelular() + ";" + numeroAgencia + ";" + numeroConta;
    }

    /** Reconstrói os dados principais do cliente a partir da linha CLIENTE;... */
    public static ContaFinanceira fromLinhaArquivo(String linha) {
        String[] p = linha.split(";", -1);
        if (p.length < 6 || !"CLIENTE".equals(p[0])) {
            throw new IllegalArgumentException("Linha de cliente inválida: " + linha);
        }
        DADOSPESSOAIS dados = new DADOSPESSOAIS(p[1], p[2], p[3]);
        return new ContaFinanceira(dados, Integer.parseInt(p[4]), Integer.parseInt(p[5]));
    }

    // Reutilizado também pelo SGI (Item 7) para gravar o cliente e todas as suas aplicações
    void escreverNoArquivo(PrintWriter escritor) {
        escritor.println(toLinhaArquivo());
        for (MultiplasOperacoesFinanceiras fluxo : aplicacoes) {
            escritor.println(fluxo.getAplicacao().toLinhaArquivo());
            for (OperacaoFinanceira op : fluxo.getOperacoes()) {
                escritor.println(op.toLinhaArquivo());
            }
        }
    }

    /** Salva este cliente, todas as suas aplicações e operações em um arquivo .txt. */
    public void arquivoSalvarDados(String caminhoArquivo) throws IOException {
        File arquivo = new File(caminhoArquivo);
        if (arquivo.getParentFile() != null) {
            arquivo.getParentFile().mkdirs();
        }
        try (PrintWriter escritor = new PrintWriter(new FileWriter(arquivo, StandardCharsets.UTF_8))) {
            escritor.println("# CONTA FINANCEIRA");
            escreverNoArquivo(escritor);
        }
    }

    /** Lê um arquivo .txt salvo por arquivoSalvarDados e restaura tudo. */
    public void arquivoLerDados(String caminhoArquivo) throws IOException {
        ContaFinanceira contaLida = null;
        MultiplasOperacoesFinanceiras fluxoAtual = null;

        try (BufferedReader leitor = new BufferedReader(new FileReader(caminhoArquivo, StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                linha = linha.trim();
                if (linha.isEmpty() || linha.startsWith("#")) {
                    continue;
                }
                if (linha.startsWith("CLIENTE;")) {
                    contaLida = ContaFinanceira.fromLinhaArquivo(linha);
                    fluxoAtual = null;
                } else if (linha.startsWith("APLICACAO;")) {
                    if (contaLida == null) throw new IOException("Aplicação encontrada antes do cliente.");
                    fluxoAtual = contaLida.adicionarAplicacao(AplicacaoFinanceira.fromLinhaArquivo(linha));
                } else if (linha.startsWith("OPERACAO;")) {
                    if (fluxoAtual == null) throw new IOException("Operação encontrada antes da aplicação.");
                    fluxoAtual.adicionarOperacaoRestaurada(OperacaoFinanceira.fromLinhaArquivo(linha));
                }
            }
        }

        if (contaLida == null) {
            throw new IOException("Nenhum cliente encontrado no arquivo.");
        }
        this.dadosPessoais = contaLida.dadosPessoais;
        this.numeroAgencia = contaLida.numeroAgencia;
        this.numeroConta = contaLida.numeroConta;
        this.aplicacoes = contaLida.aplicacoes;
    }

    // Getters e Setters -------------------------------------------------------

    public DADOSPESSOAIS getDadosPessoais() { return dadosPessoais; }
    public void setDadosPessoais(DADOSPESSOAIS dados) {
        if (dados == null) throw new IllegalArgumentException("Dados pessoais obrigatórios.");
        this.dadosPessoais = dados;
    }

    public List<MultiplasOperacoesFinanceiras> getAplicacoes() { return new ArrayList<>(aplicacoes); }
    public void setAplicacoes(List<MultiplasOperacoesFinanceiras> lista) {
        if (lista == null || lista.size() > LIMITE_APLICACOES) {
            throw new IllegalArgumentException("Lista inválida ou acima de 50 aplicações.");
        }
        this.aplicacoes = new ArrayList<>(lista);
    }

    public int getNumeroAgencia() { return numeroAgencia; }
    public void setNumeroAgencia(int agencia) {
        if (agencia <= 0) throw new IllegalArgumentException("Agência deve ser positiva.");
        this.numeroAgencia = agencia;
    }

    public int getNumeroConta() { return numeroConta; }
    public void setNumeroConta(int conta) {
        if (conta <= 0) throw new IllegalArgumentException("Conta deve ser positiva.");
        this.numeroConta = conta;
    }

    @Override
    public String toString() {
        return dadosPessoais + " | Agência: " + numeroAgencia + " | Conta: " + numeroConta
                + " | Aplicações: " + aplicacoes.size() + String.format(" | Saldo Total: R$ %.2f", getSaldo());
    }
}
