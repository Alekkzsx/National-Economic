package gestao;

import modelo.AplicacaoFinanceira;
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
 * ITEM 4 — Gerencia 1 Aplicação Financeira (Item 1) + até 100 Operações (Item 2)
 * usando DiaSemana (Item 3) para permitir atualizações somente de segunda a sexta.
 *
 * Classe passível de herança.
 */
public class MultiplasOperacoesFinanceiras {

    public static final int LIMITE_OPERACOES = 100;

    // Atributos obrigatórios do Item 4
    private AplicacaoFinanceira aplicacao;
    private List<OperacaoFinanceira> operacoes = new ArrayList<>();
    private DiaSemana calendario = new DiaSemana();

    // Construtores ------------------------------------------------------------

    /** Construtor vazio (facilita herança e leitura de arquivo). */
    public MultiplasOperacoesFinanceiras() {
    }

    /** Cria vinculando 1 aplicação financeira e iniciando o calendário na data dela. */
    public MultiplasOperacoesFinanceiras(AplicacaoFinanceira aplicacao) {
        if (aplicacao == null) {
            throw new IllegalArgumentException("A aplicação financeira é obrigatória.");
        }
        this.aplicacao = aplicacao;
        this.calendario = new DiaSemana(aplicacao.getDataCadastro());
    }

    /** Cria vinculando explicitamente a aplicação e o calendário. */
    public MultiplasOperacoesFinanceiras(AplicacaoFinanceira aplicacao, DiaSemana calendario) {
        if (aplicacao == null || calendario == null) {
            throw new IllegalArgumentException("Aplicação e calendário são obrigatórios.");
        }
        this.aplicacao = aplicacao;
        this.calendario = calendario;
    }

    // Cadastro e lançamentos (até 100 operações) ------------------------------

    /** Cadastra a aplicação financeira e reinicia o histórico de operações. */
    public void setCadastro(AplicacaoFinanceira aplicacao) {
        if (aplicacao == null) {
            throw new IllegalArgumentException("A aplicação financeira é obrigatória.");
        }
        this.aplicacao = aplicacao;
        this.calendario = new DiaSemana(aplicacao.getDataCadastro());
        this.operacoes.clear();
    }

    /** Sobrecarga polimórfica de setCadastro informando também o calendário. */
    public void setCadastro(AplicacaoFinanceira aplicacao, DiaSemana calendario) {
        if (aplicacao == null || calendario == null) {
            throw new IllegalArgumentException("Aplicação e calendário são obrigatórios.");
        }
        this.aplicacao = aplicacao;
        this.calendario = calendario;
        this.operacoes.clear();
    }

    /** Registra depósito ou resgate validando limite de 100, data e saldo. */
    public void adicionarOperacao(OperacaoFinanceira operacao) {
        if (this.aplicacao == null) {
            throw new IllegalStateException("Cadastre uma aplicação antes de lançar operações.");
        }
        if (operacao == null) {
            throw new IllegalArgumentException("A operação financeira é obrigatória.");
        }
        if (this.operacoes.size() >= LIMITE_OPERACOES) {
            throw new IllegalStateException("Limite máximo de 100 operações atingido.");
        }
        if (operacao.getData().isBefore(this.aplicacao.getDataCadastro())) {
            throw new IllegalArgumentException("A operação não pode ter data anterior ao cadastro da aplicação.");
        }

        if (operacao.ehDeposito()) {
            this.aplicacao.registrarDeposito(operacao.getValor());
        } else {
            this.aplicacao.registrarResgate(operacao.getValor());
        }
        this.operacoes.add(operacao);
    }

    // Uso interno ao ler arquivo: adiciona sem alterar saldo de novo
    void adicionarOperacaoRestaurada(OperacaoFinanceira operacao) {
        if (this.operacoes.size() >= LIMITE_OPERACOES) {
            throw new IllegalStateException("Arquivo excede o limite de 100 operações.");
        }
        this.operacoes.add(operacao);
    }

