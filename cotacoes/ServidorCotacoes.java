package cotacoes;

import cotacoes.ProtocoloCotacoes.DadosCotacoes;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * ITEM 9 — Servidor TCP que fornece SELICRA, CDIR, DÓLAR e EURO.
 *
 * Como rodar no terminal (após compilar):
 *   1) Informando porta, SELICRA e CDIR: java -cp compilado cotacoes.ServidorCotacoes 5050 10.50 10.40
 *   2) Digitando no terminal:            java -cp compilado cotacoes.ServidorCotacoes
 *
 * Cada cliente que conecta é atendido em sua própria Thread usando o protocolo
 * simples definido em ProtocoloCotacoes.
 */
public class ServidorCotacoes {

    public static final int PORTA_PADRAO = 5050;

    private final ServerSocket serverSocket;
    private final DadosCotacoes cotacoes;
    private boolean ativo = false;

    /** Cria o servidor na porta informada (use 0 nos testes para escolher uma porta livre). */
    public ServidorCotacoes(int porta, double selicra, double cdir, double dolar, double euro)
            throws IOException {
        if (porta < 0 || porta > 65535) {
            throw new IllegalArgumentException("A porta deve estar entre 0 e 65535.");
        }
        this.cotacoes = new DadosCotacoes(selicra, cdir, dolar, euro);
        this.serverSocket = new ServerSocket(porta);
    }

    public int getPorta() { return serverSocket.getLocalPort(); }
    public DadosCotacoes getCotacoes() { return cotacoes; }

    /** Roda o servidor direto no terminal (fica escutando até apertar Ctrl+C). */
    public void executarNoTerminal() {
        ativo = true;
        aceitarConexoes();
    }

    /** Inicia o servidor em uma thread separada (usado pelos testes automatizados). */
    public void iniciarEmSegundoPlano() {
        ativo = true;
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                aceitarConexoes();
            }
        });
        thread.start();
    }

    /** Para o servidor e libera a porta TCP. */
    public void parar() {
        ativo = false;
        try {
            if (!serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            // ignorado no encerramento
        }
    }

    // Laço principal: espera um cliente conectar e cria uma Thread para atendê-lo
    private void aceitarConexoes() {
        while (ativo) {
            try {
                final Socket cliente = serverSocket.accept();
                Thread atendimento = new Thread(new Runnable() {
                    @Override
                    public void run() {
                        atenderCliente(cliente);
                    }
                });
                atendimento.start();
            } catch (IOException e) {
                if (ativo) {
                    System.err.println("Erro no servidor: " + e.getMessage());
                }
            }
        }
    }

    // Lê 1 comando do cliente, monta a resposta pelo ProtocoloCotacoes e devolve
    private void atenderCliente(Socket cliente) {
        try (Socket s = cliente) {
            s.setSoTimeout(5000);
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter saida = new PrintWriter(
                    new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true);

            String comando = entrada.readLine();
            String resposta = ProtocoloCotacoes.processarComando(comando, cotacoes);
            saida.println(resposta);
        } catch (IOException e) {
            // cliente fechou a conexão antes do fim ou demorou demais
        }
    }

    // -------------------------------------------------------------------------
    // Programa principal para ligar o servidor de cotações (Terminal 1)
    // -------------------------------------------------------------------------

    public static void main(String[] args) {
        System.out.println("==========================================================");
        System.out.println("   SERVIDOR DE COTAÇÕES DE RAPIDÓPOLIS (ITEM 9)");
        System.out.println("==========================================================");

        try (Scanner teclado = new Scanner(System.in)) {
            int porta;
            double selicra;
            double cdir;

            // Passo 1: define porta, SELICRA e CDIR ao iniciar o servidor
            if (args.length == 3) {
                porta = Integer.parseInt(args[0]);
                selicra = Double.parseDouble(args[1].replace(",", "."));
                cdir = Double.parseDouble(args[2].replace(",", "."));
            } else if (args.length == 2) {
                porta = PORTA_PADRAO;
                selicra = Double.parseDouble(args[0].replace(",", "."));
                cdir = Double.parseDouble(args[1].replace(",", "."));
            } else {
                System.out.print("Porta TCP [Enter = 5050]: ");
                String txtPorta = teclado.nextLine().trim();
                porta = txtPorta.isEmpty() ? PORTA_PADRAO : Integer.parseInt(txtPorta);

                System.out.print("Taxa SELICRA (% ao ano, ex.: 10.50): ");
                selicra = Double.parseDouble(teclado.nextLine().trim().replace(",", "."));

                System.out.print("Taxa CDIR (% ao ano, ex.: 10.40): ");
                cdir = Double.parseDouble(teclado.nextLine().trim().replace(",", "."));
            }

            // Passo 2: busca Dólar e Euro no Banco Central (com fallback manual se estiver offline)
            double dolar;
            double euro;
            System.out.println("\nConsultando Dólar e Euro no Banco Central...");
            try {
                double[] moedas = BancoCentral.buscarDolarEEuro();
                dolar = moedas[0];
                euro = moedas[1];
                System.out.printf("Cotações do Banco Central -> Dólar: R$ %.4f | Euro: R$ %.4f%n", dolar, euro);
            } catch (Exception e) {
                System.out.println("Sem acesso ao Banco Central (" + e.getMessage() + ").");
                System.out.print("Digite um valor manual para o Dólar (ex.: 5.25): ");
                dolar = Double.parseDouble(teclado.nextLine().trim().replace(",", "."));
                System.out.print("Digite um valor manual para o Euro (ex.: 5.70): ");
                euro = Double.parseDouble(teclado.nextLine().trim().replace(",", "."));
            }

            // Passo 3: liga o servidor e fica aguardando clientes até Ctrl+C
            ServidorCotacoes servidor = new ServidorCotacoes(porta, selicra, cdir, dolar, euro);
            System.out.println("\nServidor ATIVO na porta " + servidor.getPorta() + "!");
            System.out.println("Valores servidos: " + servidor.getCotacoes());
            System.out.println("Protocolo aceito: SELICRA | CDIR | DOLAR | EURO | TODAS");
            System.out.println("Pressione Ctrl+C para encerrar.");
            servidor.executarNoTerminal();
        } catch (Exception e) {
            System.err.println("Erro ao iniciar o servidor: " + e.getMessage());
        }
    }
}
