package modelo;

import java.time.LocalDate;
import java.util.Locale;

/**
 * ITEM 1 — Classe para cadastro e cálculos de uma APLICAÇÃO FINANCEIRA.
 *
 * Guarda todos os 19 atributos pedidos no enunciado, sincroniza automaticamente
 * taxa mensal e taxa diária (mês comercial de 30 dias), calcula rendimentos em
 * dias úteis, aplica IOF e tabela regressiva de Imposto de Renda, e controla
 * vencimento e carência de resgate.
 *
 * Observação importante:
 *   - As taxas ficam em PERCENTUAL direto (ex.: 1.0 = 1% ao mês).
 *   - Classe passível de herança (não é final).
 */
public class AplicacaoFinanceira {

    // Constantes com nomes claros (evitam números mágicos no código) ----------

    // TIPO DE RENDIMENTO (0 a 5)
    public static final int RENDIMENTO_DIARIO = 0;      // capitaliza a cada 1 dia
    public static final int RENDIMENTO_MENSAL = 1;      // capitaliza a cada 30 dias
    public static final int RENDIMENTO_TRIMESTRAL = 2;  // capitaliza a cada 90 dias
    public static final int RENDIMENTO_SEMESTRAL = 3;   // capitaliza a cada 180 dias
    public static final int RENDIMENTO_ANUAL = 4;       // capitaliza a cada 365 dias
    public static final int RENDIMENTO_NO_PRAZO = 5;    // capitaliza só no vencimento

    // TIPO DE RESGATE (0 a 4)
    public static final int RESGATE_DIARIO = 0;         // qualquer dia
    public static final int RESGATE_MENSAL = 1;         // múltiplos de 30 dias
    public static final int RESGATE_TRIMESTRAL = 2;     // múltiplos de 90 dias
    public static final int RESGATE_SEMESTRAL = 3;      // múltiplos de 180 dias
    public static final int RESGATE_ANUAL = 4;          // múltiplos de 365 dias

    // IOF (0 a 2)
    public static final int IOF_ISENTO = 0;             // 0%
    public static final int IOF_ATE_30_DIAS = 1;        // 3.5% até 29 dias; isento a partir de 30 dias
    public static final int IOF_SEMPRE = 2;             // 3.5% sempre

    // IMPOSTO DE RENDA (0 ou 1)
    public static final int IR_ISENTO = 0;              // 0%
    public static final int IR_TABELA_REGRESSIVA = 1;   // 22.5% -> 20% -> 17.5% -> 15%

    // Os 19 atributos obrigatórios do Item 1.1 --------------------------------

    private String nomeAplicacao = "Aplicação Padrão"; // 1. Nome da aplicação
    private String numeroAplicacao = "0";              // 2. Número único da aplicação
    private double valorAplicado = 0.0;                // 3. Valor aplicado inicial (R$)
    private double rendimentoAtualBruto = 0.0;         // 4. Rendimento bruto sem descontar impostos (R$)
    private double rendimentoAtualLiquido = 0.0;       // 5. Rendimento líquido após impostos (R$)
    private double valorResgate = 0.0;                 // 6. Total já resgatado (R$)
    private double valorAtualBruto = 0.0;              // 7. Valor bruto atual (R$)
    private double valorAtualLiquido = 0.0;            // 8. Valor líquido atual (R$)
    private double taxaMensal = 0.0;                   // 9. Taxa mensal (%)
    private double taxaDiaria = 0.0;                   // 10. Taxa diária (%) = taxaMensal / 30
    private int tipoRendimento = RENDIMENTO_DIARIO;    // 11. Tipo de rendimento (0 a 5)
    private int tempoFinalVencimento = 0;              // 12. Vencimento em dias (0 = sem vencimento)
    private int tempoMinimoPermanencia = 0;            // 13. Carência mínima para resgate (dias)
    private int tipoResgate = RESGATE_DIARIO;          // 14. Tipo de resgate (0 a 4)
    private int iof = IOF_ATE_30_DIAS;                 // 15. Regra de IOF (0 a 2)
    private int tipoImposto = IR_TABELA_REGRESSIVA;    // 16. Regra de IR (0 ou 1)
    private int diasCorridos = 0;                      // 17. Dias corridos (incrementarDia)
    private int diasEfetivos = 0;                      // 18. Dias úteis de cálculo (incrementarDiaAplicacao)
    private double impostoAtualDevido = 0.0;           // 19. Total de impostos devidos: IOF + IR (R$)

