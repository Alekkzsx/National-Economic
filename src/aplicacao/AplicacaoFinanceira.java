package aplicacao;

import java.time.LocalDate;
import java.util.Locale;

/**
 * Representa UMA APLICAÇÃO FINANCEIRA (ex.: CDB, Tesouro, Poupança).
 *
 * O que esta classe faz:
 *   - Guarda os 19 dados principais da aplicação (valores, taxas, prazos, impostos e contadores).
 *   - Mantém taxa mensal e taxa diária sempre sincronizadas (mês comercial de 30 dias).
 *   - Calcula rendimento apenas em dias úteis (usando a classe DiaSemana).
 *   - Aplica regras de IOF (0, 1 ou 2) e tabela regressiva de Imposto de Renda (0 ou 1).
 *   - Controla vencimento, carência mínima para resgate, depósitos e resgates.
 *
 * Exemplo de uso:
 *   AplicacaoFinanceira cdb = new AplicacaoFinanceira("CDB Diário", "APP-01", 1000.00, 1.0);
 *   cdb.atualizarSaldo(); // avança 1 dia útil e calcula rendimento + impostos
 *
 * Observação: as taxas são em PERCENTUAL direto (ex.: 1.0 = 1% ao mês).
 * Classe passível de herança (não é final).
 */
public class AplicacaoFinanceira {

    // =========================================================================
    // 1. CONSTANTES (nomes claros para não decorar números mágicos)
    // =========================================================================

    // Tipo de rendimento (0 a 5): de quantos em quantos dias os juros viram saldo
    public static final int RENDIMENTO_DIARIO     = 0; // a cada 1 dia
    public static final int RENDIMENTO_MENSAL     = 1; // a cada 30 dias
    public static final int RENDIMENTO_TRIMESTRAL = 2; // a cada 90 dias
    public static final int RENDIMENTO_SEMESTRAL  = 3; // a cada 180 dias
    public static final int RENDIMENTO_ANUAL      = 4; // a cada 365 dias
    public static final int RENDIMENTO_NO_PRAZO   = 5; // só no vencimento

    // Tipo de resgate (0 a 4): quando é permitido sacar
    public static final int RESGATE_DIARIO     = 0; // qualquer dia
    public static final int RESGATE_MENSAL     = 1; // múltiplos de 30 dias
    public static final int RESGATE_TRIMESTRAL = 2; // múltiplos de 90 dias
    public static final int RESGATE_SEMESTRAL  = 3; // múltiplos de 180 dias
    public static final int RESGATE_ANUAL      = 4; // múltiplos de 365 dias

    // Regra de IOF (0 a 2)
    public static final int IOF_ISENTO      = 0; // 0% (não cobra IOF)
    public static final int IOF_ATE_30_DIAS = 1; // 3.5% até 29 dias; 0% a partir do dia 30
    public static final int IOF_SEMPRE      = 2; // 3.5% sempre

    // Regra de Imposto de Renda (0 ou 1)
    public static final int IR_ISENTO            = 0; // 0% (isento de IR)
    public static final int IR_TABELA_REGRESSIVA = 1; // 22.5% -> 20% -> 17.5% -> 15%

    // =========================================================================
    // 2. ATRIBUTOS (dados principais da aplicação + controles internos)
    // =========================================================================

