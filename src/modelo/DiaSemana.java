package modelo;

import java.time.LocalDate;

/**
 * ITEM 3 — Calcula o dia da semana a partir de dia, mês e ano.
 *
 * Código numérico exigido no enunciado:
 *   0 = Sábado       1 = Domingo      2 = Segunda-feira
 *   3 = Terça-feira  4 = Quarta-feira 5 = Quinta-feira
 *   6 = Sexta-feira
 *
 * Classe passível de herança, com métodos polimórficos e toString() sobrescrito.
 */
public class DiaSemana {

    // Nomes dos dias na mesma ordem dos códigos 0 a 6
    private static final String[] NOMES = {
        "Sábado", "Domingo", "Segunda-feira", "Terça-feira",
        "Quarta-feira", "Quinta-feira", "Sexta-feira"
    };

    // Atributos obrigatórios do Item 3
    private int dia;
    private int mes;
    private int ano;
    private int diaSemana; // valor de 0 a 6

    // Construtores ------------------------------------------------------------

    /** Cria com a data de hoje (também permite herança sem parâmetros). */
    public DiaSemana() {
        LocalDate hoje = LocalDate.now();
        aplicarData(hoje.getDayOfMonth(), hoje.getMonthValue(), hoje.getYear());
    }

    /** Cria validando dia, mês e ano e já calculando o dia da semana. */
    public DiaSemana(int dia, int mes, int ano) {
        aplicarData(dia, mes, ano);
    }

    /** Cria a partir de um LocalDate do Java. */
    public DiaSemana(LocalDate data) {
        if (data == null) {
            throw new IllegalArgumentException("A data não pode ser nula.");
        }
        aplicarData(data.getDayOfMonth(), data.getMonthValue(), data.getYear());
    }

    // Valida a data e atualiza os 4 atributos de uma só vez
    private void aplicarData(int dia, int mes, int ano) {
        LocalDate.of(ano, mes, dia); // garante que a data existe (ex.: rejeita 31/02)
        this.dia = dia;
        this.mes = mes;
        this.ano = ano;
        this.diaSemana = calcularDiaSemana(dia, mes, ano);
    }

    // Cadastro (Polimorfismo 1: duas versões de setCadastro) ------------------

    /** Cadastra a data informando dia, mês e ano inteiros. */
    public void setCadastro(int dia, int mes, int ano) {
        aplicarData(dia, mes, ano);
    }

    /** Cadastra a data informando um LocalDate. */
    public void setCadastro(LocalDate data) {
        if (data == null) {
            throw new IllegalArgumentException("A data não pode ser nula.");
        }
        aplicarData(data.getDayOfMonth(), data.getMonthValue(), data.getYear());
    }

    // Cálculo do dia da semana (Polimorfismo 2) -------------------------------

    /**
     * Fórmula exata do enunciado (Item 3).
     * Recebe dia, mês e ano e devolve um número de 0 (Sábado) a 6 (Sexta-feira).
     */
    public static int calcularDiaSemana(int dia, int mes, int ano) {
        LocalDate.of(ano, mes, dia); // valida se a data existe no calendário

        int a = (12 - mes) / 10;          // 1 para janeiro/fevereiro, 0 para os demais meses
        int b = ano - a;                  // ajusta o ano quando for janeiro/fevereiro
        int c = mes + (12 * a);           // janeiro vira 13 e fevereiro vira 14
        int d = b / 100;                  // século
        int e = d / 4;                    // ajuste de séculos bissextos
        int f = 2 - d + e;                // correção gregoriana
        int g = (int) (365.25 * b);       // dias acumulados dos anos
        int h = (int) (30.6001 * (c + 1));// dias acumulados dos meses
        int i = (f + g) + (h + dia) + 5;  // total de dias com deslocamento para 0 = Sábado

        // Garante resultado sempre entre 0 e 6
        return ((i % 7) + 7) % 7;
    }

    /** Recalcula e devolve o código (0 a 6) da data guardada neste objeto. */
    public int calcularDiaSemana() {
        this.diaSemana = calcularDiaSemana(this.dia, this.mes, this.ano);
        return this.diaSemana;
    }

    /** Calcula o código (0 a 6) para um LocalDate sem alterar este objeto. */
    public static int calcularDiaSemana(LocalDate data) {
        if (data == null) {
            throw new IllegalArgumentException("A data não pode ser nula.");
        }
        return calcularDiaSemana(data.getDayOfMonth(), data.getMonthValue(), data.getYear());
    }

    // Nome por extenso (Polimorfismo 3) e Dia Útil ----------------------------

    /** Retorna o nome do dia da semana deste objeto (ex.: "Segunda-feira"). */
    public String getNomeDiaSemana() {
        return NOMES[this.diaSemana];
    }

    /** Retorna o nome do dia da semana de qualquer data informada. */
    public static String getNomeDiaSemana(int dia, int mes, int ano) {
        return NOMES[calcularDiaSemana(dia, mes, ano)];
    }

    /** Retorna true se for dia útil (Segunda = 2 até Sexta = 6). */
    public boolean ehDiaUtil() {
        return this.diaSemana >= 2 && this.diaSemana <= 6;
    }

    /** Retorna true se a data (dia, mês, ano) for dia útil (segunda a sexta). */
    public static boolean ehDiaUtil(int dia, int mes, int ano) {
        int codigo = calcularDiaSemana(dia, mes, ano);
        return codigo >= 2 && codigo <= 6;
    }

    /** Retorna true se o LocalDate informado for dia útil (segunda a sexta). */
    public static boolean ehDiaUtil(LocalDate data) {
        int codigo = calcularDiaSemana(data);
        return codigo >= 2 && codigo <= 6;
    }

    // Getters e Setters de todos os atributos ---------------------------------

    public int getDia() { return dia; }
    public void setDia(int dia) { aplicarData(dia, this.mes, this.ano); }

    public int getMes() { return mes; }
    public void setMes(int mes) { aplicarData(this.dia, mes, this.ano); }

    public int getAno() { return ano; }
    public void setAno(int ano) { aplicarData(this.dia, this.mes, ano); }

    public int getDiaSemana() { return diaSemana; }
    public void setDiaSemana(int diaSemana) {
        if (diaSemana < 0 || diaSemana > 6) {
            throw new IllegalArgumentException("O dia da semana deve ser entre 0 e 6.");
        }
        this.diaSemana = diaSemana;
    }

    public LocalDate getData() { return LocalDate.of(ano, mes, dia); }

    @Override
    public String toString() {
        return String.format("%02d/%02d/%04d (%s)", dia, mes, ano, getNomeDiaSemana());
    }
}
