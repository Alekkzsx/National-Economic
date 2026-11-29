package aplicacao;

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
 * ITEM 4 — Controla UMA aplicação financeira junto com até 100 operações (depósitos e resgates).
 *
 * Usa diretamente os Itens 1, 2 e 3:
 *   - Item 1 (AplicacaoFinanceira): os dados e saldos do investimento
 *   - Item 2 (OperacaoFinanceira):  cada depósito ou resgate lançado
 *   - Item 3 (DiaSemana):           garante que a atualização só rode de segunda a sexta
 *
 * Exemplo de uso:
 *   FluxoAplicacao fluxo = new FluxoAplicacao(cdb);
 *   fluxo.adicionarOperacao(new OperacaoFinanceira(6, 4, 2026, 200.0, "Aporte", "DEPOSITO"));
 *   fluxo.atualizarAplicacao(LocalDate.of(2026, 4, 10));
 *   System.out.println(fluxo.getExtrato());
 *
 * Classe passível de herança (não é final).
 */
public class FluxoAplicacao {

    // =========================================================================
    // 1. CONSTANTES
    // =========================================================================
    public static final int LIMITE_OPERACOES = 100;

    // =========================================================================
    // 2. ATRIBUTOS
    // =========================================================================
    private AplicacaoFinanceira aplicacao;
    private final List<OperacaoFinanceira> operacoes = new ArrayList<>();
    private DiaSemana calendario = new DiaSemana();

    // =========================================================================
    // 3. CONSTRUTORES
    // =========================================================================

    /** Construtor vazio (facilita herança e leitura de arquivo). */
    public FluxoAplicacao() {
        this.aplicacao = new AplicacaoFinanceira();
    }

    /** Construtor principal recebendo a aplicação financeira (Item 1). */
    public FluxoAplicacao(AplicacaoFinanceira aplicacao) {
        if (aplicacao == null) {
            throw new IllegalArgumentException("A aplicação financeira é obrigatória.");
        }
        this.aplicacao = aplicacao;
    }

    // =========================================================================
    // 4. REGRAS PRINCIPAIS (cadastro, operações, atualização seg-sex, extrato, saldo)
    // =========================================================================

    /** Cadastra ou substitui a aplicação financeira deste fluxo. */
    public void setCadastro(AplicacaoFinanceira aplicacao) {
        if (aplicacao == null) {
            throw new IllegalArgumentException("A aplicação financeira é obrigatória.");
        }
        this.aplicacao = aplicacao;
    }

    /** Adiciona uma operação (depósito ou resgate) respeitando o limite de 100 lançamentos. */
    public void adicionarOperacao(OperacaoFinanceira operacao) {
        if (operacao == null) {
            throw new IllegalArgumentException("A operação financeira é obrigatória.");
        }
        if (operacoes.size() >= LIMITE_OPERACOES) {
            throw new IllegalStateException("Limite máximo de " + LIMITE_OPERACOES + " operações atingido.");
        }

        // Passo 1: atualiza o saldo da aplicação conforme o tipo da operação
        if (operacao.ehDeposito()) {
            aplicacao.registrarDeposito(operacao.getValor());
        } else {
            aplicacao.registrarResgate(operacao.getValor());
        }

        // Passo 2: guarda a operação no histórico
        operacoes.add(operacao);
    }

    /** Uso interno ao ler arquivo: devolve a operação à lista sem somar de novo no saldo já salvo. */
    public void restaurarOperacaoDoArquivo(OperacaoFinanceira operacao) {
        if (operacao != null && operacoes.size() < LIMITE_OPERACOES) {
            operacoes.add(operacao);
        }
    }

    /** Atualiza a aplicação na data de hoje (somente se hoje for segunda a sexta). */
    public void atualizarAplicacao() {
        atualizarAplicacao(LocalDate.now());
    }

    /**
     * Atualiza a aplicação até a data informada.
     * Regra do Item 4: usa DiaSemana (Item 3) e bloqueia sábado e domingo.
     */
    public void atualizarAplicacao(LocalDate dataAlvo) {
        if (dataAlvo == null) {
            throw new IllegalArgumentException("A data de atualização é obrigatória.");
        }

        // Passo 1: verifica com DiaSemana (Item 3) se a data é dia útil
        calendario.setData(dataAlvo.getDayOfMonth(), dataAlvo.getMonthValue(), dataAlvo.getYear());
        if (!calendario.ehDiaUtil()) {
            throw new IllegalStateException("Atualização permitida apenas de segunda a sexta. Data informada: " + calendario);
        }

        // Passo 2: manda a aplicação atualizar dia a dia até dataAlvo
        aplicacao.atualizarSaldo(dataAlvo);
    }

    /** Extrato padrão: operações dos últimos 30 dias até hoje. */
    public String getExtrato() {
        LocalDate hoje = LocalDate.now();
        return getExtrato(hoje.minusDays(30), hoje);
    }

