package cliente;

/**
 * ITEM 5 — Guarda os dados pessoais de um cliente: Nome, CPF (validado) e Celular.
 *
 * IMPORTANTE: O nome desta classe ("DADOSPESSOAIS") foi mantido exatamente como
 * exigido no enunciado oficial da atividade.
 *
 * Exemplo de uso:
 *   DADOSPESSOAIS cliente = new DADOSPESSOAIS("Maria Silva", "52998224725", "19991234567");
 *   System.out.println(cliente); // Maria Silva | CPF: 529.982.247-25 | Celular: (19) 99123-4567
 *
 * Classe passível de herança (não é final).
 */
public class DADOSPESSOAIS {

    // =========================================================================
    // 1. ATRIBUTOS
    // =========================================================================
    private String nome = "";    // Nome completo do cliente
    private String cpf = "";     // 11 dígitos numéricos do CPF (validado)
    private String celular = ""; // 10 ou 11 dígitos com DDD (opcional)

    // =========================================================================
    // 2. CONSTRUTORES
    // =========================================================================

    /** Construtor vazio (facilita herança e leitura de arquivo). */
    public DADOSPESSOAIS() {
    }

    /** Construtor com nome e CPF (celular fica vazio). */
    public DADOSPESSOAIS(String nome, String cpf) {
        inicializar(nome, cpf, "");
    }

    /** Construtor completo com nome, CPF e celular. */
    public DADOSPESSOAIS(String nome, String cpf, String celular) {
        inicializar(nome, cpf, celular);
    }

    // Valida e grava os 3 campos (privado para evitar avisos de herança no construtor)
    private void inicializar(String nome, String cpf, String celular) {
        String nomeValido = validarNome(nome);
        String cpfValido = validarEFormatarCpfLimpo(cpf);
        String celularValido = validarCelular(celular);

        this.nome = nomeValido;
        this.cpf = cpfValido;
        this.celular = celularValido;
    }

    // =========================================================================
    // 3. REGRAS PRINCIPAIS (cadastrarDados, alterarDados, validação oficial de CPF)
    // =========================================================================

    /** Cadastra nome e CPF (polimorfismo por sobrecarga). */
    public void cadastrarDados(String nome, String cpf) {
        inicializar(nome, cpf, "");
    }

    /** Cadastra nome, CPF e celular (polimorfismo por sobrecarga). */
    public void cadastrarDados(String nome, String cpf, String celular) {
        inicializar(nome, cpf, celular);
    }

    /** Altera nome e celular mantendo o mesmo CPF (polimorfismo por sobrecarga). */
    public void alterarDados(String novoNome, String novoCelular) {
        this.nome = validarNome(novoNome);
        this.celular = validarCelular(novoCelular);
    }

    /** Altera nome, CPF e celular de uma só vez (polimorfismo por sobrecarga). */
    public void alterarDados(String novoNome, String novoCpf, String novoCelular) {
        inicializar(novoNome, novoCpf, novoCelular);
    }

    /** Extrai somente os dígitos (0 a 9) de um texto, sem usar expressões regulares. */
    public static String apenasDigitos(String texto) {
        if (texto == null) {
            return "";
        }
        String resultado = "";
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c >= '0' && c <= '9') {
                resultado += c;
            }
        }
        return resultado;
    }

    /**
     * Valida um CPF brasileiro usando a regra oficial da Receita Federal (módulo 11).
     * Feito apenas com laços for simples para facilitar a leitura.
     */
    public static boolean validarCPF(String cpfTexto) {
        String digitos = apenasDigitos(cpfTexto);

        // Passo 1: todo CPF precisa ter exatamente 11 números
        if (digitos.length() != 11) {
            return false;
        }

        // Passo 2: rejeita CPFs com todos os 11 dígitos iguais (ex.: 11111111111)
        boolean todosIguais = true;
        for (int i = 1; i < 11; i++) {
            if (digitos.charAt(i) != digitos.charAt(0)) {
                todosIguais = false;
                break;
            }
        }
        if (todosIguais) {
            return false;
        }

        // Passo 3: calcula o 1º dígito verificador (pesos de 10 até 2 sobre os 9 primeiros)
        int soma1 = 0;
        for (int i = 0; i < 9; i++) {
            int numero = digitos.charAt(i) - '0';
            soma1 += numero * (10 - i);
        }
        int resto1 = (soma1 * 10) % 11;
        int digito1 = (resto1 == 10) ? 0 : resto1;
        if (digito1 != (digitos.charAt(9) - '0')) {
            return false;
        }

        // Passo 4: calcula o 2º dígito verificador (pesos de 11 até 2 sobre os 10 primeiros)
        int soma2 = 0;
        for (int i = 0; i < 10; i++) {
            int numero = digitos.charAt(i) - '0';
            soma2 += numero * (11 - i);
        }
        int resto2 = (soma2 * 10) % 11;
        int digito2 = (resto2 == 10) ? 0 : resto2;
        return digito2 == (digitos.charAt(10) - '0');
    }

    private static String validarNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome completo do cliente é obrigatório.");
        }
        return nome.trim();
    }

    private static String validarEFormatarCpfLimpo(String cpfTexto) {
        String digitos = apenasDigitos(cpfTexto);
        if (!validarCPF(digitos)) {
            throw new IllegalArgumentException("CPF inválido: " + cpfTexto);
        }
        return digitos;
    }

    private static String validarCelular(String celularTexto) {
        String digitos = apenasDigitos(celularTexto);
        if (digitos.isEmpty()) {
            return ""; // celular é opcional
        }
        if (digitos.length() != 10 && digitos.length() != 11) {
            throw new IllegalArgumentException("Celular deve ter 10 ou 11 dígitos com DDD.");
        }
        return digitos;
    }

    // =========================================================================
    // 4. GETTERS, SETTERS E FORMATADORES
    // =========================================================================

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = validarNome(nome);
    }

    /** Retorna o CPF apenas com os 11 dígitos numéricos. */
    public String getCpf() {
        return cpf;
    }

    /** Retorna o CPF formatado no padrão 000.000.000-00. */
    public String getCpfFormatado() {
        if (cpf.length() != 11) {
            return cpf;
        }
        return cpf.substring(0, 3) + "." + cpf.substring(3, 6) + "."
                + cpf.substring(6, 9) + "-" + cpf.substring(9, 11);
    }

    public void setCpf(String cpf) {
        this.cpf = validarEFormatarCpfLimpo(cpf);
    }

    /** Retorna o celular apenas com números (ou vazio se não informado). */
    public String getCelular() {
        return celular;
    }

    /** Retorna o celular formatado com DDD, ex.: (19) 99123-4567. */
    public String getCelularFormatado() {
        if (celular.length() == 11) {
            return "(" + celular.substring(0, 2) + ") " + celular.substring(2, 7) + "-" + celular.substring(7);
        }
        if (celular.length() == 10) {
            return "(" + celular.substring(0, 2) + ") " + celular.substring(2, 6) + "-" + celular.substring(6);
        }
        return "Não informado";
    }

    public void setCelular(String celular) {
        this.celular = validarCelular(celular);
    }

    // =========================================================================
    // 5. TEXTO DE EXIBIÇÃO (sobreposição do método toString)
    // =========================================================================

    @Override
    public String toString() {
        return nome + " | CPF: " + getCpfFormatado() + " | Celular: " + getCelularFormatado();
    }
}
