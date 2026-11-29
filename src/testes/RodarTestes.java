package testes;

/**
 * Executa todas as 8 suítes de testes automatizados do projeto SGI.
 *
 * Como rodar (com -ea para ativar os comandos assert do Java):
 *   ./executar_testes.sh
 */
public class RodarTestes {

    public static void main(String[] args) throws Exception {
        System.out.println("==============================================================");
        System.out.println("             EXECUTANDO TESTES DO PROJETO SGI                 ");
        System.out.println("==============================================================");

        TesteAplicacao.executar();
        TesteOperacao.executar();
        TesteDiaSemana.executar();
        TesteFluxoAplicacao.executar();
        TesteDadosPessoais.executar();
        TesteContaCliente.executar();
        TesteSGI.executar();
        TesteServidorCliente.executar();

        System.out.println("==============================================================");
        System.out.println("  TODOS OS 8 CONJUNTOS DE TESTES PASSARAM COM SUCESSO!");
        System.out.println("==============================================================");
    }
}
