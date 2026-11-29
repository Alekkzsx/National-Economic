package testes;

import gestao.MultiplasOperacoesFinanceiras;
import modelo.AplicacaoFinanceira;
import modelo.OperacaoFinanceira;

import java.io.File;
import java.time.LocalDate;

/** Testes do Item 4 — MultiplasOperacoesFinanceiras (limite 100, seg-sex, extrato e arquivo). */
public class TesteItem4_MultiplasOperacoes {

    public static void executar() throws Exception {
        AplicacaoFinanceira app = new AplicacaoFinanceira(
                "CDB Flex", "APP-10", 1000.0, 3.0, 0, 0, 0, 0, 0, 0, LocalDate.of(2026, 4, 1));
        final MultiplasOperacoesFinanceiras fluxo = new MultiplasOperacoesFinanceiras(app);

        // Bloqueia sábado e domingo
        ExecutarTestes.verificarErro(new ExecutarTestes.Acao() {
            public void executar() { fluxo.atualizarAplicacao(4, 4, 2026); }
        }, "Sábado deve ser bloqueado");

        // Aceita segunda-feira (06/04/2026)
        fluxo.atualizarAplicacao(6, 4, 2026);
        ExecutarTestes.verificar(fluxo.getAplicacao().getDiasCorridos() == 5, "5 dias corridos");
        ExecutarTestes.verificar(fluxo.getAplicacao().getDiasEfetivos() == 3, "3 dias úteis");

        fluxo.adicionarOperacao(new OperacaoFinanceira(10, 4, 2026, 200.0, "Resgate abril", OperacaoFinanceira.TIPO_RESGATE));
        fluxo.adicionarOperacao(new OperacaoFinanceira(6, 4, 2026, 500.0, "Depósito abril"));

        // Verifica ordenação por data no extrato entre datas
        String extrato = fluxo.getExtrato(1, 4, 2026, 30, 4, 2026);
        ExecutarTestes.verificar(extrato.indexOf("Depósito abril") < extrato.indexOf("Resgate abril"),
                "Extrato deve ordenar da data mais antiga para a mais recente");

        // Salvar e ler arquivo
        File temp = File.createTempFile("teste_item4_", ".txt");
        try {
            fluxo.arquivoSalvarDados(temp.getAbsolutePath());
            MultiplasOperacoesFinanceiras lido = new MultiplasOperacoesFinanceiras();
            lido.arquivoLerDados(temp.getAbsolutePath());
            ExecutarTestes.verificarIgual(fluxo.getSaldo(), lido.getSaldo(), "Saldo preservado no arquivo");
            ExecutarTestes.verificar(lido.getQuantidadeOperacoes() == 2, "2 operações restauradas");
        } finally {
            temp.delete();
        }

        // Limite de 100 operações
        final MultiplasOperacoesFinanceiras limite = new MultiplasOperacoesFinanceiras(
                new AplicacaoFinanceira("Limite", "LIM-1", 100.0, 1.0, 0, 0, 0, 0, 0, 0, LocalDate.of(2026, 1, 1)));
        for (int i = 0; i < 100; i++) {
            limite.adicionarOperacao(new OperacaoFinanceira(2, 1, 2026, 1.0, "Op " + i));
        }
        ExecutarTestes.verificarErro(new ExecutarTestes.Acao() {
            public void executar() { limite.adicionarOperacao(new OperacaoFinanceira(2, 1, 2026, 1.0, "Excesso")); }
        }, "101ª operação deve ser rejeitada");
    }
}
