package modelo;

import java.time.LocalDate;
import java.util.Locale;

/**
 * ITEM 2 — Representa UMA operação financeira (um lançamento de depósito ou resgate).
 *
 * Atributos obrigatórios:
 *   - dia, mes, ano (data da operação)
 *   - valor (em R$)
 *   - descricao (motivo do lançamento)
 *   - tipo ("DEPOSITO" ou "RESGATE")
 *
 * Classe passível de herança.
 */
public class OperacaoFinanceira {

    public static final String TIPO_DEPOSITO = "DEPOSITO";
    public static final String TIPO_RESGATE = "RESGATE";

    private int dia;
    private int mes;
    private int ano;
    private double valor;
    private String descricao;
    private String tipo;

    // Construtores ------------------------------------------------------------

    /** Cria uma operação vazia na data de hoje (facilita herança). */
    public OperacaoFinanceira() {
        LocalDate hoje = LocalDate.now();
        this.dia = hoje.getDayOfMonth();
        this.mes = hoje.getMonthValue();
        this.ano = hoje.getYear();
        this.valor = 0.0;
        this.descricao = "";
        this.tipo = TIPO_DEPOSITO;
    }

    /** Cria uma operação de DEPÓSITO com data, valor e descrição. */
    public OperacaoFinanceira(int dia, int mes, int ano, double valor, String descricao) {
        aplicarDados(dia, mes, ano, valor, descricao, TIPO_DEPOSITO);
    }

    /** Cria uma operação escolhendo o tipo (DEPOSITO ou RESGATE). */
    public OperacaoFinanceira(int dia, int mes, int ano, double valor, String descricao, String tipo) {
        aplicarDados(dia, mes, ano, valor, descricao, tipo);
    }

    // Valida todos os campos antes de alterar o objeto
    private void aplicarDados(int dia, int mes, int ano, double valor, String descricao, String tipo) {
        LocalDate.of(ano, mes, dia); // valida se a data existe no calendário
        double valorArredondado = AplicacaoFinanceira.arredondar(valor);
        if (valorArredondado <= 0) {
            throw new IllegalArgumentException("O valor da operação deve ser maior que zero.");
        }
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new IllegalArgumentException("A descrição da operação não pode ficar vazia.");
        }
        String tipoLimpo = validarTipo(tipo);

        this.dia = dia;
        this.mes = mes;
        this.ano = ano;
        this.valor = valorArredondado;
        this.descricao = descricao.trim();
        this.tipo = tipoLimpo;
    }

    private static String validarTipo(String tipo) {
        if (tipo == null) {
            throw new IllegalArgumentException("Informe DEPOSITO ou RESGATE.");
        }
        String limpo = tipo.trim().toUpperCase();
        if (!TIPO_DEPOSITO.equals(limpo) && !TIPO_RESGATE.equals(limpo)) {
            throw new IllegalArgumentException("Tipo inválido: use DEPOSITO ou RESGATE.");
        }
        return limpo;
    }

    // Cadastro (com sobrecarga polimórfica) -----------------------------------

    /** Cadastra os dados da operação (assume DEPOSITO). */
    public void setCadastro(int dia, int mes, int ano, double valor, String descricao) {
        aplicarDados(dia, mes, ano, valor, descricao, TIPO_DEPOSITO);
    }

    /** Cadastra os dados completos da operação (DEPOSITO ou RESGATE). */
    public void setCadastro(int dia, int mes, int ano, double valor, String descricao, String tipo) {
        aplicarDados(dia, mes, ano, valor, descricao, tipo);
    }

    // Auxiliares e conversão para arquivo texto -------------------------------

    public boolean ehDeposito() { return TIPO_DEPOSITO.equals(this.tipo); }
    public boolean ehResgate() { return TIPO_RESGATE.equals(this.tipo); }
    public LocalDate getData() { return LocalDate.of(ano, mes, dia); }
    public String getDataFormatada() { return String.format("%02d/%02d/%04d", dia, mes, ano); }

    /** Converte esta operação para 1 linha de arquivo: OPERACAO;dia;mes;ano;valor;tipo;descricao */
    public String toLinhaArquivo() {
        String descSegura = descricao.replace(";", ",").replace("\n", " ").replace("\r", " ");
        return String.format(Locale.US, "OPERACAO;%d;%d;%d;%.2f;%s;%s",
                dia, mes, ano, valor, tipo, descSegura);
    }

    /** Reconstrói uma OperacaoFinanceira a partir de uma linha salva no arquivo. */
    public static OperacaoFinanceira fromLinhaArquivo(String linha) {
        String[] p = linha.split(";", 7);
        if (p.length < 7 || !"OPERACAO".equals(p[0])) {
            throw new IllegalArgumentException("Linha de operação inválida: " + linha);
        }
        return new OperacaoFinanceira(
                Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]),
                Double.parseDouble(p[4]), p[6], p[5]);
    }

    // Getters e Setters de todos os atributos ---------------------------------

    public int getDia() { return dia; }
    public void setDia(int dia) { LocalDate.of(ano, mes, dia); this.dia = dia; }

    public int getMes() { return mes; }
    public void setMes(int mes) { LocalDate.of(ano, mes, dia); this.mes = mes; }

    public int getAno() { return ano; }
    public void setAno(int ano) { LocalDate.of(ano, mes, dia); this.ano = ano; }

    public double getValor() { return valor; }
    public void setValor(double valor) {
        double v = AplicacaoFinanceira.arredondar(valor);
        if (v <= 0) {
            throw new IllegalArgumentException("O valor da operação deve ser maior que zero.");
        }
        this.valor = v;
    }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) {
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new IllegalArgumentException("A descrição não pode ficar vazia.");
        }
        this.descricao = descricao.trim();
    }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = validarTipo(tipo); }

    @Override
    public String toString() {
        return String.format("%s | %-8s | R$ %.2f | %s",
                getDataFormatada(), tipo, valor, descricao);
    }
}