    // Controles internos simples (capitalização composta e datas) -------------

    private double saldoBase = 0.0;                    // capital sobre o qual os juros incidem
    private double rendimentoPendente = 0.0;           // juros aguardando fechar o ciclo do tipoRendimento
    private int diasNoCiclo = 0;                       // dias corridos desde o último crédito de juros
    private LocalDate dataCadastro = LocalDate.now();  // dia zero (não rende no dia do cadastro)
    private LocalDate dataUltimaAtualizacao = null;    // evita render 2 vezes na mesma data

    // Construtores ------------------------------------------------------------

    /** Construtor vazio (facilita herança e leitura de arquivo). */
    public AplicacaoFinanceira() {
    }

    /** Construtor simples (usa opções padrão: rendimento/resgate diário, IOF 30d, IR regressivo). */
    public AplicacaoFinanceira(String nome, String numero, double valorAplicado, double taxaMensal) {
        inicializar(nome, numero, valorAplicado, taxaMensal,
                RENDIMENTO_DIARIO, 0, 0, RESGATE_DIARIO, IOF_ATE_30_DIAS, IR_TABELA_REGRESSIVA,
                LocalDate.now());
    }

    /** Construtor completo configurando todas as regras e a data de cadastro. */
    public AplicacaoFinanceira(String nome, String numero, double valorAplicado, double taxaMensal,
                               int tipoRendimento, int vencimento, int permanencia,
                               int tipoResgate, int iof, int tipoImposto, LocalDate dataCadastro) {
        inicializar(nome, numero, valorAplicado, taxaMensal,
                tipoRendimento, vencimento, permanencia, tipoResgate, iof, tipoImposto, dataCadastro);
    }

