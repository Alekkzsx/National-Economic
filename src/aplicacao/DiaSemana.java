package aplicacao;

import java.time.LocalDate;

/**
 * ITEM 3 — Descobre qual é o dia da semana de qualquer data (0 = Sábado até 6 = Sexta).
 *
 * Exemplo de uso:
 *   DiaSemana d = new DiaSemana(6, 4, 2026);
 *   System.out.println(d.getNomeDiaSemana()); // "Segunda-feira"
 *   System.out.println(d.ehDiaUtil());        // true (segunda a sexta)
 *
 * Classe passível de herança (não é final) e com métodos polimórficos (sobrecarga).
 */
public class DiaSemana {

    // =========================================================================
    // 1. CONSTANTES (código numérico de cada dia da semana conforme o enunciado)
    // =========================================================================
    public static final int SABADO  = 0;
    public static final int DOMINGO = 1;
    public static final int SEGUNDA = 2;
    public static final int TERCA   = 3;
    public static final int QUARTA  = 4;
    public static final int QUINTA  = 5;
    public static final int SEXTA   = 6;

    // Nomes em português na mesma ordem dos códigos 0 a 6
    private static final String[] NOMES_DIAS = {
        "Sábado",        // 0
        "Domingo",       // 1
        "Segunda-feira", // 2
        "Terça-feira",   // 3
        "Quarta-feira",  // 4
        "Quinta-feira",  // 5
        "Sexta-feira"    // 6
    };

    // =========================================================================
    // 2. ATRIBUTOS
    // =========================================================================
    private int dia; // 1 a 31
    private int mes; // 1 a 12
    private int ano; // ex.: 2026

    // =========================================================================
    // 3. CONSTRUTORES
    // =========================================================================

    /** Construtor vazio: começa com a data de hoje. */
    public DiaSemana() {
        LocalDate hoje = LocalDate.now();
        this.dia = hoje.getDayOfMonth();
        this.mes = hoje.getMonthValue();
        this.ano = hoje.getYear();
    }

    /** Construtor informando dia, mês e ano separados. */
    public DiaSemana(int dia, int mes, int ano) {
        validarData(dia, mes, ano);
        this.dia = dia;
        this.mes = mes;
        this.ano = ano;
    }

    /** Construtor recebendo uma data LocalDate (sobrecarga). */
    public DiaSemana(LocalDate data) {
        if (data == null) {
            throw new IllegalArgumentException("A data não pode ser nula.");
        }
        this.dia = data.getDayOfMonth();
        this.mes = data.getMonthValue();
        this.ano = data.getYear();
    }

    // =========================================================================
    // 4. REGRAS PRINCIPAIS (fórmula exata do Item 3 + polimorfismo)
    // =========================================================================

    /**
     * Fórmula oficial do enunciado (passos A até I) para descobrir o dia da semana.
     * Retorna: 0=Sábado, 1=Domingo, 2=Segunda, 3=Terça, 4=Quarta, 5=Quinta, 6=Sexta.
     */
    public static int calcularDiaSemana(int dia, int mes, int ano) {
        validarData(dia, mes, ano);

        // Passo A: ajuste para janeiro e fevereiro (divisão inteira)
        int a = (12 - mes) / 10;
        // Passo B: ano ajustado
        int b = ano - a;
        // Passo C: mês ajustado
        int c = mes + (12 * a);
        // Passo D: século
        int d = b / 100;
        // Passo E: correção de anos bissextos por século
        int e = d / 4;
        // Passo F: ajuste do calendário gregoriano
        int f = 2 - d + e;
        // Passo G: dias acumulados pelos anos
        int g = (int) (365.25 * b);
        // Passo H: dias acumulados pelos meses
        int h = (int) (30.6001 * (c + 1));
        // Passo I: soma final de todos os termos
        int i = (f + g) + (h + dia) + 5;

        // Resto da divisão por 7 garantindo resultado sempre entre 0 e 6
        return ((i % 7) + 7) % 7;
    }

