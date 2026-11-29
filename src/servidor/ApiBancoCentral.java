package servidor;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;

/**
 * ITEM 9 — Busca as cotações REAIS de DÓLAR e EURO na API pública PTAX do Banco Central.
 *
 * Sem bibliotecas externas e SEM expressões regulares: lê o texto JSON usando
 * apenas split, indexOf e substring, para que qualquer iniciante entenda cada linha.
 *
 * Exemplo de uso:
 *   double[] cotacoes = ApiBancoCentral.buscarDolarEEuro();
 *   double dolar = cotacoes[0];
 *   double euro  = cotacoes[1];
 */
public class ApiBancoCentral {

    // =========================================================================
    // 1. CONSTANTES
    // =========================================================================
    private static final String URL_BASE =
            "https://olinda.bcb.gov.br/olinda/servico/PTAX/versao/v1/odata/";

    // =========================================================================
    // 2. REGRAS PRINCIPAIS (consulta HTTP + leitura simples do JSON)
    // =========================================================================

    /**
     * Consulta os últimos 10 dias no Banco Central (assim funciona também em sábados,
     * domingos e feriados) e devolve um vetor de 2 posições:
     *   resultado[0] = Dólar de venda mais recente (em R$)
     *   resultado[1] = Euro de venda mais recente  (em R$)
     */
    public static double[] buscarDolarEEuro() throws IOException, InterruptedException {
        // Passo 1: monta a janela dos últimos 10 dias no formato MM-dd-yyyy exigido pelo BCB
        LocalDate hoje = LocalDate.now();
        String dataInicio = formatarDataBancoCentral(hoje.minusDays(10));
        String dataFim = formatarDataBancoCentral(hoje);

        // Passo 2: monta os dois endereços oficiais (Dólar e Euro)
        String urlDolar = URL_BASE
                + "CotacaoDolarPeriodo(dataInicial=@dataInicial,dataFinalCotacao=@dataFinalCotacao)"
                + "?@dataInicial='" + dataInicio + "'&@dataFinalCotacao='" + dataFim + "'&$format=json";

        String urlEuro = URL_BASE
                + "CotacaoMoedaPeriodo(moeda=@moeda,dataInicial=@dataInicial,dataFinalCotacao=@dataFinalCotacao)"
                + "?@moeda='EUR'&@dataInicial='" + dataInicio + "'&@dataFinalCotacao='" + dataFim + "'&$format=json";

        // Passo 3: baixa os dois textos JSON reais pela internet
        String jsonDolar = baixarTextoHttp(urlDolar);
        String jsonEuro = baixarTextoHttp(urlEuro);

        // Passo 4: extrai o valor mais recente de cada moeda (Euro filtra boletim Fechamento)
        double dolar = extrairCotacaoMaisRecente(jsonDolar, false);
        double euro = extrairCotacaoMaisRecente(jsonEuro, true);

        return new double[]{dolar, euro};
    }

    /**
     * Lê um JSON do Banco Central usando apenas split, indexOf e substring
     * e devolve o campo "cotacaoVenda" da data mais recente.
     */
    public static double extrairCotacaoMaisRecente(String json, boolean somenteFechamento) throws IOException {
        if (json == null || json.trim().isEmpty()) {
            throw new IOException("Resposta vazia do Banco Central.");
        }

        String dataMaisRecente = null;
        double valorMaisRecente = -1.0;

        // Passo 1: cada item do JSON começa com "{" -> quebramos o texto em blocos
        String[] blocos = json.split("\\{");
        for (int i = 0; i < blocos.length; i++) {
            String bloco = blocos[i];

            // Passo 2: quando for Euro, consideramos apenas o boletim "Fechamento"
            if (somenteFechamento) {
                String boletim = extrairTexto(bloco, "\"tipoBoletim\"");
                if (!"Fechamento".equals(boletim)) {
                    continue;
                }
            }

            // Passo 3: lê o número de cotacaoVenda e o texto de dataHoraCotacao
            double venda = extrairNumero(bloco, "\"cotacaoVenda\"");
            String dataHora = extrairTexto(bloco, "\"dataHoraCotacao\"");

            // Passo 4: como a data vem em "AAAA-MM-DD HH:mm:ss", comparar texto já ordena por data
            if (venda > 0 && dataHora != null) {
                if (dataMaisRecente == null || dataHora.compareTo(dataMaisRecente) > 0) {
                    dataMaisRecente = dataHora;
                    valorMaisRecente = venda;
                }
            }
        }

        if (valorMaisRecente <= 0) {
            throw new IOException("Nenhuma cotação válida encontrada no JSON do Banco Central.");
        }
        return valorMaisRecente;
    }

    // =========================================================================
    // 3. AUXILIARES SIMPLES (HTTP e busca de texto dentro de um bloco JSON)
    // =========================================================================

    private static String formatarDataBancoCentral(LocalDate data) {
        return String.format("%02d-%02d-%04d", data.getMonthValue(), data.getDayOfMonth(), data.getYear());
    }

    private static String baixarTextoHttp(String url) throws IOException, InterruptedException {
        HttpClient clienteHttp = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(8))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();

        HttpRequest pedido = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(8))
                .GET()
                .build();

        HttpResponse<String> resposta = clienteHttp.send(
                pedido, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        if (resposta.statusCode() != 200) {
            throw new IOException("Banco Central retornou código HTTP " + resposta.statusCode());
        }
        return resposta.body();
    }

    // Procura "chave": 5.4321 dentro do bloco e devolve o número
    private static double extrairNumero(String bloco, String chave) {
        int pos = bloco.indexOf(chave);
        if (pos == -1) return -1;

        int inicio = bloco.indexOf(':', pos) + 1;
        if (inicio <= 0) return -1;

        while (inicio < bloco.length() && bloco.charAt(inicio) == ' ') {
            inicio++;
        }

        int fim = inicio;
        while (fim < bloco.length()) {
            char c = bloco.charAt(fim);
            if ((c >= '0' && c <= '9') || c == '.') {
                fim++;
            } else {
                break;
            }
        }

        if (fim == inicio) return -1;
        return Double.parseDouble(bloco.substring(inicio, fim));
    }

    // Procura "chave": "texto" dentro do bloco e devolve o conteúdo sem aspas
    private static String extrairTexto(String bloco, String chave) {
        int pos = bloco.indexOf(chave);
        if (pos == -1) return null;

        int doisPontos = bloco.indexOf(':', pos);
        if (doisPontos == -1) return null;

        int aspa1 = bloco.indexOf('"', doisPontos + 1);
        if (aspa1 == -1) return null;

        int aspa2 = bloco.indexOf('"', aspa1 + 1);
        if (aspa2 == -1) return null;

        return bloco.substring(aspa1 + 1, aspa2);
    }
}
