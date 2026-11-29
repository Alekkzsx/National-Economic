package testes;

/**
 * Executor simples de todos os testes do SGI (Java puro, sem bibliotecas externas).
 * Para rodar: ./executar_testes.sh
 */
public class ExecutarTestes {

    public interface Acao {
        void executar() throws Exception;
    }

    /** Confere se uma condição é verdadeira; se não for, falha o teste. */
    public static void verificar(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError("FALHOU: " + mensagem);
        }
    }

    /** Confere se dois valores decimais são iguais (tolerância de 0.01). */
    public static void verificarIgual(double esperado, double atual, String mensagem) {
        if (Math.abs(esperado - atual) > 0.01) {
            throw new AssertionError(String.format("FALHOU: %s (esperado=%.4f, atual=%.4f)",
                    mensagem, esperado, atual));
        }
    }

    /** Confere se uma ação realmente lança um erro esperado. */
    public static void verificarErro(Acao acao, String mensagem) {
        try {
            acao.executar();
        } catch (Exception esperado) {
            return;
        }
        throw new AssertionError("FALHOU (esperava erro, mas não lançou): " + mensagem);
    }

    /** Gera um CPF matematicamente válido para usar nos testes de limite (100 clientes). */
    public static String gerarCpfValido(int indice) {
        String base = String.format("%09d", 100000001 + indice);
        int soma1 = 0;
        for (int i = 0; i < 9; i++) soma1 += (base.charAt(i) - '0') * (10 - i);
        int d1 = 11 - (soma1 % 11);
        if (d1 >= 10) d1 = 0;

        String comD1 = base + d1;
        int soma2 = 0;
        for (int i = 0; i < 10; i++) soma2 += (comD1.charAt(i) - '0') * (11 - i);
        int d2 = 11 - (soma2 % 11);
        if (d2 >= 10) d2 = 0;

        return comD1 + d2;
    }

    public static void main(String[] args) {
        String[] nomes = {
            "Item 1 - AplicacaoFinanceira",
            "Item 2 - OperacaoFinanceira",
            "Item 3 - DiaSemana",
            "Item 4 - MultiplasOperacoesFinanceiras",
            "Item 5 - DADOSPESSOAIS",
            "Item 6 - ContaFinanceira",
            "Item 7 - SGI",
            "Item 9 - Servidor/Cliente de Cotações"
        };

        Acao[] suites = {
            new Acao() { public void executar() throws Exception { TesteItem1_AplicacaoFinanceira.executar(); } },
            new Acao() { public void executar() throws Exception { TesteItem2_OperacaoFinanceira.executar(); } },
            new Acao() { public void executar() throws Exception { TesteItem3_DiaSemana.executar(); } },
            new Acao() { public void executar() throws Exception { TesteItem4_MultiplasOperacoes.executar(); } },
            new Acao() { public void executar() throws Exception { TesteItem5_DadosPessoais.executar(); } },
            new Acao() { public void executar() throws Exception { TesteItem6_ContaFinanceira.executar(); } },
            new Acao() { public void executar() throws Exception { TesteItem7_SGI.executar(); } },
            new Acao() { public void executar() throws Exception { TesteItem9_ServidorClienteCotacoes.executar(); } }
        };

        int aprovadas = 0;
        System.out.println("===================================================");
        System.out.println("         EXECUTANDO TESTES DO PROJETO SGI");
        System.out.println("===================================================");

        for (int i = 0; i < suites.length; i++) {
            try {
                suites[i].executar();
                aprovadas++;
                System.out.println("[OK]   " + nomes[i]);
            } catch (Throwable erro) {
                System.out.println("[ERRO] " + nomes[i] + " -> " + erro.getMessage());
                erro.printStackTrace(System.out);
            }
        }

        System.out.println("===================================================");
        System.out.printf("Resultado: %d/%d suítes aprovadas.%n", aprovadas, suites.length);
        System.out.println("===================================================");

        if (aprovadas != suites.length) {
            System.exit(1);
        }
    }
}
