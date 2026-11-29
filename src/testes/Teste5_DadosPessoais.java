package testes;

import cliente.DADOSPESSOAIS;

/** Testes do ITEM 5 — DADOSPESSOAIS (validação oficial de CPF, celular, polimorfismo). */
public class Teste5_DadosPessoais {

    public static void executar() {
        // 1. CPFs válidos conhecidos e CPFs inválidos (sequência repetida e dígito errado)
        assert DADOSPESSOAIS.validarCPF("52998224725");
        assert DADOSPESSOAIS.validarCPF("111.444.777-35");
        assert DADOSPESSOAIS.validarCPF("71428793860");
        assert !DADOSPESSOAIS.validarCPF("11111111111") : "Todos dígitos iguais deve ser rejeitado";
        assert !DADOSPESSOAIS.validarCPF("52998224720") : "Dígito verificador errado deve ser rejeitado";
        assert !DADOSPESSOAIS.validarCPF("12345");

        // 2. Construtor + formatação + toString()
        DADOSPESSOAIS pessoa = new DADOSPESSOAIS("Ana Paula", "529.982.247-25", "(19) 99123-4567");
        assert pessoa.getCpf().equals("52998224725");
        assert pessoa.getCpfFormatado().equals("529.982.247-25");
        assert pessoa.getCelularFormatado().equals("(19) 99123-4567");
        assert pessoa.toString().contains("Ana Paula") && pessoa.toString().contains("529.982.247-25");

        // 3. Polimorfismo em cadastrarDados e alterarDados
        DADOSPESSOAIS outro = new DADOSPESSOAIS();
        outro.cadastrarDados("João Pedro", "11144477735");
        assert outro.getCelularFormatado().equals("Não informado");
        outro.alterarDados("João Pedro Silva", "1933445566");
        assert outro.getNome().equals("João Pedro Silva");
        assert outro.getCelularFormatado().equals("(19) 3344-5566");

        // 4. CPF inválido no construtor deve lançar erro
        boolean falhou = false;
        try {
            new DADOSPESSOAIS("Teste", "00000000000", "19999999999");
        } catch (IllegalArgumentException e) {
            falhou = true;
        }
        assert falhou : "Construtor deve rejeitar CPF inválido";

        System.out.println("[OK] Teste 5 — DADOSPESSOAIS (validação de CPF, celular, sobrecargas, toString)");
    }
}