    /** Polimorfismo (sobrecarga): extrato entre duas datas informadas como LocalDate. */
    public String getExtrato(LocalDate dataInicio, LocalDate dataFim) {
        if (dataInicio == null || dataFim == null || dataInicio.isAfter(dataFim)) {
            throw new IllegalArgumentException("Período inválido: a data inicial deve ser menor ou igual à final.");
        }

        // Passo 1: filtra apenas as operações que estão dentro do período
        List<OperacaoFinanceira> filtradas = new ArrayList<>();
        for (int i = 0; i < operacoes.size(); i++) {
            OperacaoFinanceira op = operacoes.get(i);
            LocalDate dataOp = op.getData();
            if (!dataOp.isBefore(dataInicio) && !dataOp.isAfter(dataFim)) {
                filtradas.add(op);
            }
        }

        // Passo 2: ordena as operações por data (da mais antiga para a mais recente)
        ordenarPorData(filtradas);

        // Passo 3: monta o texto do extrato com soma simples de Strings
        String texto = "Extrato da Aplicação [" + aplicacao.getNumeroAplicacao() + "] "
                + aplicacao.getNomeAplicacao() + "\n";
        texto += String.format("Período: %02d/%02d/%04d até %02d/%02d/%04d%n",
                dataInicio.getDayOfMonth(), dataInicio.getMonthValue(), dataInicio.getYear(),
                dataFim.getDayOfMonth(), dataFim.getMonthValue(), dataFim.getYear());

        if (filtradas.isEmpty()) {
            texto += "  (Nenhuma operação registrada neste período)\n";
        } else {
            for (int i = 0; i < filtradas.size(); i++) {
                texto += "  " + filtradas.get(i) + "\n";
            }
        }

        texto += String.format("Saldo Atual -> Bruto: R$ %.2f | Imposto: R$ %.2f | Líquido: R$ %.2f%n",
                aplicacao.getValorAtualBruto(),
                aplicacao.getImpostoAtualDevido(),
                aplicacao.getValorAtualLiquido());
        return texto;
    }

    /** Polimorfismo (sobrecarga): extrato informando dia, mês e ano de início e fim. */
    public String getExtrato(int diaIni, int mesIni, int anoIni, int diaFim, int mesFim, int anoFim) {
        return getExtrato(LocalDate.of(anoIni, mesIni, diaIni), LocalDate.of(anoFim, mesFim, diaFim));
    }

    /** Retorna o saldo líquido atual desta aplicação. */
    public double getSaldo() {
        return aplicacao.getValorAtualLiquido();
    }

    // Ordenação simples por data (Bubble Sort didático com dois laços for)
    private static void ordenarPorData(List<OperacaoFinanceira> lista) {
        for (int i = 0; i < lista.size(); i++) {
            for (int j = i + 1; j < lista.size(); j++) {
                if (lista.get(j).getData().isBefore(lista.get(i).getData())) {
                    OperacaoFinanceira temp = lista.get(i);
                    lista.set(i, lista.get(j));
                    lista.set(j, temp);
                }
            }
        }
    }

    // =========================================================================
    // 5. SALVAR E LER ARQUIVO (Item 4: arquivoSalvarDados e arquivoLerDados)
    // =========================================================================

    /** Salva esta aplicação e todas as suas operações em um arquivo texto. */
    public void arquivoSalvarDados(String caminhoArquivo) throws IOException {
        File arquivo = new File(caminhoArquivo);
        if (arquivo.getParentFile() != null) {
            arquivo.getParentFile().mkdirs();
        }
        try (PrintWriter escritor = new PrintWriter(new FileWriter(arquivo, StandardCharsets.UTF_8))) {
            escritor.println(aplicacao.toLinhaArquivo());
            for (int i = 0; i < operacoes.size(); i++) {
                escritor.println(operacoes.get(i).toLinhaArquivo());
            }
        }
    }

    /** Lê de um arquivo texto a aplicação e todas as suas operações. */
    public void arquivoLerDados(String caminhoArquivo) throws IOException {
        AplicacaoFinanceira novaAplicacao = null;
        List<OperacaoFinanceira> novasOperacoes = new ArrayList<>();

        try (BufferedReader leitor = new BufferedReader(new FileReader(caminhoArquivo, StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                linha = linha.trim();
                if (linha.startsWith("APLICACAO;")) {
                    novaAplicacao = AplicacaoFinanceira.fromLinhaArquivo(linha);
                } else if (linha.startsWith("OPERACAO;")) {
                    novasOperacoes.add(OperacaoFinanceira.fromLinhaArquivo(linha));
                }
            }
        }

        if (novaAplicacao == null) {
            throw new IOException("Nenhuma aplicação encontrada no arquivo: " + caminhoArquivo);
        }
        this.aplicacao = novaAplicacao;
        this.operacoes.clear();
        this.operacoes.addAll(novasOperacoes);
    }

    // =========================================================================
    // 6. GETTERS E SETTERS
    // =========================================================================

    public AplicacaoFinanceira getAplicacao() {
        return aplicacao;
    }

    public void setAplicacao(AplicacaoFinanceira aplicacao) {
        setCadastro(aplicacao);
    }

    public List<OperacaoFinanceira> getOperacoes() {
        return new ArrayList<>(operacoes);
    }

    public int getQuantidadeOperacoes() {
        return operacoes.size();
    }

    public DiaSemana getCalendario() {
        return calendario;
    }

    public void setCalendario(DiaSemana calendario) {
        if (calendario == null) {
            throw new IllegalArgumentException("O objeto DiaSemana é obrigatório.");
        }
        this.calendario = calendario;
    }

    // =========================================================================
    // 7. TEXTO DE EXIBIÇÃO (sobreposição do método toString)
    // =========================================================================

    @Override
    public String toString() {
        return aplicacao + " | Operações: " + operacoes.size() + "/" + LIMITE_OPERACOES;
    }
}
