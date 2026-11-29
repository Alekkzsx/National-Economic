package testes;

import modelo.OperacaoFinanceira;

import java.time.LocalDate;

/** Testes do Item 2 — OperacaoFinanceira (data, valor, descrição, depósito/resgate e arquivo). */
public class TesteItem2_OperacaoFinanceira {

    public static void executar() {
        OperacaoFinanceira dep = new OperacaoFinanceira(15, 4, 2026, 500.0, "Aporte inicial");
        ExecutarTestes.verificar(dep.ehDeposito(), "Padrão deve ser DEPOSITO");
        ExecutarTestes.verificar(dep.getData().equals(LocalDate.of(2026, 4, 15)), "Data correta");
        ExecutarTestes.verificarIgual(500.0, dep.getValor(), "Valor correto");

        OperacaoFinanceira res = new OperacaoFinanceira();
        res.setCadastro(20, 4, 2026, 150.556, "Resgate parcial", OperacaoFinanceira.TIPO_RESGATE);
        ExecutarTestes.verificar(res.ehResgate(), "Deve ser RESGATE");
        ExecutarTestes.verificarIgual(150.56, res.getValor(), "Arredondamento em centavos");

        ExecutarTestes.verificarErro(new ExecutarTestes.Acao() {
            public void executar() { new OperacaoFinanceira(31, 2, 2026, 100.0, "Data inválida"); }
        }, "Data 31/02 deve ser rejeitada");

        ExecutarTestes.verificarErro(new ExecutarTestes.Acao() {
            public void executar() { new OperacaoFinanceira(10, 4, 2026, -50.0, "Negativo"); }
        }, "Valor negativo deve ser rejeitado");

        OperacaoFinanceira lida = OperacaoFinanceira.fromLinhaArquivo(dep.toLinhaArquivo());
        ExecutarTestes.verificarIgual(500.0, lida.getValor(), "Valor restaurado da linha");
    }
}