    private String nomeAplicacao = "Aplicação Padrão"; // 1. Nome da aplicação
    private String numeroAplicacao = "0";              // 2. Número único da aplicação
    private double valorAplicado = 0.0;                // 3. Valor aplicado inicial (R$)
    private double rendimentoAtualBruto = 0.0;         // 4. Rendimento bruto acumulado (R$)
    private double rendimentoAtualLiquido = 0.0;       // 5. Rendimento líquido após impostos (R$)
    private double valorResgate = 0.0;                 // 6. Total já resgatado pelo cliente (R$)
    private double valorAtualBruto = 0.0;              // 7. Valor bruto atual (R$)
    private double valorAtualLiquido = 0.0;            // 8. Valor líquido atual (R$)
    private double taxaMensal = 0.0;                   // 9. Taxa mensal (%)
    private double taxaDiaria = 0.0;                   // 10. Taxa diária (%) = taxaMensal / 30
    private int tipoRendimento = RENDIMENTO_DIARIO;    // 11. Tipo de rendimento (0 a 5)
    private int tempoFinalVencimento = 0;              // 12. Dias até o vencimento (0 = sem fim)
    private int tempoMinimoPermanencia = 0;            // 13. Carência mínima para resgate (dias)
    private int tipoResgate = RESGATE_DIARIO;          // 14. Tipo de resgate (0 a 4)
    private int iof = IOF_ATE_30_DIAS;                 // 15. Regra de IOF (0 a 2)
    private int tipoImposto = IR_TABELA_REGRESSIVA;    // 16. Regra de IR (0 ou 1)
    private int diasCorridos = 0;                      // 17. Dias corridos desde o dia zero
    private int diasEfetivos = 0;                      // 18. Dias úteis efetivos de cálculo
    private double impostoAtualDevido = 0.0;           // 19. Imposto devido atual: IOF + IR (R$)

    // Controles internos (para juros compostos e controle de datas)
    private double saldoBase = 0.0;                    // Capital sobre o qual os juros rendem
    private double rendimentoPendente = 0.0;           // Juros esperando fechar o ciclo
    private int diasNoCiclo = 0;                       // Dias passados desde o último crédito
    private LocalDate dataCadastro = LocalDate.now();  // Dia zero (não rende no dia do cadastro)
    private LocalDate dataUltimaAtualizacao = null;    // Evita calcular o mesmo dia 2 vezes

    // =========================================================================
    // 3. CONSTRUTORES
    // =========================================================================

    /** Construtor vazio (facilita herança e reconstrução ao ler arquivo). */
    public AplicacaoFinanceira() {
    }

    /** Construtor simples com opções padrão (rendimento/resgate diário, IOF 30d, IR regressivo). */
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

    // Valida tudo e configura o estado inicial no dia zero (sem chamar métodos sobrescrevíveis)
    private void inicializar(String nome, String numero, double valor, double taxaMensal,
                             int tipoRendimento, int vencimento, int permanencia,
                             int tipoResgate, int iof, int tipoImposto, LocalDate data) {
        // Passo 1: valida os dados recebidos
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
            throw new IllegalArgumentException("A permanência mínima não pode ser maior que o vencimento.");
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

        // Passo 2: grava os atributos principais no dia zero (ainda sem rendimento nem imposto)
        this.nomeAplicacao = nome.trim();
        this.numeroAplicacao = numero.trim();
        this.valorAplicado = valorInicial;
        this.saldoBase = valorInicial;
        this.valorAtualBruto = valorInicial;
        this.valorAtualLiquido = valorInicial;
        this.taxaMensal = taxaMensal;
        this.taxaDiaria = taxaMensal / 30.0; // sincronização automática para 30 dias
        this.tipoRendimento = tipoRendimento;
        this.tempoFinalVencimento = vencimento;
        this.tempoMinimoPermanencia = permanencia;
        this.tipoResgate = tipoResgate;
        this.iof = iof;
        this.tipoImposto = tipoImposto;
        this.dataCadastro = data;
        this.dataUltimaAtualizacao = null;

        // Passo 3: zera os contadores e acumuladores
        this.diasCorridos = 0;
        this.diasEfetivos = 0;
        this.diasNoCiclo = 0;
        this.rendimentoAtualBruto = 0.0;
        this.rendimentoAtualLiquido = 0.0;
        this.rendimentoPendente = 0.0;
        this.valorResgate = 0.0;
        this.impostoAtualDevido = 0.0;
    }

