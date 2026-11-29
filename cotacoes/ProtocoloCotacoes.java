package cotacoes;

import java.io.IOException;
import java.util.Locale;

/**
 * ITEM 9 — Protocolo próprio de comunicação entre ClienteCotacoes e ServidorCotacoes.
 *
 * Funciona por mensagens simples de 1 linha de texto:
 *   Cliente envia: SELICRA -> Servidor responde: OK;SELICRA=10.5000
 *   Cliente envia: CDIR    -> Servidor responde: OK;CDIR=10.4000
 *   Cliente envia: DOLAR   -> Servidor responde: OK;DOLAR=5.2500
 *   Cliente envia: EURO    -> Servidor responde: OK;EURO=5.7000
 *   Cliente envia: TODAS   -> Servidor responde: OK;SELICRA=10.5000;CDIR=10.4000;DOLAR=5.2500;EURO=5.7000
 *   Outro comando qualquer -> Servidor responde: ERRO;COMANDO_INVALIDO
 */
public class ProtocoloCotacoes {

    public static final String CMD_SELICRA = "SELICRA";
    public static final String CMD_CDIR = "CDIR";
    public static final String CMD_DOLAR = "DOLAR";
    public static final String CMD_EURO = "EURO";
    public static final String CMD_TODAS = "TODAS";
    public static final String ERRO_COMANDO_INVALIDO = "ERRO;COMANDO_INVALIDO";

    /** Pequena classe que agrupa as 4 cotações juntas. */
    public static class DadosCotacoes {
        private final double selicra; // % ao ano
        private final double cdir;    // % ao ano
        private final double dolar;   // R$
        private final double euro;    // R$

        public DadosCotacoes(double selicra, double cdir, double dolar, double euro) {
            if (selicra < 0 || cdir < 0 || dolar <= 0 || euro <= 0) {
                throw new IllegalArgumentException("Taxas devem ser >= 0 e moedas (Dólar/Euro) devem ser > 0.");
            }
            this.selicra = selicra;
            this.cdir = cdir;
            this.dolar = dolar;
            this.euro = euro;
        }

        public double getSelicra() { return selicra; }
        public double getCdir() { return cdir; }
        public double getDolar() { return dolar; }
        public double getEuro() { return euro; }

        @Override
        public String toString() {
            return String.format("SELICRA: %.2f%% a.a. | CDIR: %.2f%% a.a. | DÓLAR: R$ %.4f | EURO: R$ %.4f",
                    selicra, cdir, dolar, euro);
        }
    }

    /** Monta a resposta de 1 linha do servidor para o comando enviado pelo cliente. */
    public static String processarComando(String comando, DadosCotacoes cotacoes) {
        if (comando == null) {
            return ERRO_COMANDO_INVALIDO;
        }
        String cmd = comando.trim().toUpperCase();

        switch (cmd) {
            case CMD_SELICRA:
                return String.format(Locale.US, "OK;SELICRA=%.4f", cotacoes.getSelicra());
            case CMD_CDIR:
                return String.format(Locale.US, "OK;CDIR=%.4f", cotacoes.getCdir());
            case CMD_DOLAR:
                return String.format(Locale.US, "OK;DOLAR=%.4f", cotacoes.getDolar());
            case CMD_EURO:
                return String.format(Locale.US, "OK;EURO=%.4f", cotacoes.getEuro());
            case CMD_TODAS:
                return String.format(Locale.US, "OK;SELICRA=%.4f;CDIR=%.4f;DOLAR=%.4f;EURO=%.4f",
                        cotacoes.getSelicra(), cotacoes.getCdir(), cotacoes.getDolar(), cotacoes.getEuro());
            default:
                return ERRO_COMANDO_INVALIDO;
        }
    }

    /** Lê a resposta de um comando individual (ex.: "OK;DOLAR=5.2500"). */
    public static double lerValorUnico(String resposta, String chaveEsperada) throws IOException {
        validarOk(resposta);
        String[] partes = resposta.split(";");
        if (partes.length != 2) {
            throw new IOException("Resposta fora do protocolo: " + resposta);
        }
        return lerCampo(partes[1], chaveEsperada);
    }

    /** Lê a resposta do comando TODAS ("OK;SELICRA=...;CDIR=...;DOLAR=...;EURO=..."). */
    public static DadosCotacoes lerTodas(String resposta) throws IOException {
        validarOk(resposta);
        String[] partes = resposta.split(";");
        if (partes.length != 5) {
            throw new IOException("Resposta incompleta do servidor: " + resposta);
        }
        double selicra = lerCampo(partes[1], "SELICRA");
        double cdir = lerCampo(partes[2], "CDIR");
        double dolar = lerCampo(partes[3], "DOLAR");
        double euro = lerCampo(partes[4], "EURO");
        return new DadosCotacoes(selicra, cdir, dolar, euro);
    }

    private static void validarOk(String resposta) throws IOException {
        if (resposta == null || resposta.trim().isEmpty()) {
            throw new IOException("Servidor encerrou a conexão sem responder.");
        }
        if (resposta.startsWith("ERRO;")) {
            throw new IOException("Servidor retornou erro: " + resposta);
        }
        if (!resposta.startsWith("OK;")) {
            throw new IOException("Resposta desconhecida do servidor: " + resposta);
        }
    }

    private static double lerCampo(String texto, String chaveEsperada) throws IOException {
        String[] par = texto.split("=");
        if (par.length != 2 || !chaveEsperada.equals(par[0])) {
            throw new IOException("Esperava " + chaveEsperada + "=valor, mas veio: " + texto);
        }
        return Double.parseDouble(par[1]);
    }
}