    /** Polimorfismo (sobrecarga): calcula o dia da semana usando a data guardada no objeto. */
    public int calcularDiaSemana() {
        return calcularDiaSemana(this.dia, this.mes, this.ano);
    }

    /** Polimorfismo (sobrecarga): calcula o dia da semana a partir de um LocalDate. */
    public static int calcularDiaSemana(LocalDate data) {
        if (data == null) {
            throw new IllegalArgumentException("A data não pode ser nula.");
        }
        return calcularDiaSemana(data.getDayOfMonth(), data.getMonthValue(), data.getYear());
    }

    /** Devolve o nome em português do código de 0 a 6. */
    public static String nomeDoDia(int codigo) {
        if (codigo < 0 || codigo > 6) {
            throw new IllegalArgumentException("Código do dia da semana deve ser entre 0 e 6.");
        }
        return NOMES_DIAS[codigo];
    }

    /** Polimorfismo: devolve o nome do dia da semana da data guardada neste objeto. */
    public String getNomeDiaSemana() {
        return nomeDoDia(calcularDiaSemana());
    }

    /** Polimorfismo: devolve o nome do dia da semana informando dia, mês e ano. */
    public static String getNomeDiaSemana(int dia, int mes, int ano) {
        return nomeDoDia(calcularDiaSemana(dia, mes, ano));
    }

    /** Polimorfismo: devolve o nome do dia da semana a partir de um LocalDate. */
    public static String getNomeDiaSemana(LocalDate data) {
        return nomeDoDia(calcularDiaSemana(data));
    }

    /** Retorna true se a data guardada for dia útil (Segunda=2 até Sexta=6). */
    public boolean ehDiaUtil() {
        int codigo = calcularDiaSemana();
        return codigo >= SEGUNDA && codigo <= SEXTA;
    }

    /** Polimorfismo: verifica se dia/mês/ano é dia útil (Segunda a Sexta). */
    public static boolean ehDiaUtil(int dia, int mes, int ano) {
        int codigo = calcularDiaSemana(dia, mes, ano);
        return codigo >= SEGUNDA && codigo <= SEXTA;
    }

    /** Polimorfismo: verifica se um LocalDate é dia útil (Segunda a Sexta). */
    public static boolean ehDiaUtil(LocalDate data) {
        int codigo = calcularDiaSemana(data);
        return codigo >= SEGUNDA && codigo <= SEXTA;
    }

    // Garante que a data realmente existe no calendário (ex.: rejeita 31/02/2026)
    private static void validarData(int dia, int mes, int ano) {
        LocalDate.of(ano, mes, dia);
    }

    // =========================================================================
    // 5. GETTERS E SETTERS
    // =========================================================================

    public int getDia() {
        return dia;
    }

    public void setDia(int dia) {
        validarData(dia, this.mes, this.ano);
        this.dia = dia;
    }

    public int getMes() {
        return mes;
    }

    public void setMes(int mes) {
        validarData(this.dia, mes, this.ano);
        this.mes = mes;
    }

    public int getAno() {
        return ano;
    }

    public void setAno(int ano) {
        validarData(this.dia, this.mes, ano);
        this.ano = ano;
    }

    /** Atualiza dia, mês e ano de uma só vez. */
    public void setData(int dia, int mes, int ano) {
        validarData(dia, mes, ano);
        this.dia = dia;
        this.mes = mes;
        this.ano = ano;
    }

    /** Converte a data guardada para LocalDate. */
    public LocalDate toLocalDate() {
        return LocalDate.of(ano, mes, dia);
    }

    // =========================================================================
    // 6. TEXTO DE EXIBIÇÃO (sobreposição do método toString)
    // =========================================================================

    @Override
    public String toString() {
        return String.format("%02d/%02d/%04d - %s (%d)",
                dia, mes, ano, getNomeDiaSemana(), calcularDiaSemana());
    }
}