    // Inicializa tudo no dia zero (sem chamar métodos sobrescrevíveis no construtor)
    private void inicializar(String nome, String numero, double valor, double taxaMensal,
                             int tipoRendimento, int vencimento, int permanencia,
                             int tipoResgate, int iof, int tipoImposto, LocalDate data) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome da aplicação é obrigatório.");
        }
        if (numero == null || numero.trim().isEmpty()) {
            throw new IllegalArgumentException("O número da aplicação é obrigatório.");
        }
        double valorInicial = arredondar(valor);
        if (valorInicial <= 0) {
            throw new IllegalArgumentException("O valor aplicado inicial deve ser maior que zero.");
        }
        if (taxaMensal < 0) {
            throw new IllegalArgumentException("A taxa mensal não pode ser negativa.");
        }
        if (tipoRendimento < 0 || tipoRendimento > 5) {
            throw new IllegalArgumentException("Tipo de rendimento deve ser de 0 a 5.");
        }
        if (vencimento < 0 || permanencia < 0) {
            throw new IllegalArgumentException("Vencimento e permanência não podem ser negativos.");
        }
        if (vencimento > 0 && permanencia > vencimento) {
            throw new IllegalArgumentException("Permanência mínima não pode superar o vencimento.");
        }
        if (tipoResgate < 0 || tipoResgate > 4) {
            throw new IllegalArgumentException("Tipo de resgate deve ser de 0 a 4.");
        }
        if (iof < 0 || iof > 2) {
            throw new IllegalArgumentException("IOF deve ser 0, 1 ou 2.");
        }
        if (tipoImposto < 0 || tipoImposto > 1) {
            throw new IllegalArgumentException("Tipo de imposto deve ser 0 ou 1.");
        }
        if (data == null) {
            throw new IllegalArgumentException("A data de cadastro é obrigatória.");
        }

        this.nomeAplicacao = nome.trim();
        this.numeroAplicacao = numero.trim();
        this.valorAplicado = valorInicial;
        this.saldoBase = valorInicial;
        this.valorAtualBruto = valorInicial;
        this.valorAtualLiquido = valorInicial;
        this.taxaMensal = taxaMensal;
        this.taxaDiaria = taxaMensal / 30.0;
        this.tipoRendimento = tipoRendimento;
        this.tempoFinalVencimento = vencimento;
        this.tempoMinimoPermanencia = permanencia;
        this.tipoResgate = tipoResgate;
        this.iof = iof;
        this.tipoImposto = tipoImposto;
        this.dataCadastro = data;
        this.dataUltimaAtualizacao = null;
        this.diasCorridos = 0;
        this.diasEfetivos = 0;
        this.diasNoCiclo = 0;
        this.rendimentoAtualBruto = 0.0;
        this.rendimentoAtualLiquido = 0.0;
        this.rendimentoPendente = 0.0;
        this.valorResgate = 0.0;
        this.impostoAtualDevido = 0.0;
    }

    /** Arredonda um valor em reais para 2 casas decimais (centavos). */
    public static double arredondar(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    // Métodos obrigatórios do Item 1.2 ----------------------------------------

    /** Cadastra os dados básicos usando as opções padrão. */
    public void setCadastro(String nome, String numero, double valor, double taxaMensal) {
        inicializar(nome, numero, valor, taxaMensal,
                RENDIMENTO_DIARIO, 0, 0, RESGATE_DIARIO, IOF_ATE_30_DIAS, IR_TABELA_REGRESSIVA,
                this.dataCadastro);
    }

    /** Cadastra todos os parâmetros da aplicação (polimorfismo por sobrecarga). */
    public void setCadastro(String nome, String numero, double valor, double taxaMensal,
                            int tipoRendimento, int vencimento, int permanencia,
                            int tipoResgate, int iof, int tipoImposto) {
        inicializar(nome, numero, valor, taxaMensal,
                tipoRendimento, vencimento, permanencia, tipoResgate, iof, tipoImposto,
                this.dataCadastro);
    }

    /** Incrementa em 1 o contador de dias corridos (desde o dia zero). */
    public void incrementarDia() {
        this.diasCorridos++;
        this.diasNoCiclo++;
    }

    /** Incrementa em 1 o contador de dias efetivos (dias úteis de cálculo). */
    public void incrementarDiaAplicacao() {
        this.diasEfetivos++;
    }

    /** Alias com acento igual ao texto do enunciado. */
    public void incrementarDiaAplicação() {
        incrementarDiaAplicacao();
    }

    // Cálculo de rendimento, IOF e Imposto de Renda ---------------------------

    /** Processa 1 dia útil completo (avança dias corridos + efetivos e calcula juros). */
    public void atualizarSaldo() {
        atualizarSaldo(true);
    }

    /**
     * Processa 1 dia civil:
     *   Passo 1: sempre avança diasCorridos (incrementarDia)
     *   Passo 2: se for dia útil e estiver dentro do vencimento, calcula o rendimento do dia
     *   Passo 3: se fechou o ciclo do tipoRendimento, soma os juros pendentes ao saldoBase
     *   Passo 4: recalcula IOF, IR, rendimento líquido e valores atuais
     */
    public void atualizarSaldo(boolean ehDiaUtil) {
        incrementarDia();

        if (ehDiaUtil) {
            incrementarDiaAplicacao();
            boolean dentroDoPrazo = (tempoFinalVencimento == 0) || (diasCorridos <= tempoFinalVencimento);
            if (dentroDoPrazo && saldoBase > 0 && taxaDiaria > 0) {
                double jurosDia = arredondar(saldoBase * (taxaDiaria / 100.0));
                rendimentoPendente = arredondar(rendimentoPendente + jurosDia);
                rendimentoAtualBruto = arredondar(rendimentoAtualBruto + jurosDia);
            }
        }

        if (fechouCicloRendimento()) {
            creditarPendentes();
            diasNoCiclo = 0;
        }

        recalcularPosicao();
    }

    /** Avança dia a dia até dataAlvo, usando DiaSemana (Item 3) para render só de seg a sex. */
    public void atualizarSaldo(LocalDate dataAlvo) {
        if (dataAlvo == null || dataAlvo.isBefore(dataCadastro)) {
            throw new IllegalArgumentException("Data de atualização inválida (anterior ao cadastro).");
        }
        // Se já atualizou até essa data, não calcula de novo
        if (dataUltimaAtualizacao != null && !dataAlvo.isAfter(dataUltimaAtualizacao)) {
            return;
        }

        // Dia do cadastro é o dia zero: começamos a contar no dia seguinte
        LocalDate diaAtual = (dataUltimaAtualizacao == null)
                ? dataCadastro.plusDays(1)
                : dataUltimaAtualizacao.plusDays(1);

        while (!diaAtual.isAfter(dataAlvo)) {
            atualizarSaldo(DiaSemana.ehDiaUtil(diaAtual));
            diaAtual = diaAtual.plusDays(1);
        }
        this.dataUltimaAtualizacao = dataAlvo;
    }

    private boolean fechouCicloRendimento() {
        if (tipoRendimento == RENDIMENTO_DIARIO)     return diasNoCiclo >= 1;
        if (tipoRendimento == RENDIMENTO_MENSAL)     return diasNoCiclo >= 30;
        if (tipoRendimento == RENDIMENTO_TRIMESTRAL) return diasNoCiclo >= 90;
        if (tipoRendimento == RENDIMENTO_SEMESTRAL)  return diasNoCiclo >= 180;
        if (tipoRendimento == RENDIMENTO_ANUAL)      return diasNoCiclo >= 365;
        if (tipoRendimento == RENDIMENTO_NO_PRAZO)   return tempoFinalVencimento > 0 && diasCorridos >= tempoFinalVencimento;
        return false;
    }

    private void creditarPendentes() {
        if (rendimentoPendente > 0) {
            saldoBase = arredondar(saldoBase + rendimentoPendente);
            rendimentoPendente = 0.0;
        }
    }

    /** Calcula o IOF (em R$) conforme as 3 opções do enunciado. */
    public double calcularValorIOF() {
        if (rendimentoAtualBruto <= 0 || iof == IOF_ISENTO) {
            return 0.0;
        }
        if (iof == IOF_ATE_30_DIAS && diasCorridos >= 30) {
            return 0.0; // isento após completar 30 dias
        }
        return arredondar(rendimentoAtualBruto * 0.035); // 3.5%
    }

    /** Calcula o IR (em R$) pela tabela regressiva sobre (rendimento bruto - IOF). */
    public double calcularValorIR(double valorIOF) {
        if (rendimentoAtualBruto <= 0 || tipoImposto == IR_ISENTO) {
            return 0.0;
        }
        double baseIR = Math.max(0.0, rendimentoAtualBruto - valorIOF);
        double aliquota;
        if (diasCorridos <= 180)      aliquota = 0.225; // 0 a 180 dias: 22.50%
        else if (diasCorridos <= 360) aliquota = 0.200; // 181 a 360 dias: 20.00%
        else if (diasCorridos <= 720) aliquota = 0.175; // 361 a 720 dias: 17.50%
        else                          aliquota = 0.150; // acima de 720 dias: 15.00%

        return arredondar(baseIR * aliquota);
    }

    /** Recalcula impostos e atualiza os valores bruto e líquido. */
    public void recalcularPosicao() {
        double valorIOF = calcularValorIOF();
        double valorIR = calcularValorIR(valorIOF);
        this.impostoAtualDevido = arredondar(valorIOF + valorIR);
        this.rendimentoAtualLiquido = arredondar(Math.max(0.0, rendimentoAtualBruto - impostoAtualDevido));
        this.valorAtualBruto = arredondar(saldoBase + rendimentoPendente);
        this.valorAtualLiquido = arredondar(Math.max(0.0, valorAtualBruto - impostoAtualDevido));
    }

    // Depósito e Resgate ------------------------------------------------------

    /** Soma um novo depósito ao saldo principal. */
    public void registrarDeposito(double valor) {
        double dep = arredondar(valor);
        if (dep <= 0) {
            throw new IllegalArgumentException("O depósito deve ser maior que zero.");
        }
        this.saldoBase = arredondar(this.saldoBase + dep);
        recalcularPosicao();
    }

    /** Verifica se o resgate é permitido hoje (carência mínima e tipo de resgate). */
    public boolean podeResgatar() {
        if (diasCorridos < tempoMinimoPermanencia) {
            return false;
        }
        if (tempoFinalVencimento > 0 && diasCorridos >= tempoFinalVencimento) {
            return true; // título vencido sempre pode ser resgatado
        }
        int intervalo = 1;
        if (tipoResgate == RESGATE_MENSAL)          intervalo = 30;
        else if (tipoResgate == RESGATE_TRIMESTRAL) intervalo = 90;
        else if (tipoResgate == RESGATE_SEMESTRAL)  intervalo = 180;
        else if (tipoResgate == RESGATE_ANUAL)      intervalo = 365;
        return intervalo == 1 || (diasCorridos % intervalo == 0);
    }

    /** Realiza um resgate parcial ou total respeitando carência e saldo líquido. */
    public void registrarResgate(double valor) {
        double resgate = arredondar(valor);
        if (resgate <= 0) {
            throw new IllegalArgumentException("O resgate deve ser maior que zero.");
        }
        if (!podeResgatar()) {
            throw new IllegalStateException("Resgate bloqueado pela carência ou tipo de resgate.");
        }
        if (resgate > valorAtualLiquido) {
            throw new IllegalArgumentException(String.format("Saldo líquido insuficiente (R$ %.2f).", valorAtualLiquido));
        }

        creditarPendentes();
        if (resgate == valorAtualLiquido) {
            this.saldoBase = 0.0;
        } else {
            this.saldoBase = arredondar(Math.max(0.0, this.saldoBase - resgate));
        }
        this.valorResgate = arredondar(this.valorResgate + resgate);
        recalcularPosicao();
    }

    // Conversão simples para arquivo texto (.txt separado por ;) --------------

    /** Converte todos os atributos desta aplicação para 1 linha de texto. */
    public String toLinhaArquivo() {
        String nomeLimpo = nomeAplicacao.replace(";", ",").replace("\n", " ");
        String numLimpo = numeroAplicacao.replace(";", ",").replace("\n", " ");
        String ult = (dataUltimaAtualizacao == null) ? "NULA" : dataUltimaAtualizacao.toString();

        return String.format(Locale.US,
                "APLICACAO;%s;%s;%.2f;%.2f;%.2f;%.2f;%.2f;%.2f;%.10f;%.10f;%d;%d;%d;%d;%d;%d;%d;%d;%.2f;%.2f;%.2f;%d;%s;%s",
                nomeLimpo, numLimpo, valorAplicado, rendimentoAtualBruto, rendimentoAtualLiquido,
                valorResgate, valorAtualBruto, valorAtualLiquido, taxaMensal, taxaDiaria,
                tipoRendimento, tempoFinalVencimento, tempoMinimoPermanencia, tipoResgate,
                iof, tipoImposto, diasCorridos, diasEfetivos, impostoAtualDevido,
                saldoBase, rendimentoPendente, diasNoCiclo, dataCadastro.toString(), ult);
    }

    /** Reconstrói uma AplicacaoFinanceira completa a partir de uma linha salva no arquivo. */
    public static AplicacaoFinanceira fromLinhaArquivo(String linha) {
        String[] p = linha.split(";", -1);
        if (p.length < 25 || !"APLICACAO".equals(p[0])) {
            throw new IllegalArgumentException("Linha de aplicação inválida: " + linha);
        }
        AplicacaoFinanceira a = new AplicacaoFinanceira();
        a.nomeAplicacao = p[1];
        a.numeroAplicacao = p[2];
        a.valorAplicado = Double.parseDouble(p[3]);
        a.rendimentoAtualBruto = Double.parseDouble(p[4]);
        a.rendimentoAtualLiquido = Double.parseDouble(p[5]);
        a.valorResgate = Double.parseDouble(p[6]);
        a.valorAtualBruto = Double.parseDouble(p[7]);
        a.valorAtualLiquido = Double.parseDouble(p[8]);
        a.taxaMensal = Double.parseDouble(p[9]);
        a.taxaDiaria = Double.parseDouble(p[10]);
        a.tipoRendimento = Integer.parseInt(p[11]);
        a.tempoFinalVencimento = Integer.parseInt(p[12]);
        a.tempoMinimoPermanencia = Integer.parseInt(p[13]);
        a.tipoResgate = Integer.parseInt(p[14]);
        a.iof = Integer.parseInt(p[15]);
        a.tipoImposto = Integer.parseInt(p[16]);
        a.diasCorridos = Integer.parseInt(p[17]);
        a.diasEfetivos = Integer.parseInt(p[18]);
        a.impostoAtualDevido = Double.parseDouble(p[19]);
        a.saldoBase = Double.parseDouble(p[20]);
        a.rendimentoPendente = Double.parseDouble(p[21]);
        a.diasNoCiclo = Integer.parseInt(p[22]);
        a.dataCadastro = LocalDate.parse(p[23]);
        a.dataUltimaAtualizacao = "NULA".equals(p[24]) ? null : LocalDate.parse(p[24]);
        return a;
    }

    // Getters e Setters de TODOS os 19 atributos (+ controles) ----------------

    public String getNomeAplicacao() { return nomeAplicacao; }
    public void setNomeAplicacao(String nome) {
        if (nome == null || nome.trim().isEmpty()) throw new IllegalArgumentException("Nome obrigatório.");
        this.nomeAplicacao = nome.trim();
    }

    public String getNumeroAplicacao() { return numeroAplicacao; }
    public void setNumeroAplicacao(String numero) {
        if (numero == null || numero.trim().isEmpty()) throw new IllegalArgumentException("Número obrigatório.");
        this.numeroAplicacao = numero.trim();
    }

    public double getValorAplicado() { return valorAplicado; }
    public void setValorAplicado(double v) {
        if (v <= 0) throw new IllegalArgumentException("Valor aplicado deve ser positivo.");
        this.valorAplicado = arredondar(v);
    }

    public double getRendimentoAtualBruto() { return rendimentoAtualBruto; }
    public void setRendimentoAtualBruto(double v) { this.rendimentoAtualBruto = arredondar(Math.max(0.0, v)); }

    public double getRendimentoAtualLiquido() { return rendimentoAtualLiquido; }
    public void setRendimentoAtualLiquido(double v) { this.rendimentoAtualLiquido = arredondar(Math.max(0.0, v)); }

    public double getValorResgate() { return valorResgate; }
    public void setValorResgate(double v) { this.valorResgate = arredondar(Math.max(0.0, v)); }

    public double getValorAtualBruto() { return valorAtualBruto; }
    public void setValorAtualBruto(double v) { this.valorAtualBruto = arredondar(Math.max(0.0, v)); }

    public double getValorAtualLiquido() { return valorAtualLiquido; }
    public void setValorAtualLiquido(double v) { this.valorAtualLiquido = arredondar(Math.max(0.0, v)); }

    /** Atualiza taxa mensal (%) e recalcula automaticamente taxa diária para 30 dias. */
    public double getTaxaMensal() { return taxaMensal; }
    public void setTaxaMensal(double taxaMensal) {
        if (taxaMensal < 0) throw new IllegalArgumentException("Taxa mensal não pode ser negativa.");
        this.taxaMensal = taxaMensal;
        this.taxaDiaria = taxaMensal / 30.0;
    }

    /** Atualiza taxa diária (%) e recalcula automaticamente taxa mensal para 30 dias. */
    public double getTaxaDiaria() { return taxaDiaria; }
    public void setTaxaDiaria(double taxaDiaria) {
        if (taxaDiaria < 0) throw new IllegalArgumentException("Taxa diária não pode ser negativa.");
        this.taxaDiaria = taxaDiaria;
        this.taxaMensal = taxaDiaria * 30.0;
    }

    public int getTipoRendimento() { return tipoRendimento; }
    public void setTipoRendimento(int tipo) {
        if (tipo < 0 || tipo > 5) throw new IllegalArgumentException("Tipo de rendimento inválido (0 a 5).");
        this.tipoRendimento = tipo;
    }

    public int getTempoFinalVencimento() { return tempoFinalVencimento; }
    public void setTempoFinalVencimento(int dias) {
        if (dias < 0) throw new IllegalArgumentException("Vencimento não pode ser negativo.");
        this.tempoFinalVencimento = dias;
    }

    public int getTempoMinimoPermanencia() { return tempoMinimoPermanencia; }
    public void setTempoMinimoPermanencia(int dias) {
        if (dias < 0) throw new IllegalArgumentException("Permanência não pode ser negativa.");
        this.tempoMinimoPermanencia = dias;
    }

    public int getTipoResgate() { return tipoResgate; }
    public void setTipoResgate(int tipo) {
        if (tipo < 0 || tipo > 4) throw new IllegalArgumentException("Tipo de resgate inválido (0 a 4).");
        this.tipoResgate = tipo;
    }

    public int getIof() { return iof; }
    public void setIof(int iof) {
        if (iof < 0 || iof > 2) throw new IllegalArgumentException("IOF inválido (0 a 2).");
        this.iof = iof;
        recalcularPosicao();
    }

    public int getTipoImposto() { return tipoImposto; }
    public void setTipoImposto(int tipoImposto) {
        if (tipoImposto < 0 || tipoImposto > 1) throw new IllegalArgumentException("IR inválido (0 ou 1).");
        this.tipoImposto = tipoImposto;
        recalcularPosicao();
    }

    public int getDiasCorridos() { return diasCorridos; }
    public void setDiasCorridos(int dias) {
        if (dias < 0) throw new IllegalArgumentException("Dias corridos não podem ser negativos.");
        this.diasCorridos = dias;
        recalcularPosicao();
    }

    public int getDiasEfetivos() { return diasEfetivos; }
    public void setDiasEfetivos(int dias) {
        if (dias < 0) throw new IllegalArgumentException("Dias efetivos não podem ser negativos.");
        this.diasEfetivos = dias;
    }

    public double getImpostoAtualDevido() { return impostoAtualDevido; }
    public void setImpostoAtualDevido(double v) { this.impostoAtualDevido = arredondar(Math.max(0.0, v)); }

    public double getSaldoBase() { return saldoBase; }
    public void setSaldoBase(double v) { this.saldoBase = arredondar(Math.max(0.0, v)); recalcularPosicao(); }

    public LocalDate getDataCadastro() { return dataCadastro; }
    public void setDataCadastro(LocalDate data) {
        if (data == null) throw new IllegalArgumentException("Data de cadastro obrigatória.");
        this.dataCadastro = data;
    }

    public LocalDate getDataUltimaAtualizacao() { return dataUltimaAtualizacao; }
    public void setDataUltimaAtualizacao(LocalDate data) { this.dataUltimaAtualizacao = data; }

    @Override
    public String toString() {
        return String.format(
                "[%s] %s | Aplicado: R$ %.2f | Bruto: R$ %.2f | Imposto: R$ %.2f | Líquido: R$ %.2f | Taxa: %.2f%%/mês | Dias: %d (%d úteis)",
                numeroAplicacao, nomeAplicacao, valorAplicado, valorAtualBruto,
                impostoAtualDevido, valorAtualLiquido, taxaMensal, diasCorridos, diasEfetivos);
    }
}
