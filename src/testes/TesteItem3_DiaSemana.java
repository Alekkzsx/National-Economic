package testes;

import modelo.DiaSemana;

import java.time.DayOfWeek;
import java.time.LocalDate;

/** Testes do Item 3 — DiaSemana (valida a fórmula em 100 anos de datas, nomes e polimorfismo). */
public class TesteItem3_DiaSemana {

    private static int codigoEsperado(DayOfWeek dow) {
        switch (dow) {
            case SATURDAY:  return 0;
            case SUNDAY:    return 1;
            case MONDAY:    return 2;
            case TUESDAY:   return 3;
            case WEDNESDAY: return 4;
            case THURSDAY:  return 5;
            case FRIDAY:    return 6;
            default: throw new IllegalStateException();
        }
    }

    public static void executar() {
        // Confere a fórmula do enunciado contra todos os dias de 1950 até 2050 (36.890 datas!)
        LocalDate data = LocalDate.of(1950, 1, 1);
        LocalDate fim = LocalDate.of(2050, 12, 31);
        while (!data.isAfter(fim)) {
            int calculado = DiaSemana.calcularDiaSemana(data.getDayOfMonth(), data.getMonthValue(), data.getYear());
            int esperado = codigoEsperado(data.getDayOfWeek());
            ExecutarTestes.verificar(calculado == esperado, "Divergência na data " + data);
            data = data.plusDays(1);
        }

        DiaSemana sabado = new DiaSemana(4, 4, 2026);
        ExecutarTestes.verificar(sabado.getDiaSemana() == 0, "04/04/2026 é Sábado (0)");
        ExecutarTestes.verificar("Sábado".equals(sabado.getNomeDiaSemana()), "Nome Sábado");
        ExecutarTestes.verificar(!sabado.ehDiaUtil(), "Sábado não é dia útil");
        ExecutarTestes.verificar("04/04/2026 (Sábado)".equals(sabado.toString()), "toString formatado");

        sabado.setCadastro(LocalDate.of(2026, 4, 6));
        ExecutarTestes.verificar(sabado.calcularDiaSemana() == 2, "06/04/2026 é Segunda (2)");
        ExecutarTestes.verificar(sabado.ehDiaUtil(), "Segunda é dia útil");
        ExecutarTestes.verificar("Sexta-feira".equals(DiaSemana.getNomeDiaSemana(10, 4, 2026)), "Sexta-feira");
    }
}
