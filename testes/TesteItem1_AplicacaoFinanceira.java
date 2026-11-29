package testes;

import modelo.AplicacaoFinanceira;

import java.time.LocalDate;

/** Testes do Item 1 — AplicacaoFinanceira (19 atributos, taxas 30d, IOF, IR, carência e herança). */
public class TesteItem1_AplicacaoFinanceira {

    // Subclasse de exemplo provando que AplicacaoFinanceira é passível de herança
    static class AplicacaoIsenta extends AplicacaoFinanceira {
        public AplicacaoIsenta(String nome, String numero, double valor, double taxaMensal) {
            super(nome, numero, valor, taxaMensal,
                    RENDIMENTO_DIARIO, 0, 0, RESGATE_DIARIO, IOF_ISENTO, IR_ISENTO, LocalDate.of(2026, 4, 1));
        }

        @Override
        public String toString() {
            return "[ISENTA] " + super.toString();
        }
    }

    public static void executar() {
        // 1) Sincronização taxa mensal <-> taxa diária (30 dias)
        AplicacaoFinanceira app = new AplicacaoFinanceira("CDB Teste", "APP-1", 1000.0, 3.0);
        ExecutarTestes.verificarIgual(0.1, app.getTaxaDiaria(), "taxaDiaria = taxaMensal / 30");
        app.setTaxaDiaria(0.05);
        ExecutarTestes.verificarIgual(1.5, app.getTaxaMensal(), "taxaMensal = taxaDiaria * 30");

        // 2) incrementarDia() e incrementarDiaAplicacao() / incrementarDiaAplicação()
        app.incrementarDia();
        app.incrementarDiaAplicacao();
        app.incrementarDiaAplicação();
        ExecutarTestes.verificar(app.getDiasCorridos() == 1, "diasCorridos == 1");
        ExecutarTestes.verificar(app.getDiasEfetivos() == 2, "diasEfetivos == 2");

        // 3) Dia zero, fim de semana e dia útil
        AplicacaoFinanceira cdb = new AplicacaoFinanceira(
                "CDB Diário", "APP-2", 1000.0, 3.0,
                AplicacaoFinanceira.RENDIMENTO_DIARIO, 0, 0,
                AplicacaoFinanceira.RESGATE_DIARIO,
                AplicacaoFinanceira.IOF_ISENTO, AplicacaoFinanceira.IR_ISENTO,
                LocalDate.of(2026, 4, 3)); // sexta

        cdb.atualizarSaldo(LocalDate.of(2026, 4, 3)); // dia zero não rende
        ExecutarTestes.verificar(cdb.getDiasCorridos() == 0, "Dia zero não conta dia corrido");
        ExecutarTestes.verificarIgual(1000.0, cdb.getValorAtualBruto(), "Dia zero não gera juros");

        cdb.atualizarSaldo(LocalDate.of(2026, 4, 6)); // sáb + dom (não rendem) + seg (rende 0.1% = R$ 1)
        ExecutarTestes.verificar(cdb.getDiasCorridos() == 3, "3 dias corridos");
        ExecutarTestes.verificar(cdb.getDiasEfetivos() == 1, "1 dia útil");
        ExecutarTestes.verificarIgual(1001.0, cdb.getValorAtualBruto(), "Rendimento de 1 dia útil");

        // 4) IOF (0, 1, 2) e IR regressivo (4 faixas)
        AplicacaoFinanceira trib = new AplicacaoFinanceira("Tesouro", "APP-3", 1000.0, 3.0);
        trib.setRendimentoAtualBruto(100.0);
        trib.setDiasCorridos(15);
        ExecutarTestes.verificarIgual(3.50, trib.calcularValorIOF(), "IOF 3.5% antes de 30 dias");
        ExecutarTestes.verificarIgual(21.71, trib.calcularValorIR(3.50), "IR 22.5% até 180 dias");

        trib.setDiasCorridos(30);
        ExecutarTestes.verificarIgual(0.0, trib.calcularValorIOF(), "IOF isento a partir de 30 dias");
        ExecutarTestes.verificarIgual(22.50, trib.calcularValorIR(0.0), "IR 22.5% aos 30 dias");

        trib.setDiasCorridos(200);
        ExecutarTestes.verificarIgual(20.00, trib.calcularValorIR(0.0), "IR 20% (181..360 dias)");

        trib.setDiasCorridos(400);
        ExecutarTestes.verificarIgual(17.50, trib.calcularValorIR(0.0), "IR 17.5% (361..720 dias)");

        trib.setDiasCorridos(721);
        ExecutarTestes.verificarIgual(15.00, trib.calcularValorIR(0.0), "IR 15% (acima de 720 dias)");

        trib.setIof(AplicacaoFinanceira.IOF_SEMPRE);
        ExecutarTestes.verificarIgual(3.50, trib.calcularValorIOF(), "IOF opção 2 sempre cobra 3.5%");

        // 5) Carência e resgate
        AplicacaoFinanceira lci = new AplicacaoFinanceira(
                "LCI", "APP-4", 1000.0, 1.0, 0, 60, 10, 0, 0, 0, LocalDate.of(2026, 4, 1));
        ExecutarTestes.verificar(!lci.podeResgatar(), "Bloqueia resgate antes da carência");
        lci.setDiasCorridos(10);
        lci.registrarResgate(200.0);
        ExecutarTestes.verificarIgual(200.0, lci.getValorResgate(), "valorResgate acumulado");
        ExecutarTestes.verificarIgual(800.0, lci.getValorAtualLiquido(), "Saldo líquido após resgate");

        // 6) Serialização em arquivo e herança
        AplicacaoFinanceira restaurada = AplicacaoFinanceira.fromLinhaArquivo(cdb.toLinhaArquivo());
        ExecutarTestes.verificarIgual(cdb.getValorAtualLiquido(), restaurada.getValorAtualLiquido(), "Saldo restaurado");

        AplicacaoFinanceira polimorfica = new AplicacaoIsenta("LCI Especial", "LCI-1", 500.0, 1.2);
        ExecutarTestes.verificar(polimorfica.toString().startsWith("[ISENTA]"), "Herança e @Override toString");
    }
}
