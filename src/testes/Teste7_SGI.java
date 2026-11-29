package testes;

import aplicacao.AplicacaoFinanceira;
import aplicacao.OperacaoFinanceira;
import cliente.DADOSPESSOAIS;
import sistema.SGI;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;

/** Testes do ITEM 7 — SGI (até 100 clientes, CRUD completo, unicidade global, saldo, arquivo). */
public class Teste7_SGI {

    public static void executar() throws IOException {
        SGI sgi = new SGI();

        // 1. Cadastrar clientes e validar bloqueio de CPF repetido
        sgi.setCadastro(new DADOSPESSOAIS("Maria Clara", "52998224725", "19991112222"), 100, 1001);
        sgi.setCadastro(new DADOSPESSOAIS("Lucas Souza", "11144477735", "19993334444"), 100, 1002);

        boolean bloqueouCpfRepetido = false;
        try {
            sgi.setCadastro(new DADOSPESSOAIS("Outro Nome", "52998224725"), 100, 1003);
        } catch (IllegalArgumentException e) {
            bloqueouCpfRepetido = true;
        }
        assert bloqueouCpfRepetido : "Não deve permitir 2 clientes com o mesmo CPF";

        // 2. Cadastrar aplicações e garantir número único global entre clientes diferentes
        sgi.cadastrarAplicacao("52998224725", new AplicacaoFinanceira(
                "CDB Maria", "UNICO-01", 1000.00, 3.0,
                AplicacaoFinanceira.RENDIMENTO_DIARIO, 0, 0,
                AplicacaoFinanceira.RESGATE_DIARIO,
                AplicacaoFinanceira.IOF_ISENTO, AplicacaoFinanceira.IR_ISENTO,
                LocalDate.of(2026, 4, 1)));

        boolean bloqueouNumeroRepetido = false;
        try {
            sgi.cadastrarAplicacao("11144477735", new AplicacaoFinanceira("CDB Lucas", "UNICO-01", 500.00, 1.0));
        } catch (IllegalArgumentException e) {
            bloqueouNumeroRepetido = true;
        }
        assert bloqueouNumeroRepetido : "Número de aplicação deve ser único em todo o SGI";

        sgi.cadastrarAplicacao("11144477735", new AplicacaoFinanceira(
                "Tesouro Lucas", "UNICO-02", 2000.00, 3.0,
                AplicacaoFinanceira.RENDIMENTO_DIARIO, 0, 0,
                AplicacaoFinanceira.RESGATE_DIARIO,
                AplicacaoFinanceira.IOF_ISENTO, AplicacaoFinanceira.IR_ISENTO,
                LocalDate.of(2026, 4, 1)));

        // 3. Operação, saldo individual/total, extrato e atualização em dia útil
        sgi.lancarOperacao("52998224725", "UNICO-01",
                new OperacaoFinanceira(6, 4, 2026, 500.00, "Aporte SGI", "DEPOSITO"));
        assert sgi.getSaldo("52998224725") == 1500.00;
        assert sgi.getSaldo("11144477735") == 2000.00;
        assert sgi.getSaldo() == 3500.00;

        sgi.atualizarAplicacao(LocalDate.of(2026, 4, 6)); // Segunda-feira
        assert sgi.getSaldo() > 3500.00;
        assert sgi.getExtrato(LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 30)).contains("Aporte SGI");

        // 4. Alterar e excluir cliente + salvar/ler arquivo
        sgi.alterarDadosCliente("52998224725", "Maria Clara Atualizada", "19988880000");
        assert sgi.buscarContaPorCpf("52998224725").getDadosPessoais().getNome().equals("Maria Clara Atualizada");

        double saldoAntes = sgi.getSaldo();
        String caminho = "dados/teste_item7_sgi.txt";
        sgi.arquivoSalvarDados(caminho);

        SGI sgiLido = new SGI();
        sgiLido.arquivoLerDados(caminho);
        assert sgiLido.getQuantidadeClientes() == 2;
        assert sgiLido.getSaldo() == saldoAntes;
        new File(caminho).delete();

        assert sgiLido.removerCliente("11144477735");
        assert sgiLido.getQuantidadeClientes() == 1;

        // 5. Limite máximo de 100 clientes no SGI
        SGI sgiCheio = new SGI();
        for (int i = 1; i <= SGI.LIMITE_CLIENTES; i++) {
            String cpfValido = gerarCpfValidoParaTeste(i);
            sgiCheio.setCadastro(new DADOSPESSOAIS("Cliente " + i, cpfValido), 1, i);
        }
        boolean bloqueou101 = false;
        try {
            sgiCheio.setCadastro(new DADOSPESSOAIS("Cliente 101", gerarCpfValidoParaTeste(101)), 1, 101);
        } catch (IllegalStateException e) {
            bloqueou101 = true;
        }
        assert bloqueou101 : "Deveria bloquear o 101º cliente no SGI";

        System.out.println("[OK] Teste 7 — SGI (limite 100, CRUD, unicidade global, saldos, extrato, arquivo)");
    }

    // Gera CPFs válidos determinísticos apenas para testar o limite de 100 clientes
    private static String gerarCpfValidoParaTeste(int indice) {
        String base = String.format("%09d", 100000000 + indice);
        int soma1 = 0;
        for (int i = 0; i < 9; i++) {
            soma1 += (base.charAt(i) - '0') * (10 - i);
        }
        int d1 = (soma1 * 10) % 11;
        if (d1 == 10) d1 = 0;

        String comD1 = base + d1;
        int soma2 = 0;
        for (int i = 0; i < 10; i++) {
            soma2 += (comD1.charAt(i) - '0') * (11 - i);
        }
        int d2 = (soma2 * 10) % 11;
        if (d2 == 10) d2 = 0;

        return comD1 + d2;
    }
}
