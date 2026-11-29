package servidor;

import java.util.Locale;

/**
 * ITEM 9 — Define o PROTOCOLO de comunicação em texto entre ServidorCotacoes e ClienteCotacoes.
 *
 * Como funciona a conversa pela rede (1 linha de pergunta -> 1 linha de resposta):
 *   Cliente envia:  "SELICRA"  ->  Servidor responde: "OK;SELICRA;10.5000"
 *   Cliente envia:  "CDIR"     ->  Servidor responde: "OK;CDIR;10.4000"
 *   Cliente envia:  "DOLAR"    ->  Servidor responde: "OK;DOLAR;5.5430"
 *   Cliente envia:  "EURO"     ->  Servidor responde: "OK;EURO;6.0646"
 *   Cliente envia:  "TODAS"    ->  Servidor responde: "OK;TODAS;10.5000;10.4000;5.5430;6.0646"
 *   Outro comando:  "QUALQUER" ->  Servidor responde: "ERRO;COMANDO_INVALIDO"
 */
public class Protocolo {

    // =========================================================================
    // 1. CONSTANTES (palavras combinadas do protocolo)
    // =========================================================================
    public static final String CMD_SELICRA = "SELICRA";
    public static final String CMD_CDIR    = "CDIR";
    public static final String CMD_DOLAR   = "DOLAR";
    public static final String CMD_EURO    = "EURO";
    public static final String CMD_TODAS   = "TODAS";

    public static final String RESPOSTA_ERRO_COMANDO = "ERRO;COMANDO_INVALIDO";

    // =========================================================================
    // 2. REGRAS PRINCIPAIS (montar resposta do servidor e ler resposta no cliente)
    // =========================================================================

    /** Usado pelo SERVIDOR: recebe o comando do cliente e monta a linha de resposta. */
    public static String gerarResposta(String comandoRecebido,
                                       double selicra, double cdir, double dolar, double euro) {
        if (comandoRecebido == null) {
            return RESPOSTA_ERRO_COMANDO;
        }
        String comando = comandoRecebido.trim().toUpperCase();

        switch (comando) {
            case CMD_SELICRA:
                return String.format(Locale.US, "OK;SELICRA;%.4f", selicra);
            case CMD_CDIR:
                return String.format(Locale.US, "OK;CDIR;%.4f", cdir);
            case CMD_DOLAR:
                return String.format(Locale.US, "OK;DOLAR;%.4f", dolar);
            case CMD_EURO:
                return String.format(Locale.US, "OK;EURO;%.4f", euro);
            case CMD_TODAS:
                return String.format(Locale.US, "OK;TODAS;%.4f;%.4f;%.4f;%.4f", selicra, cdir, dolar, euro);
            default:
                return RESPOSTA_ERRO_COMANDO;
        }
    }

    /** Usado pelo CLIENTE: lê um único número de respostas como "OK;DOLAR;5.5430". */
    public static double lerValorUnico(String resposta) {
        validarRespostaOk(resposta);
        String[] partes = resposta.trim().split(";");
        if (partes.length < 3) {
            throw new IllegalArgumentException("Resposta incompleta do servidor: " + resposta);
        }
        return Double.parseDouble(partes[2]);
    }

    /** Usado pelo CLIENTE: lê as 4 cotações de "OK;TODAS;10.5000;10.4000;5.5430;6.0646". */
    public static DadosCotacoes lerTodas(String resposta) {
        validarRespostaOk(resposta);
        String[] partes = resposta.trim().split(";");
        if (partes.length < 6 || !CMD_TODAS.equals(partes[1])) {
            throw new IllegalArgumentException("Resposta TODAS inválida: " + resposta);
        }
        double selicra = Double.parseDouble(partes[2]);
        double cdir = Double.parseDouble(partes[3]);
        double dolar = Double.parseDouble(partes[4]);
        double euro = Double.parseDouble(partes[5]);
        return new DadosCotacoes(selicra, cdir, dolar, euro);
    }

    private static void validarRespostaOk(String resposta) {
        if (resposta == null || !resposta.trim().startsWith("OK;")) {
            throw new IllegalArgumentException("Servidor respondeu erro ou mensagem inválida: " + resposta);
        }
    }

    // =========================================================================
    // 3. CLASSE AUXILIAR (pacote simples com os 4 valores recebidos do servidor)
    // =========================================================================

    /** Guarda juntas as 4 cotações devolvidas pelo comando TODAS. */
    public static class DadosCotacoes {
        private final double selicra;
        private final double cdir;
        private final double dolar;
        private final double euro;

        public DadosCotacoes(double selicra, double cdir, double dolar, double euro) {
            this.selicra = selicra;
            this.cdir = cdir;
            this.dolar = dolar;
            this.euro = euro;
        }

        public double getSelicra() { return selicra; }
        public double getCdir()    { return cdir; }
        public double getDolar()   { return dolar; }
        public double getEuro()    { return euro; }

        @Override
        public String toString() {
            return String.format("SELICRA: %.2f%% a.a. | CDIR: %.2f%% a.a. | DÓLAR: R$ %.4f | EURO: R$ %.4f",
                    selicra, cdir, dolar, euro);
        }
    }
}
