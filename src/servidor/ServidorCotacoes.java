package servidor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * ITEM 9 — SERVIDOR DE COTAÇÕES TCP com atendimento concorrente usando Threads (extends Thread).
 *
 * O que este servidor entrega pela rede (via Protocolo):
 *   - SELICRA e CDIR: definidas na inicialização (padrão 10.50% e 10.40% a.a.)
 *   - DÓLAR e EURO:   buscados em tempo real no Banco Central via ApiBancoCentral (ZERO mocks!)
 *
 * Pode ser usado de 2 jeitos:
 *   1) Integrado automaticamente ao Main.java (roda em segundo plano na própria Thread)
 *   2) Em um terminal separado: java -cp compilado servidor.ServidorCotacoes [porta] [selicra] [cdir]
 */
public class ServidorCotacoes {

    // =========================================================================
    // 1. CONSTANTES
    // =========================================================================
    public static final int PORTA_PADRAO = 5050;
    public static final double SELICRA_INICIAL = 10.50; // % ao ano
    public static final double CDIR_INICIAL    = 10.40; // % ao ano

    // =========================================================================
    // 2. ATRIBUTOS
    // =========================================================================
    private int porta;
    private double selicra;
    private double cdir;
    private double dolar;
    private double euro;

    private volatile boolean rodando = false;
    private ServerSocket serverSocket;

    // =========================================================================
    // 3. CONSTRUTOR
    // =========================================================================

    /** Cria o servidor com a porta e os 4 valores que ele vai servir pela rede. */
    public ServidorCotacoes(int porta, double selicra, double cdir, double dolar, double euro) {
        if (selicra < 0 || cdir < 0 || dolar <= 0 || euro <= 0) {
            throw new IllegalArgumentException("Taxas não podem ser negativas e moedas devem ser positivas.");
        }
        this.porta = porta;
        this.selicra = selicra;
        this.cdir = cdir;
        this.dolar = dolar;
        this.euro = euro;
    }

    // =========================================================================
    // 4. REGRAS PRINCIPAIS (iniciar com Banco Central real, rodar e parar)
    // =========================================================================

    /**
     * Atalho usado pelo Main.java:
     *   Passo 1: consulta Dólar e Euro REAIS no Banco Central (sem nenhum valor mockado!)
     *   Passo 2: cria o ServidorCotacoes e abre a porta TCP em segundo plano (Thread própria)
     */
    public static ServidorCotacoes iniciarComBancoCentral(int porta, double selicra, double cdir)
            throws IOException, InterruptedException {
        double[] cotacoesReais = ApiBancoCentral.buscarDolarEEuro();
        ServidorCotacoes servidor = new ServidorCotacoes(
                porta, selicra, cdir, cotacoesReais[0], cotacoesReais[1]);
        servidor.iniciarEmSegundoPlano();
        return servidor;
    }

    /** Abre a porta TCP e começa a escutar clientes em uma Thread separada (não trava o Main). */
    public void iniciarEmSegundoPlano() throws IOException {
        abrirPorta();
        new ThreadAceitar().start();
    }

    /** Abre a porta TCP e escuta clientes no terminal atual (bloqueia até parar). */
    public void executarNoTerminal() throws IOException {
        abrirPorta();
        aceitarClientesEmLoop();
    }

