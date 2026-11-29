package testes;

import modelo.DADOSPESSOAIS;

/** Testes do Item 5 — DADOSPESSOAIS (CPF válido/inválido, celular, polimorfismo e toString). */
public class TesteItem5_DadosPessoais {

    public static void executar() {
        String cpf = ExecutarTestes.gerarCpfValido(1);

        DADOSPESSOAIS pessoa = new DADOSPESSOAIS();
        pessoa.cadastrarDados("Maria Silva", cpf);
        ExecutarTestes.verificar("Maria Silva".equals(pessoa.getNome()), "Nome cadastrado");
        ExecutarTestes.verificar(cpf.equals(pessoa.getCpf()), "CPF cadastrado");

        pessoa.alterarDados("Maria Oliveira", "(11) 98765-4321");
        ExecutarTestes.verificar("11987654321".equals(pessoa.getCelular()), "Celular salvo limpo");
        ExecutarTestes.verificar("(11) 98765-4321".equals(pessoa.getCelularFormatado()), "Celular formatado");
        ExecutarTestes.verificar(pessoa.toString().contains("Maria Oliveira"), "toString contém nome");

        ExecutarTestes.verificarErro(new ExecutarTestes.Acao() {
            public void executar() { new DADOSPESSOAIS("Teste", "111.111.111-11"); }
        }, "CPF repetido deve ser rejeitado");

        ExecutarTestes.verificarErro(new ExecutarTestes.Acao() {
            public void executar() { new DADOSPESSOAIS("Teste", "123.456.789-00"); }
        }, "CPF com DV errado deve ser rejeitado");
    }
}
