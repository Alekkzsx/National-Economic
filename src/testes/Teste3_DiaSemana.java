package testes;

import aplicacao.DiaSemana;

import java.time.DayOfWeek;
import java.time.LocalDate;

/** Testes do ITEM 3 — DiaSemana (fórmula exata validada em 100 anos de datas!). */
public class Teste3_DiaSemana {

    public static void executar() {
        // 1. Datas conhecidas (0=Sábado, 1=Domingo, 2=Segunda .. 6=Sexta)
        assert DiaSemana.calcularDiaSemana(4, 4, 2026) == DiaSemana.SABADO;
        assert DiaSemana.calcularDiaSemana(5, 4, 2026) == DiaSemana.DOMINGO;
        assert DiaSemana.calcularDiaSemana(6, 4, 2026) == DiaSemana.SEGUNDA;
        assert !DiaSemana.ehDiaUtil(4, 4, 2026) : "Sábado não é dia útil";
        assert !DiaSemana.ehDiaUtil(5, 4, 2026) : "Domingo não é dia útil";
        assert DiaSemana.ehDiaUtil(6, 4, 2026)  : "Segunda é dia útil";

        // 2. Validação da fórmula oficial em TODOS os dias entre 1950 e 2050 (~36.890 datas)
        LocalDate data = LocalDate.of(1950, 1, 1);
        LocalDate fim = LocalDate.of(2050, 12, 31);
        int totalVerificado = 0;

        while (!data.isAfter(fim)) {
            int esperado = converterParaCodigoEnunciado(data.getDayOfWeek());
            int calculado = DiaSemana.calcularDiaSemana(data);
            assert calculado == esperado : "Divergência na data " + data;
            totalVerificado++;
            data = data.plusDays(1);
        }

        // 3. Polimorfismo e toString()
        DiaSemana obj = new DiaSemana(6, 4, 2026);
        assert obj.getNomeDiaSemana().equals("Segunda-feira");
        assert obj.toString().contains("06/04/2026") && obj.toString().contains("Segunda-feira");

        System.out.println("[OK] Teste 3 — DiaSemana (fórmula exata validada em " + totalVerificado + " datas)");
    }

    private static int converterParaCodigoEnunciado(DayOfWeek dow) {
        switch (dow) {
            case SATURDAY:  return DiaSemana.SABADO;
            case SUNDAY:    return DiaSemana.DOMINGO;
            case MONDAY:    return DiaSemana.SEGUNDA;
            case TUESDAY:   return DiaSemana.TERCA;
            case WEDNESDAY: return DiaSemana.QUARTA;
            case THURSDAY:  return DiaSemana.QUINTA;
            case FRIDAY:    return DiaSemana.SEXTA;
            default:        return -1;
        }
    }
}
