package aplicacao;

import java.time.LocalDate;
import java.util.Locale;

/**
 * ITEM 2 — Representa UM lançamento financeiro (depósito ou resgate) feito em uma data.
 *
 * Exemplo de uso:
 *   OperacaoFinanceira op = new OperacaoFinanceira(10, 4, 2026, 500.00, "Aporte mensal", "DEPOSITO");
 *   System.out.println(op); // 10/04/2026 | DEPOSITO | R$ 500,00 | Aporte mensal
 *
 * Classe passível de herança (não é final).
 */
public class OperacaoFinanceira {

    // =========================================================================
    // 1. CONSTANTES (os 2 tipos possíveis de operação)
    // =========================================================================
    public static final String TIPO_DEPOSITO = "DEPOSITO";
    public static final String TIPO_RESGATE  = "RESGATE";

    // =========================================================================
    // 2. ATRIBUTOS (todos os campos pedidos no Item 2)
    // =========================================================================
    private int dia;            // Dia da operação (1 a 31)
    private int mes;            // Mês da operação (1 a 12)
    private int ano;            // Ano da operação (ex.: 2026)
    private double valor;       // Valor da operação em reais (R$)
    private String descricao;   // Texto curto explicando o lançamento
    private String tipo;        // "DEPOSITO" ou "RESGATE"

    // =========================================================================
    // 3. CONSTRUTORES
    // =========================================================================

    /** Construtor vazio: inicializa com a data de hoje e tipo DEPOSITO. */
    public OperacaoFinanceira() {
        LocalDate hoje = LocalDate.now();
        this.dia = hoje.getDayOfMonth();
        this.mes = hoje.getMonthValue();
        this.ano = hoje.getYear();
        this.valor = 0.0;
        this.descricao = "";
        this.tipo = TIPO_DEPOSITO;
    }

    /** Construtor rápido para um depósito (não precisa informar o tipo). */
    public OperacaoFinanceira(int dia, int mes, int ano, double valor, String descricao) {
        inicializar(dia, mes, ano, valor, descricao, TIPO_DEPOSITO);
    }

    /** Construtor completo informando data, valor, descrição e tipo ("DEPOSITO" ou "RESGATE"). */
    public OperacaoFinanceira(int dia, int mes, int ano, double valor, String descricao, String tipo) {
        inicializar(dia, mes, ano, valor, descricao, tipo);
    }

    // Valida e preenche todos os campos (privado para não dar aviso de herança no construtor)
    private void inicializar(int dia, int mes, int ano, double valor, String descricao, String tipo) {
        // Passo 1: valida se a data existe no calendário
        LocalDate.of(ano, mes, dia);

        // Passo 2: valida valor, descrição e tipo
        double valorArredondado = AplicacaoFinanceira.arredondar(valor);
        if (valorArredondado <= 0) {
            throw new IllegalArgumentException("O valor da operação deve ser maior que zero.");
        }
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new IllegalArgumentException("A descrição da operação é obrigatória.");
        }
        String tipoLimpo = normalizarTipo(tipo);

        // Passo 3: grava nos atributos
        this.dia = dia;
        this.mes = mes;
        this.ano = ano;
        this.valor = valorArredondado;
        this.descricao = descricao.trim();
        this.tipo = tipoLimpo;
    }

    // =========================================================================
    // 4. REGRAS PRINCIPAIS (setCadastro polimórfico + checagens de tipo)
    // =========================================================================

    /** Cadastra uma operação de depósito (polimorfismo por sobrecarga). */
    public void setCadastro(int dia, int mes, int ano, double valor, String descricao) {
        inicializar(dia, mes, ano, valor, descricao, TIPO_DEPOSITO);
    }

    /** Cadastra uma operação informando também o tipo (DEPOSITO ou RESGATE). */
    public void setCadastro(int dia, int mes, int ano, double valor, String descricao, String tipo) {
        inicializar(dia, mes, ano, valor, descricao, tipo);
    }

    /** Retorna true se esta operação for um depósito. */
    public boolean ehDeposito() {
        return TIPO_DEPOSITO.equals(this.tipo);
    }

    /** Retorna true se esta operação for um resgate. */
    public boolean ehResgate() {
        return TIPO_RESGATE.equals(this.tipo);
    }

    /** Devolve a data da operação como LocalDate (ajuda na ordenação do extrato). */
    public LocalDate getData() {
        return LocalDate.of(ano, mes, dia);
    }

    // Aceita "DEPOSITO", "depósito", "RESGATE" ou "resgate" e padroniza
    private static String normalizarTipo(String tipo) {
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo da operação obrigatório (DEPOSITO ou RESGATE).");
        }
        String texto = tipo.trim().toUpperCase();
        if ("DEPOSITO".equals(texto) || "DEPÓSITO".equals(texto)) {
            return TIPO_DEPOSITO;
        }
        if ("RESGATE".equals(texto)) {
            return TIPO_RESGATE;
        }
        throw new IllegalArgumentException("Tipo inválido: use DEPOSITO ou RESGATE.");
    }

    // =========================================================================
    // 5. SALVAR E LER ARQUIVO (formato texto simples separado por ;)
    // =========================================================================

    /** Transforma esta operação em 1 linha de texto para gravar no arquivo .txt. */
    public String toLinhaArquivo() {
        String descricaoLimpa = descricao.replace(";", ",").replace("\n", " ");
        return String.format(Locale.US, "OPERACAO;%d;%d;%d;%.2f;%s;%s",
                dia, mes, ano, valor, tipo, descricaoLimpa);
    }

    /** Reconstrói uma OperacaoFinanceira a partir de 1 linha lida do arquivo .txt. */
    public static OperacaoFinanceira fromLinhaArquivo(String linha) {
        String[] partes = linha.split(";", -1);
        if (partes.length < 7 || !"OPERACAO".equals(partes[0])) {
            throw new IllegalArgumentException("Linha de operação inválida no arquivo: " + linha);
        }
        int d = Integer.parseInt(partes[1]);
        int m = Integer.parseInt(partes[2]);
        int a = Integer.parseInt(partes[3]);
        double v = Double.parseDouble(partes[4]);
        String t = partes[5];
        String desc = partes[6];
        return new OperacaoFinanceira(d, m, a, v, desc, t);
    }

    // =========================================================================
    // 6. GETTERS E SETTERS (para todos os atributos)
    // =========================================================================

    public int getDia() {
        return dia;
    }

    public void setDia(int dia) {
        LocalDate.of(this.ano, this.mes, dia);
        this.dia = dia;
    }

    public int getMes() {
        return mes;
    }

    public void setMes(int mes) {
        LocalDate.of(this.ano, mes, this.dia);
        this.mes = mes;
    }

    public int getAno() {
        return ano;
    }

    public void setAno(int ano) {
        LocalDate.of(ano, this.mes, this.dia);
        this.ano = ano;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        double v = AplicacaoFinanceira.arredondar(valor);
        if (v <= 0) {
            throw new IllegalArgumentException("O valor da operação deve ser maior que zero.");
        }
        this.valor = v;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new IllegalArgumentException("A descrição da operação é obrigatória.");
        }
        this.descricao = descricao.trim();
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = normalizarTipo(tipo);
    }

    // =========================================================================
    // 7. TEXTO DE EXIBIÇÃO (sobreposição do método toString)
    // =========================================================================

    @Override
    public String toString() {
        return String.format("%02d/%02d/%04d | %-8s | R$ %10.2f | %s",
                dia, mes, ano, tipo, valor, descricao);
    }
}
