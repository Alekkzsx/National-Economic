package testes;

import gestao.ContaFinanceira;
import gestao.MultiplasOperacoesFinanceiras;
import modelo.AplicacaoFinanceira;
import modelo.DADOSPESSOAIS;
import modelo.OperacaoFinanceira;

import java.io.File;
import java.time.LocalDate;

/** Testes do Item 6 — ContaFinanceira (limite 50 aplicações, saldo/extrato individual e total, arquivo). */
public class TesteItem6_ContaFinanceira {

    public static void executar() throws Exception {
        DADOSPESSOAIS titular = new DADOSPESSOAIS("João Costa", ExecutarTestes.gerarCpfValido(2), "11999998888");
        final ContaFinanceira conta = new ContaFinanceira(titular, 1001, 55001);

        MultiplasOperacoesFinanceiras f1 = conta.adicionarAplicacao(
                new AplicacaoFinanceira("CDB 1", "A1", 1000.0, 3.0, 0, 0, 0, 0, 0, 0, LocalDate.of(2026, 4, 1)));
        conta.adicionarAplicacao(
                new AplicacaoFinanceira("LCI 2", "A2", 2000.0, 3.0, 0, 0, 0, 0, 0, 0, LocalDate.of(2026, 4, 1)));
        f1.adicionarOperacao(new OperacaoFinanceira(2, 4, 2026, 500.0, "Aporte extra"));

        ExecutarTestes.verificarErro(new ExecutarTestes.Acao() {
            public void executar() { conta.adicionarAplicacao(new AplicacaoFinanceira("Dup", "A1", 100.0, 1.0)); }
        }, "Número de aplicação repetido deve falhar");

        ExecutarTestes.verificarErro(new ExecutarTestes.Acao() {
            public void executar() { conta.atualizarAplicacao(4, 4, 2026); }
        }, "Sábado deve falhar");

        conta.atualizarAplicacao(6, 4, 2026);
        ExecutarTestes.verificar(conta.getSaldo() > 3500.0, "Saldo total deve render");
        ExecutarTestes.verificarIgual(conta.getSaldo("A1") + conta.getSaldo("A2"), conta.getSaldo(),
                "Soma dos saldos individuais deve bater com o total");

        String extrato = conta.getExtrato(1, 4, 2026, 30, 4, 2026);
        ExecutarTestes.verificar(extrato.contains("Aporte extra"), "Extrato contém lançamento");
        ExecutarTestes.verificar(extrato.contains("TOTAL DO CLIENTE"), "Extrato traz total consolidado");

        File temp = File.createTempFile("teste_item6_", ".txt");
        try {
            conta.arquivoSalvarDados(temp.getAbsolutePath());
            ContaFinanceira lida = new ContaFinanceira();
            lida.arquivoLerDados(temp.getAbsolutePath());
            ExecutarTestes.verificar(lida.getAplicacoes().size() == 2, "2 aplicações restauradas");
            ExecutarTestes.verificarIgual(conta.getSaldo(), lida.getSaldo(), "Saldo restaurado igual");
        } finally {
            temp.delete();
        }

        // Limite de 50 aplicações
        final ContaFinanceira cheia = new ContaFinanceira(titular, 1002, 55002);
        for (int i = 1; i <= 50; i++) {
            cheia.adicionarAplicacao(new AplicacaoFinanceira("App " + i, "N" + i, 100.0, 1.0));
        }
        ExecutarTestes.verificarErro(new ExecutarTestes.Acao() {
            public void executar() { cheia.adicionarAplicacao(new AplicacaoFinanceira("Excesso", "N51", 100.0, 1.0)); }
        }, "51ª aplicação deve ser rejeitada");
    }
}
