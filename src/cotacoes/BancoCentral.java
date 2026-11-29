package cotacoes;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;

/**
 * ITEM 9 — Busca as cotações reais de DÓLAR e EURO na API pública PTAX do Banco Central.
 *
 * Feito sem bibliotecas externas e SEM expressões regulares (usa apenas split, indexOf e substring),
 * para que qualquer iniciante consiga ler e entender cada linha.
 */
public class BancoCentral {

    private static final String URL_BASE =
            "https://olinda.bcb.gov.br/olinda/servico/PTAX/versao/v1/odata/";

    /**
     * Consulta os últimos 10 dias no Banco Central (para funcionar também em fins de semana/feriados)
     * e devolve um vetor de 2 posições:
     *   resultado[0] = Dólar (em R$)
     *   resultado[1] = Euro  (em R$)
     */
    public static double[] buscarDolarEEuro() throws IOException, InterruptedException {
        LocalDate hoje = LocalDate.now();
        String inicio = formatarDataBcb(hoje.minusDays(10));
        String fim = formatarDataBcb(hoje);

        String urlDolar = URL_BASE
                + "CotacaoDolarPeriodo(dataInicial=@dataInicial,dataFinalCotacao=@dataFinalCotacao)"
                + "?@dataInicial='" + inicio + "'&@dataFinalCotacao='" + fim + "'&$format=json";

        String urlEuro = URL_BASE
                + "CotacaoMoedaPeriodo(moeda=@moeda,dataInicial=@dataInicial,dataFinalCotacao=@dataFinalCotacao)"
                + "?@moeda='EUR'&@dataInicial='" + inicio + "'&@dataFinalCotacao='" + fim + "'&$format=json";

        String jsonDolar = baixarTexto(urlDolar);
        String jsonEuro = baixarTexto(urlEuro);

        double dolar = extrairCotacaoMaisRecente(jsonDolar, false);
        double euro = extrairCotacaoMaisRecente(jsonEuro, true); // para o Euro, usa boletim Fechamento
        return new double[]{dolar, euro};
    }

    // Formata a data no padrão MM-dd-yyyy exigido pela API do Banco Central
    private static String formatarDataBcb(LocalDate data) {
        return String.format("%02d-%02d-%04d", data.getMonthValue(), data.getDayOfMonth(), data.getYear());
    }

    // Faz uma requisição HTTP GET simples e retorna o texto JSON da resposta
    private static String baixarTexto(String url) throws IOException, InterruptedException {
        HttpClient cliente = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(8))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();

        HttpRequest pedido = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(8))
                .GET()
                .build();

        HttpResponse<String> resposta = cliente.send(pedido, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (resposta.statusCode() != 200) {
            throw new IOException("Banco Central retornou código HTTP " + resposta.statusCode());
        }
        return resposta.body();
    }

    /**
     * Lê o texto JSON do Banco Central usando apenas split/indexOf/substring
     * e devolve a cotacaoVenda mais recente.
     */
    public static double extrairCotacaoMaisRecente(String json, boolean somenteFechamento) throws IOException {
        if (json == null || json.trim().isEmpty()) {
            throw new IOException("Resposta vazia do Banco Central.");
        }

        String dataMaisRecente = null;
        double valorMaisRecente = -1.0;

        // Cada registro do JSON começa com "{" -> quebramos o texto em blocos
        String[] blocos = json.split("\\{");
        for (int i = 0; i < blocos.length; i++) {
            String bloco = blocos[i];

            if (somenteFechamento) {
                String boletim = extrairTexto(bloco, "\"tipoBoletim\"");
                if (!"Fechamento".equals(boletim)) {
                    continue;
                }
            }

            double venda = extrairNumero(bloco, "\"cotacaoVenda\"");
            String dataHora = extrairTexto(bloco, "\"dataHoraCotacao\"");

            // Como a data vem no formato "AAAA-MM-DD HH:mm:ss", comparar texto já ordena do mais antigo ao mais novo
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

    // Procura "chave": 5.25 dentro de um bloco JSON e devolve o número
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

    // Procura "chave": "texto" dentro de um bloco JSON e devolve o texto sem aspas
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
