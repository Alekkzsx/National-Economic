package testes;

import aplicacao.AplicacaoFinanceira;
import aplicacao.OperacaoFinanceira;
import cliente.ContaCliente;
import cliente.DADOSPESSOAIS;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;

/** Testes do ITEM 6 — ContaCliente (até 50 aplicações, saldo individual/total, arquivo). */
public class Teste6_ContaCliente {

    public static void executar() throws IOException {
        DADOSPESSOAIS dados = new DADOSPESSOAIS("Carlos Eduardo", "52998224725", "19988887777");
        ContaCliente conta = new ContaCliente(dados, 1001, 20020);

        AplicacaoFinanceira app1 = new AplicacaoFinanceira(
                "CDB 1", "C-01", 1000.00, 3.0,
                AplicacaoFinanceira.RENDIMENTO_DIARIO, 0, 0,
                AplicacaoFinanceira.RESGATE_DIARIO,
                AplicacaoFinanceira.IOF_ISENTO, AplicacaoFinanceira.IR_ISENTO,
                LocalDate.of(2026, 4, 1));
        AplicacaoFinanceira app2 = new AplicacaoFinanceira(
                "Tesouro", "C-02", 2000.00, 3.0,
                AplicacaoFinanceira.RENDIMENTO_DIARIO, 0, 0,
                AplicacaoFinanceira.RESGATE_DIARIO,
                AplicacaoFinanceira.IOF_ISENTO, AplicacaoFinanceira.IR_ISENTO,
                LocalDate.of(2026, 4, 1));

        conta.adicionarAplicacao(app1);
        conta.adicionarAplicacao(app2);
        conta.buscarAplicacao("C-01").adicionarOperacao(
                new OperacaoFinanceira(6, 4, 2026, 500.00, "Aporte extra", "DEPOSITO"));

        // 1. Saldo individual e saldo total consolidado
        assert conta.getSaldo("C-01") == 1500.00;
        assert conta.getSaldo("C-02") == 2000.00;
        assert conta.getSaldo() == 3500.00;

        // 2. Atualização em lote (bloqueia domingo, permite segunda)
        boolean bloqueouDomingo = false;
        try {
            conta.atualizarAplicacao(LocalDate.of(2026, 4, 5)); // Domingo
        } catch (IllegalStateException e) {
            bloqueouDomingo = true;
        }
        assert bloqueouDomingo : "Deveria bloquear atualização em domingo";

        conta.atualizarAplicacao(LocalDate.of(2026, 4, 6)); // Segunda
        assert conta.getSaldo() > 3500.00;

        // 3. Salvar e ler arquivo mantendo todos os valores exatos
        double saldoAntes = conta.getSaldo();
        String caminho = "dados/teste_item6.txt";
        conta.arquivoSalvarDados(caminho);

        ContaCliente restaurada = new ContaCliente();
        restaurada.arquivoLerDados(caminho);
        assert restaurada.getQuantidadeAplicacoes() == 2;
        assert restaurada.getSaldo() == saldoAntes;
        assert restaurada.getDadosPessoais().getCpf().equals("52998224725");
        new File(caminho).delete();

        // 4. Limite máximo de 50 aplicações por conta
        ContaCliente contaCheia = new ContaCliente(new DADOSPESSOAIS("Limite", "11144477735"), 1, 2);
        for (int i = 1; i <= ContaCliente.LIMITE_APLICACOES; i++) {
            contaCheia.adicionarAplicacao(new AplicacaoFinanceira("App " + i, "N-" + i, 100.00, 1.0));
        }
        boolean bloqueou51 = false;
        try {
            contaCheia.adicionarAplicacao(new AplicacaoFinanceira("Extra", "N-51", 100.00, 1.0));
        } catch (IllegalStateException e) {
            bloqueou51 = true;
        }
        assert bloqueou51 : "Deveria bloquear a 51ª aplicação na conta";

        System.out.println("[OK] Teste 6 — ContaCliente (limite 50, saldo individual/total, atualização, arquivo)");
    }
}
