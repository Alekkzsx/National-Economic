package sistema;

import java.time.LocalDate;
import java.util.Scanner;

/**
 * Classe auxiliar simples para ler texto, números e datas pelo teclado (System.in).
 *
 * Existe para deixar o MenuCRUD limpo, sem repetir try/catch em toda pergunta ao usuário.
 */
public class Teclado {

    // =========================================================================
    // 1. ATRIBUTO E CONSTRUTOR
    // =========================================================================
    private final Scanner scanner;

    public Teclado() {
        this.scanner = new Scanner(System.in);
    }

    // =========================================================================
    // 2. MÉTODOS DE LEITURA (texto, inteiro, decimal e data)
    // =========================================================================

    /** Lê um texto obrigatório (repete a pergunta se o usuário apertar Enter vazio). */
    public String lerTexto(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            if (!scanner.hasNextLine()) {
                return "";
            }
            String texto = scanner.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("  Campo obrigatório. Tente novamente.");
        }
    }

    /** Lê um texto opcional: se o usuário apenas apertar Enter, devolve o valor padrão. */
    public String lerTextoOpcional(String mensagem, String valorPadrao) {
        System.out.print(mensagem);
        if (!scanner.hasNextLine()) {
            return valorPadrao;
        }
        String texto = scanner.nextLine().trim();
        return texto.isEmpty() ? valorPadrao : texto;
    }

    /** Lê um número inteiro garantindo que fique entre minimo e maximo. */
    public int lerInteiro(String mensagem, int minimo, int maximo) {
        while (true) {
            try {
                int valor = Integer.parseInt(lerTexto(mensagem));
                if (valor >= minimo && valor <= maximo) {
                    return valor;
                }
                System.out.println("  Digite um número entre " + minimo + " e " + maximo + ".");
            } catch (NumberFormatException e) {
                System.out.println("  Número inteiro inválido. Tente novamente.");
            }
        }
    }

    /** Lê um número decimal aceitando tanto ponto (1000.50) quanto vírgula (1000,50). */
    public double lerDecimal(String mensagem) {
        while (true) {
            try {
                String texto = lerTexto(mensagem).replace(",", ".");
                return Double.parseDouble(texto);
            } catch (NumberFormatException e) {
                System.out.println("  Número inválido (exemplo: 1000.50 ou 1000,50).");
            }
        }
    }

    /** Lê uma data no formato dd/MM/aaaa (apertando Enter vazio usa a data de hoje). */
    public LocalDate lerData(String mensagem) {
        LocalDate hoje = LocalDate.now();
        String hojeTexto = String.format("%02d/%02d/%04d",
                hoje.getDayOfMonth(), hoje.getMonthValue(), hoje.getYear());

        while (true) {
            String entrada = lerTextoOpcional(mensagem + " [dd/MM/aaaa, Enter = " + hojeTexto + "]: ", "");
            if (entrada.isEmpty()) {
                return hoje;
            }
            try {
                String[] partes = entrada.split("/");
                int dia = Integer.parseInt(partes[0]);
                int mes = Integer.parseInt(partes[1]);
                int ano = Integer.parseInt(partes[2]);
                return LocalDate.of(ano, mes, dia);
            } catch (Exception e) {
                System.out.println("  Data inválida! Use o formato dd/MM/aaaa (exemplo: 15/04/2026).");
            }
        }
    }

    /** Fecha o Scanner ao encerrar o programa. */
    public void fechar() {
        scanner.close();
    }
}