    // Atualização da aplicação (apenas segunda a sexta usando DiaSemana) ------

    /** Atualiza os valores da aplicação na data (dia, mês, ano), bloqueando fim de semana. */
    public void atualizarAplicacao(int dia, int mes, int ano) {
        atualizarAplicacao(LocalDate.of(ano, mes, dia));
    }

    /** Sobrecarga polimórfica recebendo LocalDate. */
    public void atualizarAplicacao(LocalDate data) {
        if (this.aplicacao == null) {
            throw new IllegalStateException("Nenhuma aplicação cadastrada.");
        }
        if (data == null) {
            throw new IllegalArgumentException("A data de atualização é obrigatória.");
        }

        // Passo 1: usa DiaSemana (Item 3) para conferir se é dia útil (seg a sex)
        this.calendario.setCadastro(data);
        if (!this.calendario.ehDiaUtil()) {
            throw new IllegalArgumentException(
                    "Atualização permitida apenas de segunda a sexta-feira. Data: " + this.calendario);
        }

        // Passo 2: atualiza os rendimentos e impostos da aplicação
        this.aplicacao.atualizarSaldo(data);
    }

    // Extrato (Polimorfismo: 30 dias OU entre datas) e Saldo ------------------

    /** Extrato dos ÚLTIMOS 30 DIAS (contando a data de hoje). */
    public String getExtrato() {
        LocalDate fim = LocalDate.now();
        LocalDate inicio = fim.minusDays(29);
        return getExtrato(inicio, fim);
    }

    /** Polimorfismo: extrato entre duas datas informadas como LocalDate. */
    public String getExtrato(LocalDate inicio, LocalDate fim) {
        List<OperacaoFinanceira> filtradas = listarOperacoesNoPeriodo(inicio, fim);

        StringBuilder texto = new StringBuilder();
        String titulo = (aplicacao != null)
                ? "[" + aplicacao.getNumeroAplicacao() + "] " + aplicacao.getNomeAplicacao()
                : "(Sem aplicação)";
        texto.append("--- Extrato: ").append(titulo).append(" ---\n");
        texto.append("Período: ").append(formatarData(inicio)).append(" até ").append(formatarData(fim)).append("\n");

        double totalDepositos = 0.0;
        double totalResgates = 0.0;

        if (filtradas.isEmpty()) {
            texto.append("  Nenhuma operação neste período.\n");
        } else {
            for (OperacaoFinanceira op : filtradas) {
                texto.append("  ").append(op).append("\n");
                if (op.ehDeposito()) totalDepositos += op.getValor();
                else totalResgates += op.getValor();
            }
        }

        texto.append(String.format("Depósitos: R$ %.2f | Resgates: R$ %.2f | Saldo Líquido: R$ %.2f\n",
                totalDepositos, totalResgates, getSaldo()));
        return texto.toString();
    }

    /** Polimorfismo: extrato entre duas datas informadas como (dia, mês, ano). */
    public String getExtrato(int dIni, int mIni, int aIni, int dFim, int mFim, int aFim) {
        return getExtrato(LocalDate.of(aIni, mIni, dIni), LocalDate.of(aFim, mFim, dFim));
    }

    /** Filtra as operações no intervalo [inicio, fim] e ordena da mais antiga para a mais nova. */
    public List<OperacaoFinanceira> listarOperacoesNoPeriodo(LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null || inicio.isAfter(fim)) {
            throw new IllegalArgumentException("Período de datas inválido.");
        }

        List<OperacaoFinanceira> resultado = new ArrayList<>();
        for (OperacaoFinanceira op : operacoes) {
            LocalDate dataOp = op.getData();
            if (!dataOp.isBefore(inicio) && !dataOp.isAfter(fim)) {
                resultado.add(op);
            }
        }

