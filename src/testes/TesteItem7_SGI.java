package testes;

import gestao.ContaFinanceira;
import gestao.SGI;
import modelo.AplicacaoFinanceira;
import modelo.DADOSPESSOAIS;
import modelo.OperacaoFinanceira;

import java.io.File;
import java.time.LocalDate;

/** Testes do Item 7 — SGI (limite 100 clientes, CRUD, atualização em lote, saldos, extratos e arquivo). */
public class TesteItem7_SGI {

    public static void executar() throws Exception {
        final SGI sgi = new SGI();
        final String cpf1 = ExecutarTestes.gerarCpfValido(10);
        final String cpf2 = ExecutarTestes.gerarCpfValido(11);

        sgi.setCadastro(new DADOSPESSOAIS("Ana Paula", cpf1, "11988887777"), 1001, 10001);
        sgi.setCadastro(new DADOSPESSOAIS("Carlos Lima", cpf2, "21977776666"), 1001, 10002);

        ExecutarTestes.verificarErro(new ExecutarTestes.Acao() {
            public void executar() { sgi.setCadastro(new DADOSPESSOAIS("Outro", cpf1), 1002, 10003); }
        }, "CPF duplicado deve ser rejeitado");

        sgi.cadastrarAplicacao(cpf1, new AplicacaoFinanceira("CDB Ana", "APP-01", 1000.0, 3.0,
                0, 0, 0, 0, 0, 0, LocalDate.of(2026, 4, 1)));
        sgi.cadastrarAplicacao(cpf2, new AplicacaoFinanceira("CDB Carlos", "APP-02", 2000.0, 3.0,
                0, 0, 0, 0, 0, 0, LocalDate.of(2026, 4, 1)));

        ExecutarTestes.verificarErro(new ExecutarTestes.Acao() {
            public void executar() {
                sgi.cadastrarAplicacao(cpf2, new AplicacaoFinanceira("Dup", "APP-01", 500.0, 1.0));
            }
        }, "Número de aplicação repetido em outro cliente deve falhar");

        sgi.lancarOperacao(cpf1, "APP-01", new OperacaoFinanceira(2, 4, 2026, 500.0, "Aporte de Ana"));

        ExecutarTestes.verificarErro(new ExecutarTestes.Acao() {
            public void executar() { sgi.atualizarAplicacao(5, 4, 2026); }
        }, "Domingo deve ser bloqueado");

        sgi.atualizarAplicacao(6, 4, 2026);
        ExecutarTestes.verificar(sgi.getSaldo() > 3500.0, "Saldo consolidado atualizado");
        ExecutarTestes.verificarIgual(sgi.getSaldo(cpf1) + sgi.getSaldo(cpf2), sgi.getSaldo(),
                "Soma dos saldos individuais dos clientes deve bater com o total");

        File temp = File.createTempFile("teste_item7_", ".txt");
        try {
            sgi.arquivoSalvarDados(temp.getAbsolutePath());
            SGI restaurado = new SGI();
            restaurado.arquivoLerDados(temp.getAbsolutePath());
            ExecutarTestes.verificar(restaurado.getQuantidadeClientes() == 2, "2 clientes restaurados");
            ExecutarTestes.verificarIgual(sgi.getSaldo(), restaurado.getSaldo(), "Saldo total idêntico");
            ContaFinanceira ana = restaurado.buscarContaPorCpf(cpf1);
            ExecutarTestes.verificar(ana != null && ana.buscarAplicacao("APP-01").getQuantidadeOperacoes() == 1,
                    "Operação da Ana restaurada");
        } finally {
            temp.delete();
        }

        // Alterar e remover
        sgi.alterarDadosCliente(cpf1, "Ana Paula Souza", "11911112222");
        ExecutarTestes.verificar("Ana Paula Souza".equals(sgi.buscarContaPorCpf(cpf1).getDadosPessoais().getNome()),
                "Nome alterado");
        ExecutarTestes.verificar(sgi.removerCliente(cpf2), "Cliente removido");

        // Limite de 100 clientes
        final SGI lotado = new SGI();
        for (int i = 0; i < 100; i++) {
            lotado.setCadastro(new DADOSPESSOAIS("Cliente " + i, ExecutarTestes.gerarCpfValido(100 + i)), 1000, i + 1);
        }
        ExecutarTestes.verificarErro(new ExecutarTestes.Acao() {
            public void executar() {
                lotado.setCadastro(new DADOSPESSOAIS("Excesso", ExecutarTestes.gerarCpfValido(999)), 1000, 101);
            }
        }, "101º cliente deve ser rejeitado");
    }
}
