package testes;

import aplicacao.AplicacaoFinanceira;

import java.time.LocalDate;

/** Testes do ITEM 1 — AplicacaoFinanceira (19 atributos, taxas 30d, juros, IOF, IR, herança). */
public class Teste1_Aplicacao {

    // Exemplo real de HERANÇA + SOBREPOSIÇÃO DE MÉTODOS sobre AplicacaoFinanceira
    static class AplicacaoIsenta extends AplicacaoFinanceira {
        public AplicacaoIsenta(String nome, String numero, double valor, double taxaMensal) {
            super(nome, numero, valor, taxaMensal,
                    RENDIMENTO_DIARIO, 0, 0, RESGATE_DIARIO, IOF_ISENTO, IR_ISENTO,
                    LocalDate.of(2026, 4, 1));
        }

        @Override
        public double calcularValorIOF() {
            return 0.0;
        }

        @Override
        public double calcularValorIR(double valorIOF) {
            return 0.0;
        }
    }

    public static void executar() {
        // 1. Sincronização automática de taxa mensal <-> taxa diária (mês de 30 dias)
        AplicacaoFinanceira app = new AplicacaoFinanceira("CDB Diário", "APP-101", 1000.00, 3.0);
        assert Math.abs(app.getTaxaDiaria() - 0.1) < 0.0001 : "Taxa diária deveria ser 0.1%/dia";
        app.setTaxaDiaria(0.2);
        assert Math.abs(app.getTaxaMensal() - 6.0) < 0.0001 : "Taxa mensal deveria ser 6.0%/mês";

        // 2. Incrementar dias corridos e efetivos (incluindo o alias com acento do enunciado)
        app.setTaxaMensal(3.0); // volta para 0.1%/dia
        app.atualizarSaldo(true);
        assert app.getDiasCorridos() == 1 : "Dias corridos deveria ser 1";
        assert app.getDiasEfetivos() == 1 : "Dias efetivos deveria ser 1";
        assert app.getRendimentoAtualBruto() == 1.00 : "Rendimento bruto esperado: R$ 1.00";
        app.incrementarDiaAplicação();
        assert app.getDiasEfetivos() == 2 : "Alias incrementarDiaAplicação deve somar diasEfetivos";

        // 3. IOF (0=isento, 1=3.5% até 29d e isento a partir de 30d, 2=3.5% sempre) e IR regressivo
        AplicacaoFinanceira appImpostos = new AplicacaoFinanceira(
                "CDB Impostos", "APP-102", 10000.00, 3.0,
                AplicacaoFinanceira.RENDIMENTO_DIARIO, 0, 0,
                AplicacaoFinanceira.RESGATE_DIARIO,
                AplicacaoFinanceira.IOF_ATE_30_DIAS,
                AplicacaoFinanceira.IR_TABELA_REGRESSIVA,
                LocalDate.of(2026, 4, 1));
        appImpostos.atualizarSaldo(true); // dia 1: juros = R$ 10.00
        assert appImpostos.calcularValorIOF() == 0.35 : "IOF de 3.5% sobre R$ 10.00 = R$ 0.35";
        assert appImpostos.calcularValorIR(0.35) == 2.17 : "IR de 22.5% sobre R$ 9.65 = R$ 2.17";
        assert appImpostos.getImpostoAtualDevido() == 2.52 : "Imposto total = 0.35 + 2.17 = 2.52";

        // Ao completar 30 dias corridos, IOF opção 1 zera
        appImpostos.setDiasCorridos(30);
        assert appImpostos.calcularValorIOF() == 0.0 : "IOF opção 1 deve zerar a partir de 30 dias";
        // Faixas de IR regressivo: 181-360d (20%), 361-720d (17.5%), >720d (15%)
        appImpostos.setDiasCorridos(200);
        assert appImpostos.calcularValorIR(0.0) == 2.00 : "IR 20% sobre R$ 10.00 = R$ 2.00";
        appImpostos.setDiasCorridos(400);
        assert appImpostos.calcularValorIR(0.0) == 1.75 : "IR 17.5% sobre R$ 10.00 = R$ 1.75";
        appImpostos.setDiasCorridos(800);
        assert appImpostos.calcularValorIR(0.0) == 1.50 : "IR 15% sobre R$ 10.00 = R$ 1.50";

        // 4. Dia útil via DiaSemana + vencimento + carência de resgate
        AplicacaoFinanceira appPrazo = new AplicacaoFinanceira(
                "CDB Prazo Curto", "APP-103", 1000.00, 3.0,
                AplicacaoFinanceira.RENDIMENTO_DIARIO, 5, 3,
                AplicacaoFinanceira.RESGATE_DIARIO,
                AplicacaoFinanceira.IOF_ISENTO,
                AplicacaoFinanceira.IR_ISENTO,
                LocalDate.of(2026, 4, 3)); // sexta-feira (dia zero)
        // Sáb 04/04 (não rende), Dom 05/04 (não rende), Seg 06/04 (rende), Ter 07/04 (rende)
        appPrazo.atualizarSaldo(LocalDate.of(2026, 4, 7));
        assert appPrazo.getDiasCorridos() == 4 : "4 dias corridos entre 03/04 e 07/04";
        assert appPrazo.getDiasEfetivos() == 2 : "Apenas segunda e terça foram dias úteis";
        assert appPrazo.podeResgatar() : "Com 4 dias >= permanência 3, já pode resgatar";

        // 5. Depósito, resgate e reconstrução por linha de arquivo
        appPrazo.registrarDeposito(500.00);
        appPrazo.registrarResgate(200.00);
        assert appPrazo.getValorResgate() == 200.00 : "Valor resgatado deveria ser R$ 200.00";
        String linha = appPrazo.toLinhaArquivo();
        AplicacaoFinanceira restaurada = AplicacaoFinanceira.fromLinhaArquivo(linha);
        assert restaurada.getNumeroAplicacao().equals("APP-103");
        assert restaurada.getValorAtualLiquido() == appPrazo.getValorAtualLiquido();

        // 6. Herança + sobreposição (subclasse AplicacaoIsenta)
        AplicacaoFinanceira lci = new AplicacaoIsenta("LCI Isenta", "LCI-01", 2000.00, 3.0);
        lci.atualizarSaldo(true);
        assert lci.getImpostoAtualDevido() == 0.0 : "LCI herdada deve ter imposto zero";
        assert lci.getValorAtualLiquido() == lci.getValorAtualBruto();

        System.out.println("[OK] Teste 1 — AplicacaoFinanceira (19 atributos, taxas 30d, IOF/IR, prazo, herança)");
    }
}
