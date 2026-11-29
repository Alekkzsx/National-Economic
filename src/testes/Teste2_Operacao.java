package testes;

import aplicacao.OperacaoFinanceira;

/** Testes do ITEM 2 — OperacaoFinanceira (depósito, resgate, setCadastro e arquivo). */
public class Teste2_Operacao {

    public static void executar() {
        // 1. Construtor rápido (depósito) e construtor completo (resgate)
        OperacaoFinanceira dep = new OperacaoFinanceira(6, 4, 2026, 500.00, "Aporte inicial");
        assert dep.ehDeposito() && !dep.ehResgate();
        assert dep.getDia() == 6 && dep.getMes() == 4 && dep.getAno() == 2026;
        assert dep.getValor() == 500.00;

        OperacaoFinanceira resg = new OperacaoFinanceira(10, 4, 2026, 150.50, "Retirada", "RESGATE");
        assert resg.ehResgate() && !resg.ehDeposito();
        assert resg.getValor() == 150.50;

        // 2. Polimorfismo em setCadastro
        OperacaoFinanceira op = new OperacaoFinanceira();
        op.setCadastro(15, 4, 2026, 300.00, "Novo depósito");
        assert op.ehDeposito() && op.getValor() == 300.00;
        op.setCadastro(16, 4, 2026, 100.00, "Saque parcial", "RESGATE");
        assert op.ehResgate() && op.getValor() == 100.00;

        // 3. Rejeição de valor inválido (<= 0)
        boolean rejeitou = false;
        try {
            new OperacaoFinanceira(10, 4, 2026, 0.0, "Zero");
        } catch (IllegalArgumentException e) {
            rejeitou = true;
        }
        assert rejeitou : "Deveria rejeitar operação com valor 0";

        // 4. Conversão para linha de arquivo e leitura de volta
        String linha = resg.toLinhaArquivo();
        OperacaoFinanceira lida = OperacaoFinanceira.fromLinhaArquivo(linha);
        assert lida.getDia() == 10 && lida.getMes() == 4 && lida.getAno() == 2026;
        assert lida.getValor() == 150.50 && lida.ehResgate();
        assert lida.getDescricao().equals("Retirada");

        System.out.println("[OK] Teste 2 — OperacaoFinanceira (depósito, resgate, polimorfismo, arquivo)");
    }
}