        // Ordenação simples por data (da mais antiga para a mais recente)
        for (int i = 0; i < resultado.size() - 1; i++) {
            for (int j = i + 1; j < resultado.size(); j++) {
                if (resultado.get(j).getData().isBefore(resultado.get(i).getData())) {
                    OperacaoFinanceira temp = resultado.get(i);
                    resultado.set(i, resultado.get(j));
                    resultado.set(j, temp);
                }
            }
        }
        return resultado;
    }

    /** Retorna o saldo líquido atual desta aplicação (R$). */
    public double getSaldo() {
        return (aplicacao == null) ? 0.0 : aplicacao.getValorAtualLiquido();
    }

    private static String formatarData(LocalDate d) {
        return String.format("%02d/%02d/%04d", d.getDayOfMonth(), d.getMonthValue(), d.getYear());
    }

    // Salvar e Ler dados em arquivo texto simples (Item 4.2) ------------------

    /** Salva todos os dados desta aplicação e suas operações em um arquivo .txt. */
    public void arquivoSalvarDados(String caminhoArquivo) throws IOException {
        if (this.aplicacao == null) {
            throw new IllegalStateException("Não há aplicação cadastrada para salvar.");
        }
        File arquivo = new File(caminhoArquivo);
        if (arquivo.getParentFile() != null) {
            arquivo.getParentFile().mkdirs();
        }
        try (PrintWriter escritor = new PrintWriter(new FileWriter(arquivo, StandardCharsets.UTF_8))) {
            escritor.println("# MULTIPLAS OPERACOES FINANCEIRAS");
            escritor.println(aplicacao.toLinhaArquivo());
            for (OperacaoFinanceira op : operacoes) {
                escritor.println(op.toLinhaArquivo());
            }
        }
    }

    /** Lê um arquivo .txt salvo por arquivoSalvarDados e restaura tudo. */
    public void arquivoLerDados(String caminhoArquivo) throws IOException {
        AplicacaoFinanceira appLida = null;
        List<OperacaoFinanceira> opsLidas = new ArrayList<>();

        try (BufferedReader leitor = new BufferedReader(new FileReader(caminhoArquivo, StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                linha = linha.trim();
                if (linha.isEmpty() || linha.startsWith("#")) {
                    continue;
                }
                if (linha.startsWith("APLICACAO;")) {
                    appLida = AplicacaoFinanceira.fromLinhaArquivo(linha);
                } else if (linha.startsWith("OPERACAO;")) {
                    if (opsLidas.size() >= LIMITE_OPERACOES) {
                        throw new IllegalStateException("Arquivo excede o limite de 100 operações.");
                    }
                    opsLidas.add(OperacaoFinanceira.fromLinhaArquivo(linha));
                }
            }
        }

        if (appLida == null) {
            throw new IOException("Nenhuma aplicação encontrada no arquivo.");
        }
        this.aplicacao = appLida;
        this.operacoes = opsLidas;
        this.calendario = new DiaSemana(appLida.getDataCadastro());
    }

    // Getters e Setters -------------------------------------------------------

    public AplicacaoFinanceira getAplicacao() { return aplicacao; }
    public void setAplicacao(AplicacaoFinanceira aplicacao) {
        if (aplicacao == null) throw new IllegalArgumentException("Aplicação obrigatória.");
        this.aplicacao = aplicacao;
    }

    public List<OperacaoFinanceira> getOperacoes() { return new ArrayList<>(operacoes); }
    public void setOperacoes(List<OperacaoFinanceira> lista) {
        if (lista == null || lista.size() > LIMITE_OPERACOES) {
            throw new IllegalArgumentException("Lista inválida ou acima de 100 operações.");
        }
        this.operacoes = new ArrayList<>(lista);
    }

    public int getQuantidadeOperacoes() { return operacoes.size(); }

    public DiaSemana getCalendario() { return calendario; }
    public void setCalendario(DiaSemana calendario) {
        if (calendario == null) throw new IllegalArgumentException("Calendário obrigatório.");
        this.calendario = calendario;
    }

    @Override
    public String toString() {
        return (aplicacao == null ? "(Sem aplicação)" : aplicacao.toString())
                + " | Operações: " + operacoes.size();
    }
}
