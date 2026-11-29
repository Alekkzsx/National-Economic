package testes;

/**
 * Executa todas as 8 suítes de testes do projeto SGI (Itens 1 a 9).
 *
 * Como rodar (com -ea para ativar os comandos assert do Java):
 *   ./executar_testes.sh
 */
public class RodarTestes {

    public static void main(String[] args) throws Exception {
        System.out.println("==============================================================");
        System.out.println("     EXECUTANDO TESTES DO PROJETO SGI (ITENS 1 A 9)          ");
        System.out.println("==============================================================");

        Teste1_Aplicacao.executar();
        Teste2_Operacao.executar();
        Teste3_DiaSemana.executar();
        Teste4_FluxoAplicacao.executar();
        Teste5_DadosPessoais.executar();
        Teste6_ContaCliente.executar();
        Teste7_SGI.executar();
        Teste9_ServidorCliente.executar();

        System.out.println("==============================================================");
        System.out.println("  TODOS OS 8 CONJUNTOS DE TESTES PASSARAM COM SUCESSO!");
        System.out.println("==============================================================");
    }
}
