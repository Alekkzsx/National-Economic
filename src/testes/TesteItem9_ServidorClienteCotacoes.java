package testes;

import cotacoes.BancoCentral;
import cotacoes.ClienteCotacoes;
import cotacoes.ProtocoloCotacoes;
import cotacoes.ProtocoloCotacoes.DadosCotacoes;
import cotacoes.ServidorCotacoes;
import gestao.SGI;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/** Testes do Item 9 — BancoCentral (sem regex), Protocolo, Servidor TCP, Cliente TCP e integração SGI. */
public class TesteItem9_ServidorClienteCotacoes {

    public static void executar() throws Exception {
        // 1) Testa leitura do JSON do Banco Central sem usar internet nem regex
        String jsonDolar = "{\"value\":["
                + "{\"cotacaoVenda\":5.10,\"dataHoraCotacao\":\"2026-04-01 13:00:00.000\"},"
                + "{\"cotacaoVenda\":5.25,\"dataHoraCotacao\":\"2026-04-02 13:00:00.000\"}"
                + "]}";
        ExecutarTestes.verificarIgual(5.25, BancoCentral.extrairCotacaoMaisRecente(jsonDolar, false),
                "Cotação mais recente do Dólar");

        String jsonEuro = "{\"value\":["
                + "{\"cotacaoVenda\":5.60,\"dataHoraCotacao\":\"2026-04-02 10:00:00.000\",\"tipoBoletim\":\"Abertura\"},"
                + "{\"cotacaoVenda\":5.72,\"dataHoraCotacao\":\"2026-04-02 13:00:00.000\",\"tipoBoletim\":\"Fechamento\"},"
                + "{\"cotacaoVenda\":5.99,\"dataHoraCotacao\":\"2026-04-02 15:00:00.000\",\"tipoBoletim\":\"Intermediário\"}"
                + "]}";
        ExecutarTestes.verificarIgual(5.72, BancoCentral.extrairCotacaoMaisRecente(jsonEuro, true),
                "Para Euro, pega somente boletim Fechamento");

        // 2) Liga o ServidorCotacoes em porta livre (0) em segundo plano
        ServidorCotacoes servidor = new ServidorCotacoes(0, 10.50, 10.40, 5.25, 5.72);
        servidor.iniciarEmSegundoPlano();
        try {
            final ClienteCotacoes cliente = new ClienteCotacoes("localhost", servidor.getPorta());

            ExecutarTestes.verificarIgual(10.50, cliente.consultarSelicra(), "Comando SELICRA");
            ExecutarTestes.verificarIgual(10.40, cliente.consultarCdir(), "Comando CDIR");
            ExecutarTestes.verificarIgual(5.25, cliente.consultarDolar(), "Comando DOLAR");
            ExecutarTestes.verificarIgual(5.72, cliente.consultarEuro(), "Comando EURO");

            DadosCotacoes todas = cliente.consultarTodas();
            ExecutarTestes.verificarIgual(10.50, todas.getSelicra(), "TODAS -> SELICRA");
            ExecutarTestes.verificarIgual(10.40, todas.getCdir(), "TODAS -> CDIR");
            ExecutarTestes.verificarIgual(5.25, todas.getDolar(), "TODAS -> DOLAR");
            ExecutarTestes.verificarIgual(5.72, todas.getEuro(), "TODAS -> EURO");

            ExecutarTestes.verificar(ProtocoloCotacoes.ERRO_COMANDO_INVALIDO.equals(cliente.enviarComando("QUALQUER")),
                    "Comando inválido devolve ERRO;COMANDO_INVALIDO");

            // 3) Testa 8 clientes consultando ao mesmo tempo em paralelo
            final AtomicBoolean falhou = new AtomicBoolean(false);
            List<Thread> threads = new ArrayList<>();
            for (int i = 0; i < 8; i++) {
                Thread t = new Thread(new Runnable() {
                    public void run() {
                        try {
                            DadosCotacoes d = cliente.consultarTodas();
                            if (Math.abs(d.getSelicra() - 10.50) > 0.01) falhou.set(true);
                        } catch (Exception e) {
                            falhou.set(true);
                        }
                    }
                });
                threads.add(t);
                t.start();
            }
            for (Thread t : threads) t.join(3000);
            ExecutarTestes.verificar(!falhou.get(), "8 clientes simultâneos funcionaram");

            // 4) Integração com o SGI
            SGI sgi = new SGI();
            sgi.definirCotacoes(todas.getSelicra(), todas.getCdir(), todas.getDolar(), todas.getEuro());
            ExecutarTestes.verificar(sgi.temCotacoesCarregadas(), "Cotações registradas no SGI");
            ExecutarTestes.verificarIgual(10.50 / 12.0, SGI.converterTaxaAnualParaMensal(sgi.getSelicra()),
                    "SELICRA anual -> mensal");
        } finally {
            servidor.parar();
        }
    }
}
