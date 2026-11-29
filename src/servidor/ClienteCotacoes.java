package servidor;

import servidor.Protocolo.DadosCotacoes;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * ITEM 9 — CLIENTE TCP que conversa com o ServidorCotacoes usando o Protocolo.
 *
 * Exemplo de uso:
 *   ClienteCotacoes cliente = new ClienteCotacoes("localhost", 5050);
 *   DadosCotacoes dados = cliente.consultarTodas();
 *   System.out.println("Dólar: R$ " + dados.getDolar());
 */
public class ClienteCotacoes {

    // =========================================================================
    // 1. ATRIBUTOS
    // =========================================================================
    private final String host;
    private final int porta;

    // =========================================================================
    // 2. CONSTRUTORES
    // =========================================================================

    /** Conecta em localhost na porta padrão 5050. */
    public ClienteCotacoes() {
        this("localhost", ServidorCotacoes.PORTA_PADRAO);
    }

    /** Conecta no endereço (host) e porta informados. */
    public ClienteCotacoes(String host, int porta) {
        this.host = (host == null || host.trim().isEmpty()) ? "localhost" : host.trim();
        this.porta = porta;
    }

    // =========================================================================
    // 3. REGRAS PRINCIPAIS (envio de comando TCP e consultas prontas)
    // =========================================================================

    /**
     * Abre uma conexão TCP rápida com o servidor, envia 1 linha de comando
     * e devolve a linha de resposta recebida.
     */
    public String enviarComando(String comando) throws IOException {
        try (Socket socket = new Socket()) {
            // Passo 1: conecta no servidor com tempo limite de 3 segundos
            socket.connect(new InetSocketAddress(host, porta), 3000);
            socket.setSoTimeout(3000);

            // Passo 2: prepara canais de escrita (saída) e leitura (entrada)
            PrintWriter saida = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

            // Passo 3: envia o comando e espera a resposta do servidor
            saida.println(comando);
            String resposta = entrada.readLine();
            if (resposta == null) {
                throw new IOException("O servidor fechou a conexão sem enviar resposta.");
            }
            return resposta;
        }
    }

    /** Pede a taxa SELICRA anual ao servidor. */
    public double consultarSelicra() throws IOException {
        return Protocolo.lerValorUnico(enviarComando(Protocolo.CMD_SELICRA));
    }

    /** Pede a taxa CDIR anual ao servidor. */
    public double consultarCdir() throws IOException {
        return Protocolo.lerValorUnico(enviarComando(Protocolo.CMD_CDIR));
    }

    /** Pede a cotação real do Dólar ao servidor. */
    public double consultarDolar() throws IOException {
        return Protocolo.lerValorUnico(enviarComando(Protocolo.CMD_DOLAR));
    }

    /** Pede a cotação real do Euro ao servidor. */
    public double consultarEuro() throws IOException {
        return Protocolo.lerValorUnico(enviarComando(Protocolo.CMD_EURO));
    }

    /** Pede SELICRA, CDIR, Dólar e Euro juntos de uma só vez. */
    public DadosCotacoes consultarTodas() throws IOException {
        return Protocolo.lerTodas(enviarComando(Protocolo.CMD_TODAS));
    }

    // =========================================================================
    // 4. GETTERS
    // =========================================================================

    public String getHost() { return host; }
    public int getPorta()   { return porta; }
}
