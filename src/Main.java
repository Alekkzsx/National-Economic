import servidor.ClienteCotacoes;
import servidor.Protocolo.DadosCotacoes;
import servidor.ServidorCotacoes;
import sistema.MenuCRUD;
import sistema.SGI;

import java.io.IOException;
import java.net.BindException;

/**
 * PONTO DE ENTRADA DO PROJETO — Inicia o Servidor de Cotações (Item 9) e o Menu CRUD (Item 8) juntos!
 *
 * =============================================================================
 * MAPA DO PROJETO (todo o código organizado em 5 pastas dentro de src/):
 *   - src/Main.java                          -> Inicia servidor + abre MenuCRUD + encerra limpo
 *   - src/aplicacao/DiaSemana.java           -> Item 3 (fórmula do dia da semana 0..6)
 *   - src/aplicacao/OperacaoFinanceira.java  -> Item 2 (1 depósito ou resgate)
 *   - src/aplicacao/AplicacaoFinanceira.java -> Item 1 (19 atributos, juros, IOF, IR)
 *   - src/aplicacao/FluxoAplicacao.java      -> Item 4 (1 aplicação + até 100 operações)
 *   - src/cliente/DADOSPESSOAIS.java         -> Item 5 (nome, CPF validado e celular)
 *   - src/cliente/ContaCliente.java          -> Item 6 (1 cliente + até 50 aplicações)
 *   - src/sistema/SGI.java                   -> Item 7 (até 100 clientes + arquivo)
 *   - src/sistema/MenuCRUD.java              -> Item 8 (menu de 16 opções no terminal)
 *   - src/sistema/Teclado.java               -> Auxiliar simples de leitura do teclado
 *   - src/servidor/ApiBancoCentral.java      -> Item 9 (Dólar e Euro REAIS no Banco Central)
 *   - src/servidor/Protocolo.java            -> Item 9 (comandos SELICRA, CDIR, DOLAR, EURO, TODAS)
 *   - src/servidor/ServidorCotacoes.java     -> Item 9 (servidor TCP com extends Thread)
 *   - src/servidor/ClienteCotacoes.java      -> Item 9 (cliente TCP que consulta o servidor)
 *   - src/testes/RodarTestes.java            -> Testes automatizados de todos os itens
 * =============================================================================
 *
 * Como compilar e executar:
 *   javac -encoding UTF-8 -d compilado src/Main.java src/aplicacao/*.java src/cliente/*.java src/sistema/*.java src/servidor/*.java
 *   java -cp compilado Main
 *   (Opcional — taxas customizadas: java -cp compilado Main 12.25 11.75)
 */
public class Main {

    public static void main(String[] args) {
        SGI sgi = new SGI();
        ServidorCotacoes servidorLocal = null;
        int portaAtiva = ServidorCotacoes.PORTA_PADRAO;

        try {
            // Passo 1: garante um ServidorCotacoes rodando (ou conecta em um já aberto) e carrega via TCP
            servidorLocal = iniciarOuConectarServidor(args, sgi);
            if (servidorLocal != null) {
                portaAtiva = servidorLocal.getPorta();
            } else if (args.length == 3) {
                portaAtiva = lerPortaDosArgumentos(args[0]);
            }

            // Passo 2: abre o menu interativo do CRUD (Item 8 + Item 9)
            MenuCRUD menu = new MenuCRUD(sgi, portaAtiva);
            menu.executar();
        } finally {
            // Passo 3: ao sair do menu (opção 0), desliga o servidor local e libera a porta TCP
            if (servidorLocal != null) {
                servidorLocal.parar();
            }
        }

        System.out.println("Sistema SGI encerrado. Até logo!");
    }

    /**
     * Se já existir um ServidorCotacoes ligado na porta desejada, conecta nele via TCP.
     * Caso contrário, sobe o ServidorCotacoes em segundo plano buscando Dólar e Euro reais no Banco Central.
     */
    private static ServidorCotacoes iniciarOuConectarServidor(String[] args, SGI sgi) {
        int porta = ServidorCotacoes.PORTA_PADRAO;
        double selicra = ServidorCotacoes.SELICRA_INICIAL;
        double cdir = ServidorCotacoes.CDIR_INICIAL;

        try {
            if (args.length == 3) {
                porta = Integer.parseInt(args[0]);
                selicra = Double.parseDouble(args[1].replace(",", "."));
                cdir = Double.parseDouble(args[2].replace(",", "."));
            } else if (args.length == 2) {
                selicra = Double.parseDouble(args[0].replace(",", "."));
                cdir = Double.parseDouble(args[1].replace(",", "."));
            }
        } catch (NumberFormatException e) {
            System.out.println("[AVISO] Argumentos inválidos; usando porta 5050, SELICRA 10.50% e CDIR 10.40%.");
        }

        // Primeiro testa se já existe um servidor rodando (ex.: iniciado em outro terminal)
        if (carregarCotacoesViaTcp("localhost", porta, sgi)) {
            System.out.println("Conectado ao ServidorCotacoes já ativo na porta " + porta + "!");
            return null;
        }

        // Se não existir, inicia agora em segundo plano com cotações REAIS do Banco Central (zero mocks!)
        System.out.println("Iniciando ServidorCotacoes em segundo plano (buscando Dólar e Euro reais no Banco Central)...");
        try {
            ServidorCotacoes servidor;
            try {
                servidor = ServidorCotacoes.iniciarComBancoCentral(porta, selicra, cdir);
            } catch (BindException portaOcupada) {
                servidor = ServidorCotacoes.iniciarComBancoCentral(0, selicra, cdir);
            }

            System.out.println("ServidorCotacoes ATIVO em segundo plano (Thread própria) na porta " + servidor.getPorta() + ".");

            // O Main (cliente) sempre recebe as cotações passando pelo Socket TCP e pelo Protocolo
            if (carregarCotacoesViaTcp("localhost", servidor.getPorta(), sgi)) {
                System.out.println("Cotações recebidas do servidor via TCP com sucesso!");
            }
            return servidor;
        } catch (Exception e) {
            System.out.println("[AVISO] Não foi possível iniciar o servidor de cotações: " + e.getMessage());
            System.out.println("        (Nenhum valor mockado foi usado. O menu abrirá normalmente; tente a opção 14 depois.)");
            return null;
        }
    }

    // Abre conexão TCP com ClienteCotacoes, envia "TODAS" e grava no SGI
    private static boolean carregarCotacoesViaTcp(String host, int porta, SGI sgi) {
        try {
            ClienteCotacoes cliente = new ClienteCotacoes(host, porta);
            DadosCotacoes dados = cliente.consultarTodas();
            sgi.definirCotacoes(dados.getSelicra(), dados.getCdir(), dados.getDolar(), dados.getEuro());
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static int lerPortaDosArgumentos(String textoPorta) {
        try {
            return Integer.parseInt(textoPorta);
        } catch (NumberFormatException e) {
            return ServidorCotacoes.PORTA_PADRAO;
        }
    }
}
