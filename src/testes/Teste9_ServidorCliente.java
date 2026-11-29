package testes;

import servidor.ApiBancoCentral;
import servidor.ClienteCotacoes;
import servidor.Protocolo;
import servidor.Protocolo.DadosCotacoes;
import servidor.ServidorCotacoes;
import sistema.SGI;

import java.io.IOException;

/** Testes do ITEM 9 — ApiBancoCentral (sem regex), Protocolo, ServidorCotacoes (Thread) e ClienteCotacoes. */
public class Teste9_ServidorCliente {

    // Thread auxiliar para testar múltiplos clientes simultâneos (usando extends Thread)
    private static class ClienteSimultaneo extends Thread {
        private final int porta;
        private boolean sucesso = false;

        public ClienteSimultaneo(int porta) {
            this.porta = porta;
        }

        @Override
        public void run() {
            try {
                ClienteCotacoes cliente = new ClienteCotacoes("localhost", porta);
                DadosCotacoes dados = cliente.consultarTodas();
                if (dados.getSelicra() == 10.50 && dados.getDolar() == 5.5430) {
                    sucesso = true;
                }
            } catch (IOException ignored) {
                sucesso = false;
            }
        }

        public boolean teveSucesso() {
            return sucesso;
        }
    }

    public static void executar() throws Exception {
        // 1. Leitura do JSON do Banco Central SEM regex (Dólar + Euro com filtro Fechamento)
        String jsonDolar = "{\"value\":["
                + "{\"cotacaoVenda\":5.4100,\"dataHoraCotacao\":\"2026-04-08 13:00:00\"},"
                + "{\"cotacaoVenda\":5.5430,\"dataHoraCotacao\":\"2026-04-09 13:00:00\"}"
                + "]}";
        assert ApiBancoCentral.extrairCotacaoMaisRecente(jsonDolar, false) == 5.5430;

        String jsonEuro = "{\"value\":["
                + "{\"cotacaoVenda\":6.0100,\"dataHoraCotacao\":\"2026-04-09 10:00:00\",\"tipoBoletim\":\"Abertura\"},"
                + "{\"cotacaoVenda\":6.0646,\"dataHoraCotacao\":\"2026-04-09 13:00:00\",\"tipoBoletim\":\"Fechamento\"},"
                + "{\"cotacaoVenda\":6.1200,\"dataHoraCotacao\":\"2026-04-09 14:00:00\",\"tipoBoletim\":\"Intermediário\"}"
                + "]}";
        assert ApiBancoCentral.extrairCotacaoMaisRecente(jsonEuro, true) == 6.0646;

        // 2. Servidor TCP real em porta livre (0) atendendo todos os comandos do Protocolo
        ServidorCotacoes servidor = new ServidorCotacoes(0, 10.50, 10.40, 5.5430, 6.0646);
        servidor.iniciarEmSegundoPlano();
        int porta = servidor.getPorta();

        try {
            ClienteCotacoes cliente = new ClienteCotacoes("localhost", porta);
            assert cliente.consultarSelicra() == 10.50;
            assert cliente.consultarCdir() == 10.40;
            assert cliente.consultarDolar() == 5.5430;
            assert cliente.consultarEuro() == 6.0646;

            DadosCotacoes todas = cliente.consultarTodas();
            assert todas.getSelicra() == 10.50 && todas.getEuro() == 6.0646;

            // Comando desconhecido deve devolver ERRO;COMANDO_INVALIDO
            String respostaInvalida = cliente.enviarComando("COMANDO_NAO_EXISTE");
            assert Protocolo.RESPOSTA_ERRO_COMANDO.equals(respostaInvalida);

            // 3. Concorrência real: 8 clientes simultâneos em Threads separadas
            ClienteSimultaneo[] threads = new ClienteSimultaneo[8];
            for (int i = 0; i < threads.length; i++) {
                threads[i] = new ClienteSimultaneo(porta);
                threads[i].start();
            }
            for (int i = 0; i < threads.length; i++) {
                threads[i].join(5000);
                assert threads[i].teveSucesso() : "Thread cliente #" + i + " falhou";
            }

            // 4. Integração com o SGI (Item 7 + Item 9)
            SGI sgi = new SGI();
            sgi.definirCotacoes(todas.getSelicra(), todas.getCdir(), todas.getDolar(), todas.getEuro());
            assert sgi.temCotacoesCarregadas();
            assert Math.abs(SGI.converterTaxaAnualParaMensal(12.0) - 1.0) < 0.0001;
        } finally {
            servidor.parar();
        }

        System.out.println("[OK] Teste 9 — ServidorCotacoes/ClienteCotacoes (JSON BCB, TCP, Protocolo, 8 Threads, SGI)");
    }
}