    /** Arredonda qualquer valor em reais para 2 casas decimais (centavos). */
    public static double arredondar(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    // =========================================================================
    // 4. REGRAS PRINCIPAIS (cadastro, dias, rendimento, impostos, depósito/resgate)
    // =========================================================================

    /** Cadastra a aplicação usando as regras padrão (polimorfismo por sobrecarga). */
    public void setCadastro(String nome, String numero, double valor, double taxaMensal) {
        inicializar(nome, numero, valor, taxaMensal,
                RENDIMENTO_DIARIO, 0, 0, RESGATE_DIARIO, IOF_ATE_30_DIAS, IR_TABELA_REGRESSIVA,
                this.dataCadastro);
    }

    /** Cadastra a aplicação informando todas as regras (polimorfismo por sobrecarga). */
    public void setCadastro(String nome, String numero, double valor, double taxaMensal,
                            int tipoRendimento, int vencimento, int permanencia,
                            int tipoResgate, int iof, int tipoImposto) {
        inicializar(nome, numero, valor, taxaMensal,
                tipoRendimento, vencimento, permanencia, tipoResgate, iof, tipoImposto,
                this.dataCadastro);
    }

    /** Soma 1 dia no contador de dias corridos (desde o dia do cadastro). */
    public void incrementarDia() {
        this.diasCorridos++;
        this.diasNoCiclo++;
    }

    /** Soma 1 dia no contador de dias efetivos (dias úteis de cálculo). */
    public void incrementarDiaAplicacao() {
        this.diasEfetivos++;
    }

    /** Alias com acento para incrementarDiaAplicacao(). */
    public void incrementarDiaAplicação() {
        incrementarDiaAplicacao();
    }

    /** Processa 1 dia útil completo (calcula juros e recalcula impostos). */
    public void atualizarSaldo() {
        atualizarSaldo(true);
    }

    /**
     * Processa 1 dia civil completo:
     *   Passo 1: avança os dias corridos (incrementarDia)
     *   Passo 2: se for dia útil e estiver dentro do vencimento, calcula o rendimento do dia
     *   Passo 3: se fechou o ciclo do tipoRendimento, incorpora os juros ao saldoBase
     *   Passo 4: recalcula IOF, IR, rendimento líquido e saldos atualizados
     */
    public void atualizarSaldo(boolean ehDiaUtil) {
        // Passo 1: sempre conta mais 1 dia corrido
        incrementarDia();

        // Passo 2: só rende em dia útil e enquanto não passou do vencimento
        if (ehDiaUtil) {
            incrementarDiaAplicacao();
            boolean dentroDoPrazo = (tempoFinalVencimento == 0) || (diasCorridos <= tempoFinalVencimento);
            if (dentroDoPrazo && saldoBase > 0 && taxaDiaria > 0) {
                double jurosDoDia = arredondar(saldoBase * (taxaDiaria / 100.0));
                rendimentoPendente = arredondar(rendimentoPendente + jurosDoDia);
                rendimentoAtualBruto = arredondar(rendimentoAtualBruto + jurosDoDia);
            }
        }

        // Passo 3: se completou o ciclo (diário, mensal, etc.), soma os juros pendentes ao saldo
        if (fechouCicloRendimento()) {
            creditarJurosPendentes();
            diasNoCiclo = 0;
        }

        // Passo 4: atualiza impostos e valores bruto e líquido
        recalcularPosicao();
    }

    /**
     * Avança dia por dia até dataAlvo usando DiaSemana.
     * Se a aplicação já foi atualizada até dataAlvo, não recalcula duas vezes.
     */
    public void atualizarSaldo(LocalDate dataAlvo) {
        if (dataAlvo == null || dataAlvo.isBefore(dataCadastro)) {
            throw new IllegalArgumentException("Data de atualização inválida (anterior ao cadastro).");
        }
        if (dataUltimaAtualizacao != null && !dataAlvo.isAfter(dataUltimaAtualizacao)) {
            return; // já estava atualizada até esta data
        }

        // Passo 1: descobre qual é o primeiro dia que ainda falta calcular
        LocalDate diaAtual;
        if (dataUltimaAtualizacao == null) {
            diaAtual = dataCadastro.plusDays(1); // dia do cadastro é o dia zero
        } else {
            diaAtual = dataUltimaAtualizacao.plusDays(1);
        }

        // Passo 2: percorre cada dia até dataAlvo, rendendo apenas de segunda a sexta
        while (!diaAtual.isAfter(dataAlvo)) {
            boolean diaUtil = DiaSemana.ehDiaUtil(diaAtual);
            atualizarSaldo(diaUtil);
            diaAtual = diaAtual.plusDays(1);
        }

        // Passo 3: guarda a última data já processada
        this.dataUltimaAtualizacao = dataAlvo;
    }

    // Verifica se completou o número de dias do ciclo escolhido em tipoRendimento
    private boolean fechouCicloRendimento() {
        switch (tipoRendimento) {
            case RENDIMENTO_DIARIO:     return diasNoCiclo >= 1;
            case RENDIMENTO_MENSAL:     return diasNoCiclo >= 30;
            case RENDIMENTO_TRIMESTRAL: return diasNoCiclo >= 90;
            case RENDIMENTO_SEMESTRAL:  return diasNoCiclo >= 180;
            case RENDIMENTO_ANUAL:      return diasNoCiclo >= 365;
            case RENDIMENTO_NO_PRAZO:   return tempoFinalVencimento > 0 && diasCorridos >= tempoFinalVencimento;
            default:                    return false;
        }
    }

    // Move os juros pendentes para dentro do saldoBase (juros compostos)
    private void creditarJurosPendentes() {
        if (rendimentoPendente > 0) {
            saldoBase = arredondar(saldoBase + rendimentoPendente);
            rendimentoPendente = 0.0;
        }
    }

    /** Calcula o IOF devido em reais conforme a regra (0=isento, 1=até 30 dias, 2=sempre). */
    public double calcularValorIOF() {
        if (rendimentoAtualBruto <= 0 || iof == IOF_ISENTO) {
            return 0.0;
        }
        if (iof == IOF_ATE_30_DIAS && diasCorridos >= 30) {
            return 0.0; // ficou isento ao completar 30 dias corridos
        }
        return arredondar(rendimentoAtualBruto * 0.035); // 3,5%
    }

    /** Calcula o Imposto de Renda em reais usando a tabela regressiva sobre (rendimento - IOF). */
    public double calcularValorIR(double valorIOF) {
        if (rendimentoAtualBruto <= 0 || tipoImposto == IR_ISENTO) {
            return 0.0;
        }

        double baseCalculo = Math.max(0.0, rendimentoAtualBruto - valorIOF);
        double aliquota;
        if (diasCorridos <= 180) {
            aliquota = 0.225; // 0 a 180 dias: 22,5%
        } else if (diasCorridos <= 360) {
            aliquota = 0.200; // 181 a 360 dias: 20,0%
        } else if (diasCorridos <= 720) {
            aliquota = 0.175; // 361 a 720 dias: 17,5%
        } else {
            aliquota = 0.150; // acima de 720 dias: 15,0%
        }

        return arredondar(baseCalculo * aliquota);
    }

    /** Recalcula impostos (IOF + IR), rendimento líquido e valores bruto/líquido atuais. */
    public void recalcularPosicao() {
        double valorIOF = calcularValorIOF();
        double valorIR = calcularValorIR(valorIOF);
        this.impostoAtualDevido = arredondar(valorIOF + valorIR);
        this.rendimentoAtualLiquido = arredondar(Math.max(0.0, rendimentoAtualBruto - impostoAtualDevido));
        this.valorAtualBruto = arredondar(saldoBase + rendimentoPendente);
        this.valorAtualLiquido = arredondar(Math.max(0.0, valorAtualBruto - impostoAtualDevido));
    }

    /** Registra um novo depósito na aplicação. */
    public void registrarDeposito(double valor) {
        double deposito = arredondar(valor);
        if (deposito <= 0) {
            throw new IllegalArgumentException("O depósito deve ser maior que zero.");
        }
        this.saldoBase = arredondar(this.saldoBase + deposito);
        recalcularPosicao();
    }

    /** Verifica se o cliente já pode fazer resgate hoje (carência mínima e tipo de resgate). */
    public boolean podeResgatar() {
        if (diasCorridos < tempoMinimoPermanencia) {
            return false; // ainda está dentro da carência mínima
        }
        if (tempoFinalVencimento > 0 && diasCorridos >= tempoFinalVencimento) {
            return true; // aplicação vencida sempre pode ser resgatada
        }

        int intervalo = 1;
        switch (tipoResgate) {
            case RESGATE_MENSAL:     intervalo = 30;  break;
            case RESGATE_TRIMESTRAL: intervalo = 90;  break;
            case RESGATE_SEMESTRAL:  intervalo = 180; break;
            case RESGATE_ANUAL:      intervalo = 365; break;
            default:                 intervalo = 1;   break;
        }
        return intervalo == 1 || (diasCorridos % intervalo == 0);
    }

    /** Registra um resgate parcial ou total respeitando carência e saldo líquido disponível. */
    public void registrarResgate(double valor) {
        double resgate = arredondar(valor);
        if (resgate <= 0) {
            throw new IllegalArgumentException("O resgate deve ser maior que zero.");
        }
        if (!podeResgatar()) {
            throw new IllegalStateException("Resgate bloqueado pela carência mínima ou regra de resgate.");
        }
        if (resgate > valorAtualLiquido) {
            throw new IllegalArgumentException(
                    String.format("Saldo líquido insuficiente (disponível: R$ %.2f).", valorAtualLiquido));
        }

        creditarJurosPendentes();
        if (resgate == valorAtualLiquido) {
            this.saldoBase = 0.0; // resgate total
        } else {
            this.saldoBase = arredondar(Math.max(0.0, this.saldoBase - resgate));
        }
        this.valorResgate = arredondar(this.valorResgate + resgate);
        recalcularPosicao();
    }

    // =========================================================================
    // 5. SALVAR E LER ARQUIVO (formato texto simples separado por ;)
    // =========================================================================

    /** Converte todos os atributos desta aplicação em 1 linha de texto. */
    public String toLinhaArquivo() {
        String nomeLimpo = nomeAplicacao.replace(";", ",").replace("\n", " ");
        String numeroLimpo = numeroAplicacao.replace(";", ",").replace("\n", " ");
        String ultimaData = (dataUltimaAtualizacao == null) ? "NULA" : dataUltimaAtualizacao.toString();

        return String.format(Locale.US,
                "APLICACAO;%s;%s;%.2f;%.2f;%.2f;%.2f;%.2f;%.2f;%.10f;%.10f;%d;%d;%d;%d;%d;%d;%d;%d;%.2f;%.2f;%.2f;%d;%s;%s",
                nomeLimpo, numeroLimpo, valorAplicado, rendimentoAtualBruto, rendimentoAtualLiquido,
                valorResgate, valorAtualBruto, valorAtualLiquido, taxaMensal, taxaDiaria,
                tipoRendimento, tempoFinalVencimento, tempoMinimoPermanencia, tipoResgate,
                iof, tipoImposto, diasCorridos, diasEfetivos, impostoAtualDevido,
                saldoBase, rendimentoPendente, diasNoCiclo, dataCadastro.toString(), ultimaData);
    }

    /** Reconstrói uma AplicacaoFinanceira completa a partir de 1 linha lida do arquivo. */
    public static AplicacaoFinanceira fromLinhaArquivo(String linha) {
        String[] p = linha.split(";", -1);
        if (p.length < 25 || !"APLICACAO".equals(p[0])) {
            throw new IllegalArgumentException("Linha de aplicação inválida no arquivo: " + linha);
        }

        AplicacaoFinanceira app = new AplicacaoFinanceira();
        app.nomeAplicacao = p[1];
        app.numeroAplicacao = p[2];
        app.valorAplicado = Double.parseDouble(p[3]);
        app.rendimentoAtualBruto = Double.parseDouble(p[4]);
        app.rendimentoAtualLiquido = Double.parseDouble(p[5]);
        app.valorResgate = Double.parseDouble(p[6]);
        app.valorAtualBruto = Double.parseDouble(p[7]);
        app.valorAtualLiquido = Double.parseDouble(p[8]);
        app.taxaMensal = Double.parseDouble(p[9]);
        app.taxaDiaria = Double.parseDouble(p[10]);
        app.tipoRendimento = Integer.parseInt(p[11]);
        app.tempoFinalVencimento = Integer.parseInt(p[12]);
        app.tempoMinimoPermanencia = Integer.parseInt(p[13]);
        app.tipoResgate = Integer.parseInt(p[14]);
        app.iof = Integer.parseInt(p[15]);
        app.tipoImposto = Integer.parseInt(p[16]);
        app.diasCorridos = Integer.parseInt(p[17]);
        app.diasEfetivos = Integer.parseInt(p[18]);
        app.impostoAtualDevido = Double.parseDouble(p[19]);
        app.saldoBase = Double.parseDouble(p[20]);
        app.rendimentoPendente = Double.parseDouble(p[21]);
        app.diasNoCiclo = Integer.parseInt(p[22]);
        app.dataCadastro = LocalDate.parse(p[23]);
        app.dataUltimaAtualizacao = "NULA".equals(p[24]) ? null : LocalDate.parse(p[24]);
        return app;
    }

    // =========================================================================
    // 6. GETTERS E SETTERS (para todos os 19 atributos + controles)
    // =========================================================================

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
    public void setValorAplicado(double valor) {
        if (valor <= 0) throw new IllegalArgumentException("Valor aplicado deve ser positivo.");
        this.valorAplicado = arredondar(valor);
    }

    public double getRendimentoAtualBruto() { return rendimentoAtualBruto; }
    public void setRendimentoAtualBruto(double valor) { this.rendimentoAtualBruto = arredondar(Math.max(0.0, valor)); }

    public double getRendimentoAtualLiquido() { return rendimentoAtualLiquido; }
    public void setRendimentoAtualLiquido(double valor) { this.rendimentoAtualLiquido = arredondar(Math.max(0.0, valor)); }

    public double getValorResgate() { return valorResgate; }
    public void setValorResgate(double valor) { this.valorResgate = arredondar(Math.max(0.0, valor)); }

    public double getValorAtualBruto() { return valorAtualBruto; }
    public void setValorAtualBruto(double valor) { this.valorAtualBruto = arredondar(Math.max(0.0, valor)); }

    public double getValorAtualLiquido() { return valorAtualLiquido; }
    public void setValorAtualLiquido(double valor) { this.valorAtualLiquido = arredondar(Math.max(0.0, valor)); }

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
    public void setImpostoAtualDevido(double valor) { this.impostoAtualDevido = arredondar(Math.max(0.0, valor)); }

    public double getSaldoBase() { return saldoBase; }
    public void setSaldoBase(double valor) {
        this.saldoBase = arredondar(Math.max(0.0, valor));
        recalcularPosicao();
    }

    public LocalDate getDataCadastro() { return dataCadastro; }
    public void setDataCadastro(LocalDate data) {
        if (data == null) throw new IllegalArgumentException("Data de cadastro obrigatória.");
        this.dataCadastro = data;
    }

    public LocalDate getDataUltimaAtualizacao() { return dataUltimaAtualizacao; }
    public void setDataUltimaAtualizacao(LocalDate data) { this.dataUltimaAtualizacao = data; }

    // =========================================================================
    // 7. TEXTO DE EXIBIÇÃO (sobreposição do método toString)
    // =========================================================================

    @Override
    public String toString() {
        return String.format(
                "[%s] %s | Aplicado: R$ %.2f | Bruto: R$ %.2f | Imposto: R$ %.2f | Líquido: R$ %.2f | Taxa: %.2f%%/mês | Dias: %d (%d úteis)",
                numeroAplicacao, nomeAplicacao, valorAplicado, valorAtualBruto,
                impostoAtualDevido, valorAtualLiquido, taxaMensal, diasCorridos, diasEfetivos);
    }
}
