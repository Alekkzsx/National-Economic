package modelo;

/**
 * ITEM 5 — Gestão de dados pessoais do cliente.
 *
 * Mantém o nome EXATO pedido no enunciado: DADOSPESSOAIS.
 * Guarda nome, CPF (validado pelos dígitos verificadores) e celular.
 *
 * Classe passível de herança, com métodos polimórficos e toString() sobrescrito.
 */
public class DADOSPESSOAIS {

    private String nome = "";
    private String cpf = "";     // guardado com 11 dígitos limpos (ex.: "52998224725")
    private String celular = ""; // guardado com 10 ou 11 dígitos limpos (ou vazio)

    // Construtores ------------------------------------------------------------

    /** Construtor vazio (facilita herança). */
    public DADOSPESSOAIS() {
    }

    /** Cria informando nome e CPF (celular fica vazio). */
    public DADOSPESSOAIS(String nome, String cpf) {
        aplicarDados(nome, cpf, "");
    }

    /** Cria informando nome, CPF e celular. */
    public DADOSPESSOAIS(String nome, String cpf, String celular) {
        aplicarDados(nome, cpf, celular);
    }

    private void aplicarDados(String nome, String cpf, String celular) {
        String nomeLimpo = validarNome(nome);
        String cpfLimpo = validarCpf(cpf);
        String celularLimpo = validarCelular(celular);

        this.nome = nomeLimpo;
        this.cpf = cpfLimpo;
        this.celular = celularLimpo;
    }

    // Métodos polimórficos (Item 5.2) -----------------------------------------

    /** Polimorfismo 1 (completo): cadastra nome, CPF e celular. */
    public void cadastrarDados(String nome, String cpf, String celular) {
        aplicarDados(nome, cpf, celular);
    }

    /** Polimorfismo 1 (resumido): cadastra apenas nome e CPF. */
    public void cadastrarDados(String nome, String cpf) {
        aplicarDados(nome, cpf, "");
    }

    /** Polimorfismo 2 (completo): altera nome, CPF e celular. */
    public void alterarDados(String nome, String cpf, String celular) {
        aplicarDados(nome, cpf, celular);
    }

    /** Polimorfismo 2 (parcial): altera nome e celular mantendo o CPF atual. */
    public void alterarDados(String nome, String celular) {
        this.nome = validarNome(nome);
        this.celular = validarCelular(celular);
    }

    // Validações simples (sem Streams ou recursos avançados) ------------------

    private static String validarNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do cliente não pode ficar vazio.");
        }
        return nome.trim();
    }

    /** Limpa pontos/traços e valida os dígitos verificadores do CPF. */
    public static String validarCpf(String cpf) {
        String digitos = apenasDigitos(cpf);
        if (!cpfValido(digitos)) {
            throw new IllegalArgumentException("CPF inválido: " + cpf);
        }
        return digitos;
    }

    /** Confere passo a passo se o CPF é matematicamente válido. */
    public static boolean cpfValido(String cpf) {
        String d = apenasDigitos(cpf);

        // Passo 1: precisa ter exatamente 11 dígitos
        if (d.length() != 11) {
            return false;
        }

        // Passo 2: não pode ter todos os dígitos iguais (ex.: 11111111111)
        boolean todosIguais = true;
        for (int i = 1; i < 11; i++) {
            if (d.charAt(i) != d.charAt(0)) {
                todosIguais = false;
                break;
            }
        }
        if (todosIguais) {
            return false;
        }

        // Passo 3: calcula o 1º dígito verificador (pesos de 10 até 2)
        int soma1 = 0;
        for (int i = 0; i < 9; i++) {
            soma1 += (d.charAt(i) - '0') * (10 - i);
        }
        int digito1 = 11 - (soma1 % 11);
        if (digito1 >= 10) {
            digito1 = 0;
        }

        // Passo 4: calcula o 2º dígito verificador (pesos de 11 até 2)
        int soma2 = 0;
        for (int i = 0; i < 10; i++) {
            soma2 += (d.charAt(i) - '0') * (11 - i);
        }
        int digito2 = 11 - (soma2 % 11);
        if (digito2 >= 10) {
            digito2 = 0;
        }

        return digito1 == (d.charAt(9) - '0') && digito2 == (d.charAt(10) - '0');
    }

    private static String validarCelular(String celular) {
        if (celular == null || celular.trim().isEmpty()) {
            return "";
        }
        String digitos = apenasDigitos(celular);
        if (digitos.length() < 10 || digitos.length() > 11) {
            throw new IllegalArgumentException("Celular inválido: informe DDD + número (10 ou 11 dígitos).");
        }
        return digitos;
    }

    /** Mantém apenas os caracteres numéricos (0 a 9) de um texto. */
    public static String apenasDigitos(String texto) {
        if (texto == null) {
            return "";
        }
        StringBuilder resultado = new StringBuilder();
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c >= '0' && c <= '9') {
                resultado.append(c);
            }
        }
        return resultado.toString();
    }

    // Formatação para exibir bonito na tela -----------------------------------

    public String getCpfFormatado() {
        if (cpf.length() != 11) return cpf;
        return cpf.substring(0, 3) + "." + cpf.substring(3, 6) + "."
                + cpf.substring(6, 9) + "-" + cpf.substring(9, 11);
    }

    public String getCelularFormatado() {
        if (celular.length() == 11) {
            return "(" + celular.substring(0, 2) + ") " + celular.substring(2, 7) + "-" + celular.substring(7);
        }
        if (celular.length() == 10) {
            return "(" + celular.substring(0, 2) + ") " + celular.substring(2, 6) + "-" + celular.substring(6);
        }
        return celular.isEmpty() ? "(não informado)" : celular;
    }

    // Getters e Setters de todos os atributos ---------------------------------

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = validarNome(nome); }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = validarCpf(cpf); }

    public String getCelular() { return celular; }
    public void setCelular(String celular) { this.celular = validarCelular(celular); }

    @Override
    public String toString() {
        return "Nome: " + nome + " | CPF: " + getCpfFormatado() + " | Celular: " + getCelularFormatado();
    }
}