    /** Fecha o ServerSocket, encerra as Threads de escuta e libera a porta TCP. */
    public void parar() {
        rodando = false;
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException ignored) {
                // Socket já fechado
            }
        }
    }

    private void abrirPorta() throws IOException {
        serverSocket = new ServerSocket(porta);
        this.porta = serverSocket.getLocalPort(); // se porta era 0, grava a porta livre escolhida pelo SO
        rodando = true;
    }

    // Fica esperando clientes; cada cliente que chega ganha sua própria ThreadAtendimento
    private void aceitarClientesEmLoop() {
        while (rodando) {
            try {
                Socket cliente = serverSocket.accept();
                new ThreadAtendimento(cliente).start();
            } catch (IOException e) {
                if (!rodando) {
                    break; // encerramento normal via parar()
                }
            }
        }
    }

    // Conversa com 1 cliente: lê o comando, gera a resposta pelo Protocolo e envia de volta
    private void atenderUmCliente(Socket cliente) {
        try (Socket socket = cliente;
             BufferedReader entrada = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter saida = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8)) {

            String comando = entrada.readLine();
            String resposta = Protocolo.gerarResposta(comando, selicra, cdir, dolar, euro);
            saida.println(resposta);
        } catch (IOException ignored) {
            // Cliente encerrou a conexão antes da resposta
        }
    }

    // =========================================================================
    // 5. THREADS DIDÁTICAS (herança real com "extends Thread" + @Override run())
    // =========================================================================

    /** Thread de fundo que fica aceitando novas conexões TCP sem travar o menu do Main. */
    private class ThreadAceitar extends Thread {
        public ThreadAceitar() {
            setName("ServidorCotacoes-Aceitar");
            setDaemon(true);
        }

        @Override
        public void run() {
            aceitarClientesEmLoop();
        }
    }

    /** Thread dedicada a atender 1 cliente TCP por vez (concorrência real). */
    private class ThreadAtendimento extends Thread {
        private final Socket cliente;

        public ThreadAtendimento(Socket cliente) {
            this.cliente = cliente;
            setName("ServidorCotacoes-Cliente");
            setDaemon(true);
        }

        @Override
        public void run() {
            atenderUmCliente(cliente);
        }
    }

    // =========================================================================
    // 6. GETTERS
    // =========================================================================

    public int getPorta()      { return porta; }
    public double getSelicra() { return selicra; }
    public double getCdir()    { return cdir; }
    public double getDolar()   { return dolar; }
    public double getEuro()    { return euro; }

    // =========================================================================
    // 7. MAIN OPCIONAL (para rodar o servidor sozinho em um terminal separado)
    // =========================================================================

    public static void main(String[] args) {
        int porta = PORTA_PADRAO;
        double selicra = SELICRA_INICIAL;
        double cdir = CDIR_INICIAL;

        try {
            if (args.length >= 1) porta = Integer.parseInt(args[0]);
            if (args.length >= 2) selicra = Double.parseDouble(args[1].replace(",", "."));
            if (args.length >= 3) cdir = Double.parseDouble(args[2].replace(",", "."));
        } catch (NumberFormatException e) {
            System.out.println("Uso: java -cp compilado servidor.ServidorCotacoes [porta] [selicra] [cdir]");
            return;
        }

        System.out.println("Consultando Dólar e Euro reais na API PTAX do Banco Central...");
        try {
            double[] cotacoesReais = ApiBancoCentral.buscarDolarEEuro();
            double dolar = cotacoesReais[0];
            double euro = cotacoesReais[1];

            System.out.println("==============================================================");
            System.out.println("          SERVIDOR DE COTAÇÕES DO SGI (ITEM 9)                ");
            System.out.println("==============================================================");
            System.out.println("Porta TCP : " + porta);
            System.out.printf("SELICRA   : %.2f%% ao ano%n", selicra);
            System.out.printf("CDIR      : %.2f%% ao ano%n", cdir);
            System.out.printf("DÓLAR     : R$ %.4f (Banco Central)%n", dolar);
            System.out.printf("EURO      : R$ %.4f (Banco Central)%n", euro);
            System.out.println("Comandos  : SELICRA | CDIR | DOLAR | EURO | TODAS");
            System.out.println("Pressione Ctrl+C para encerrar.");
            System.out.println("==============================================================");

            ServidorCotacoes servidor = new ServidorCotacoes(porta, selicra, cdir, dolar, euro);
            servidor.executarNoTerminal();
        } catch (Exception e) {
            System.err.println("Não foi possível iniciar o servidor (sem dados mockados): " + e.getMessage());
        }
    }
}
