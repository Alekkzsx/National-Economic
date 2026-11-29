package testes;

import aplicacao.AplicacaoFinanceira;
import aplicacao.FluxoAplicacao;
import aplicacao.OperacaoFinanceira;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;

/** Testes do ITEM 4 — FluxoAplicacao (1 aplicação + até 100 operações, fim de semana, extrato, arquivo). */
public class Teste4_FluxoAplicacao {

    public static void executar() throws IOException {
        AplicacaoFinanceira app = new AplicacaoFinanceira(
                "CDB Fluxo", "FLU-01", 1000.00, 3.0,
                AplicacaoFinanceira.RENDIMENTO_DIARIO, 0, 0,
                AplicacaoFinanceira.RESGATE_DIARIO,
                AplicacaoFinanceira.IOF_ISENTO,
                AplicacaoFinanceira.IR_ISENTO,
                LocalDate.of(2026, 4, 1));

        FluxoAplicacao fluxo = new FluxoAplicacao(app);

        // 1. Bloqueio de atualização em sábado e domingo (usando DiaSemana)
        boolean bloqueouSabado = false;
        try {
            fluxo.atualizarAplicacao(LocalDate.of(2026, 4, 4)); // Sábado
        } catch (IllegalStateException e) {
            bloqueouSabado = true;
        }
        assert bloqueouSabado : "Deveria bloquear atualização em sábado";

        // 2. Atualização permitida em dia útil (segunda 06/04/2026)
        fluxo.atualizarAplicacao(LocalDate.of(2026, 4, 6));
        assert fluxo.getSaldo() > 1000.00 : "Saldo deveria ter rendido em dias úteis";

        // 3. Lançamento fora de ordem cronológica -> extrato deve exibir ordenado por data
        fluxo.adicionarOperacao(new OperacaoFinanceira(15, 4, 2026, 200.00, "Segundo aporte", "DEPOSITO"));
        fluxo.adicionarOperacao(new OperacaoFinanceira(8, 4, 2026, 100.00, "Primeiro aporte", "DEPOSITO"));
        String extrato = fluxo.getExtrato(1, 4, 2026, 30, 4, 2026);
        assert extrato.indexOf("Primeiro aporte") < extrato.indexOf("Segundo aporte")
                : "Extrato deve ordenar operações da mais antiga para a mais recente";

        // 4. Salvar e ler arquivo sem duplicar depósitos no saldo
        double saldoAntes = fluxo.getSaldo();
        String caminho = "dados/teste_item4.txt";
        fluxo.arquivoSalvarDados(caminho);

        FluxoAplicacao restaurado = new FluxoAplicacao();
        restaurado.arquivoLerDados(caminho);
        assert restaurado.getQuantidadeOperacoes() == 2;
        assert restaurado.getSaldo() == saldoAntes : "Saldo após leitura deve ser idêntico";
        new File(caminho).delete();

        // 5. Limite máximo de 100 operações
        FluxoAplicacao fluxoLimite = new FluxoAplicacao(
                new AplicacaoFinanceira("Limite", "LIM-100", 1000.00, 1.0));
        for (int i = 1; i <= FluxoAplicacao.LIMITE_OPERACOES; i++) {
            fluxoLimite.adicionarOperacao(new OperacaoFinanceira(6, 4, 2026, 1.00, "Op " + i, "DEPOSITO"));
        }
        boolean bloqueou101 = false;
        try {
            fluxoLimite.adicionarOperacao(new OperacaoFinanceira(6, 4, 2026, 1.00, "Op 101", "DEPOSITO"));
        } catch (IllegalStateException e) {
            bloqueou101 = true;
        }
        assert bloqueou101 : "Deveria bloquear a 101ª operação";

        System.out.println("[OK] Teste 4 — FluxoAplicacao (limite 100, bloqueio fim de semana, extrato, arquivo)");
    }
}
