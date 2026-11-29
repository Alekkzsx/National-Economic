package cotacoes;

import cotacoes.ProtocoloCotacoes.DadosCotacoes;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * ITEM 9 — Cliente TCP que se conecta ao ServidorCotacoes para consultar
 * SELICRA, CDIR, DÓLAR e EURO seguindo o ProtocoloCotacoes.
 */
public class ClienteCotacoes {

    private final String host;
    private final int porta;

    public ClienteCotacoes(String host, int porta) {
        if (host == null || host.trim().isEmpty()) {
            throw new IllegalArgumentException("O endereço do servidor (host) é obrigatório.");
        }
        if (porta < 1 || porta > 65535) {
            throw new IllegalArgumentException("A porta deve estar entre 1 e 65535.");
        }
        this.host = host.trim();
        this.porta = porta;
    }

    /** Abre conexão TCP, envia 1 linha de comando e devolve a linha de resposta. */
    public String enviarComando(String comando) throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, porta), 5000);
            socket.setSoTimeout(5000);

            PrintWriter saida = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

            saida.println(comando);
            return entrada.readLine();
        }
    }

    /** Consulta todas as 4 cotações de uma só vez (comando TODAS). */
    public DadosCotacoes consultarTodas() throws IOException {
        return ProtocoloCotacoes.lerTodas(enviarComando(ProtocoloCotacoes.CMD_TODAS));
    }

    public double consultarSelicra() throws IOException {
        return ProtocoloCotacoes.lerValorUnico(
                enviarComando(ProtocoloCotacoes.CMD_SELICRA), ProtocoloCotacoes.CMD_SELICRA);
    }

    public double consultarCdir() throws IOException {
        return ProtocoloCotacoes.lerValorUnico(
                enviarComando(ProtocoloCotacoes.CMD_CDIR), ProtocoloCotacoes.CMD_CDIR);
    }

    public double consultarDolar() throws IOException {
        return ProtocoloCotacoes.lerValorUnico(
                enviarComando(ProtocoloCotacoes.CMD_DOLAR), ProtocoloCotacoes.CMD_DOLAR);
    }

    public double consultarEuro() throws IOException {
        return ProtocoloCotacoes.lerValorUnico(
                enviarComando(ProtocoloCotacoes.CMD_EURO), ProtocoloCotacoes.CMD_EURO);
    }
}
