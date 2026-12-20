package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Classe de domínio que representa um Plantio implantado em um {@link Talhao} com uma
 * especificação congelada de {@link CulturaAgricola} (padrão Item Specification — RF3.3).
 *
 * Requisitos atendidos:
 * - RF3.3: Copia os parâmetros agronômicos da cultura no ato da implantação, isolando o plantio
 *   de edições futuras no catálogo.
 * - RF4.1 / RF4.2 / RF4.3 / RF4.5 / RF4.6 / F-03 / RN-02: Implantação, projeção de colheita e calendário inicial.
 * - RF4.4: Ajuste manual da data prevista de colheita.
 * - RF6.6 / CU11: Encerramento antecipado por sinistro (perda total 100%).
 * - RF7.3 / RF7.4 / RF7.6 / RF7.7 / CU13: Fechamento de safra com ciclo real em dias.
 * - RF8.1 / RF8.2 / RF8.3 / F-08 / F-09 / F-10 / RN-08: Produtividade/ha, lucro líquido e margem percentual.
 *
 * Padrões GRASP aplicados:
 * - Information Expert (Especialista na Informação): Detém os parâmetros congelados, datas de manejo
 *   e dados de fechamento, realizando cálculos produtivos e financeiros com BigDecimal.
 * - High Cohesion (Alta Coesão): Responsável exclusivamente pelo ciclo de vida do plantio.
 */
public class Plantio {

    private String codigo;
    private String identificadorPropriedade;
    private String codigoTalhao;
    private String emailProdutor;

    // Cópia congelada da especificação da cultura (RF3.3 - Item Specification)
    private String codigoCultura;
    private String nomeCultura;
    private String variedadeCultura;
    private int cicloMedioDias;
    private int intervaloRegaDias;
    private int intervaloAdubacaoDias;
    private int intervaloDefensivoDias;
    private int periodoCarenciaDefensivoDias;
    private String unidadeMedidaCultura;

    private BigDecimal areaOcupadaHectares;
    private LocalDate dataPlantio;
    private LocalDate dataPrevistaColheita;
    private StatusPlantio status;

    // Datas base para cálculo do Motor de Prazos (RF4.6 / F-04 / F-05 / F-06)
    private LocalDate dataUltimaRega;
    private LocalDate dataUltimaAdubacao;
    private LocalDate dataUltimoDefensivo;
    private LocalDate dataUltimaAplicacaoDefensivoReal;

    // Dados de fechamento/colheita (CU13) e sinistro (CU11)
    private LocalDate dataEfetivaColheita;
    private BigDecimal volumeColhido;
    private BigDecimal receitaBruta;
    private Integer tempoRealCicloDias;
    private LocalDate dataEncerramentoSinistro;
    private BigDecimal percentualPerdaSinistro;

    /**
     * Construtor de implantação de novo plantio (CU06).
     * Congela os parâmetros da cultura, projeta a colheita (F-03) e inicializa o calendário (RF4.6).
     */
    public Plantio(
            String identificadorPropriedade,
            String codigoTalhao,
            String emailProdutor,
            CulturaAgricola cultura,
            BigDecimal areaOcupadaHectares,
            LocalDate dataPlantio) {

        CulturaAgricola spec = cultura.copiarEspecificacao();

        this.identificadorPropriedade = identificadorPropriedade != null ? identificadorPropriedade.trim() : "";
        this.codigoTalhao = codigoTalhao != null ? codigoTalhao.trim().toUpperCase() : "";
        this.emailProdutor = emailProdutor != null ? emailProdutor.trim().toLowerCase() : "";

        this.codigoCultura = spec.getCodigo();
        this.nomeCultura = spec.getNome();
        this.variedadeCultura = spec.getVariedade();
        this.cicloMedioDias = spec.getCicloMedio();
        this.intervaloRegaDias = spec.getIntervaloPadrao();
        this.intervaloAdubacaoDias = spec.getIntervaloAdubacao();
        this.intervaloDefensivoDias = spec.getIntervaloDefensivo();
        this.periodoCarenciaDefensivoDias = spec.getPeriodoCarenciaDefensivo();
        this.unidadeMedidaCultura = spec.getUnidadeMedida();

        this.areaOcupadaHectares = areaOcupadaHectares.setScale(2, RoundingMode.HALF_UP);
        this.dataPlantio = dataPlantio;
        this.dataPrevistaColheita = dataPlantio.plusDays(this.cicloMedioDias);
        this.status = StatusPlantio.EM_ANDAMENTO;

        this.dataUltimaRega = dataPlantio;
        this.dataUltimaAdubacao = dataPlantio;
        this.dataUltimoDefensivo = dataPlantio;
        this.dataUltimaAplicacaoDefensivoReal = null;
    }

    /**
     * Construtor completo utilizado para reconstrução a partir da persistência.
     */
    public Plantio(
            String codigo,
            String identificadorPropriedade,
            String codigoTalhao,
            String emailProdutor,
            String codigoCultura,
            String nomeCultura,
            String variedadeCultura,
            int cicloMedioDias,
            int intervaloRegaDias,
            int intervaloAdubacaoDias,
            int intervaloDefensivoDias,
            int periodoCarenciaDefensivoDias,
            String unidadeMedidaCultura,
            BigDecimal areaOcupadaHectares,
            LocalDate dataPlantio,
            LocalDate dataPrevistaColheita,
            StatusPlantio status,
            LocalDate dataUltimaRega,
            LocalDate dataUltimaAdubacao,
            LocalDate dataUltimoDefensivo,
            LocalDate dataUltimaAplicacaoDefensivoReal,
            LocalDate dataEfetivaColheita,
            BigDecimal volumeColhido,
            BigDecimal receitaBruta,
            Integer tempoRealCicloDias,
            LocalDate dataEncerramentoSinistro,
            BigDecimal percentualPerdaSinistro) {

        this.codigo = codigo;
        this.identificadorPropriedade = identificadorPropriedade;
        this.codigoTalhao = codigoTalhao;
        this.emailProdutor = emailProdutor != null ? emailProdutor.trim().toLowerCase() : "";
        this.codigoCultura = codigoCultura;
        this.nomeCultura = nomeCultura;
        this.variedadeCultura = variedadeCultura;
        this.cicloMedioDias = cicloMedioDias;
        this.intervaloRegaDias = intervaloRegaDias;
        this.intervaloAdubacaoDias = intervaloAdubacaoDias;
        this.intervaloDefensivoDias = intervaloDefensivoDias;
        this.periodoCarenciaDefensivoDias = periodoCarenciaDefensivoDias;
        this.unidadeMedidaCultura = unidadeMedidaCultura;
        this.areaOcupadaHectares = areaOcupadaHectares != null
                ? areaOcupadaHectares.setScale(2, RoundingMode.HALF_UP) : null;
        this.dataPlantio = dataPlantio;
        this.dataPrevistaColheita = dataPrevistaColheita;
        this.status = status != null ? status : StatusPlantio.EM_ANDAMENTO;
        this.dataUltimaRega = dataUltimaRega;
        this.dataUltimaAdubacao = dataUltimaAdubacao;
        this.dataUltimoDefensivo = dataUltimoDefensivo;
        this.dataUltimaAplicacaoDefensivoReal = dataUltimaAplicacaoDefensivoReal;
        this.dataEfetivaColheita = dataEfetivaColheita;
        this.volumeColhido = volumeColhido != null ? volumeColhido.setScale(2, RoundingMode.HALF_UP) : null;
        this.receitaBruta = receitaBruta != null ? receitaBruta.setScale(2, RoundingMode.HALF_UP) : null;
        this.tempoRealCicloDias = tempoRealCicloDias;
        this.dataEncerramentoSinistro = dataEncerramentoSinistro;
        this.percentualPerdaSinistro = percentualPerdaSinistro != null
                ? percentualPerdaSinistro.setScale(2, RoundingMode.HALF_UP) : null;
    }

    /**
     * Ajusta manualmente a data prevista de colheita (CU07 / RF4.4).
     */
    public void ajustarPrevisaoColheita(LocalDate novaDataPrevista) {
        this.dataPrevistaColheita = novaDataPrevista;
    }

    /**
     * Atualiza a data base do último manejo executado de determinado tipo (CU09 / RF6.3).
     */
    public void atualizarDataUltimoManejo(TipoManejo tipo, LocalDate maiorDataHistorico) {
        if (tipo == null) {
            return;
        }
        LocalDate dataBase = maiorDataHistorico != null ? maiorDataHistorico : this.dataPlantio;
        switch (tipo) {
            case IRRIGACAO -> this.dataUltimaRega = dataBase;
            case ADUBACAO -> this.dataUltimaAdubacao = dataBase;
            case DEFENSIVO_AGRICOLA -> {
                this.dataUltimoDefensivo = dataBase;
                this.dataUltimaAplicacaoDefensivoReal = maiorDataHistorico;
            }
        }
    }

    /**
     * Registra o fechamento da safra com colheita e receita bruta (CU13 / RF7.7).
     */
    public void fecharSafra(LocalDate dataColheita, BigDecimal volume, BigDecimal receita) {
        this.dataEfetivaColheita = dataColheita;
        this.volumeColhido = volume.setScale(2, RoundingMode.HALF_UP);
        this.receitaBruta = receita.setScale(2, RoundingMode.HALF_UP);
        this.tempoRealCicloDias = (int) ChronoUnit.DAYS.between(this.dataPlantio, dataColheita);
        this.status = StatusPlantio.COLHIDO;
    }

    /**
     * Registra o encerramento antecipado do plantio por sinistro de perda total (CU11 / RF6.6).
     */
    public void encerrarPorSinistro(LocalDate dataEncerramento, BigDecimal percentualPerda) {
        this.dataEncerramentoSinistro = dataEncerramento;
        this.percentualPerdaSinistro = percentualPerda.setScale(2, RoundingMode.HALF_UP);
        this.status = StatusPlantio.ENCERRADO_SINISTRO;
    }

    /**
     * Calcula a produtividade física por hectare (F-08 / RN-08 / RF8.1).
     * Retorna {@code null} se não houver volume colhido ou área válida (evita divisão por zero).
     */
    public BigDecimal calcularProdutividadePorHectare() {
        if (this.volumeColhido == null
                || this.areaOcupadaHectares == null
                || this.areaOcupadaHectares.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        return this.volumeColhido
                .divide(this.areaOcupadaHectares, 4, RoundingMode.HALF_UP)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calcula o lucro líquido da safra (F-09 / RN-08 / RF8.2).
     */
    public BigDecimal calcularLucroLiquido(BigDecimal custoTotal) {
        if (this.receitaBruta == null) {
            return null;
        }
        BigDecimal custo = custoTotal != null ? custoTotal : BigDecimal.ZERO;
        return this.receitaBruta.setScale(4, RoundingMode.HALF_UP)
                .subtract(custo.setScale(4, RoundingMode.HALF_UP))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calcula a margem de lucro percentual da safra (F-10 / RN-08 / RF8.3).
     * Caso a receita bruta seja zero, fixa em 0,00% evitando divisão por zero.
     */
    public BigDecimal calcularMargemLucroPercentual(BigDecimal custoTotal) {
        if (this.receitaBruta == null) {
            return null;
        }
        if (this.receitaBruta.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal lucro = calcularLucroLiquido(custoTotal);
        return lucro.setScale(4, RoundingMode.HALF_UP)
                .divide(this.receitaBruta.setScale(4, RoundingMode.HALF_UP), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Cria um snapshot completo do estado atual do plantio para rollback atômico (RNF2.1).
     */
    public Plantio copiarEstado() {
        return new Plantio(
                codigo, identificadorPropriedade, codigoTalhao, emailProdutor,
                codigoCultura, nomeCultura, variedadeCultura, cicloMedioDias,
                intervaloRegaDias, intervaloAdubacaoDias, intervaloDefensivoDias,
                periodoCarenciaDefensivoDias, unidadeMedidaCultura, areaOcupadaHectares,
                dataPlantio, dataPrevistaColheita, status,
                dataUltimaRega, dataUltimaAdubacao, dataUltimoDefensivo,
                dataUltimaAplicacaoDefensivoReal, dataEfetivaColheita,
                volumeColhido, receitaBruta, tempoRealCicloDias,
                dataEncerramentoSinistro, percentualPerdaSinistro
        );
    }

    /**
     * Restaura os atributos mutáveis a partir de um snapshot anterior (rollback RNF2.1).
     */
    public void restaurarEstado(Plantio copia) {
        if (copia == null) {
            return;
        }
        this.dataPrevistaColheita = copia.dataPrevistaColheita;
        this.status = copia.status;
        this.dataUltimaRega = copia.dataUltimaRega;
        this.dataUltimaAdubacao = copia.dataUltimaAdubacao;
        this.dataUltimoDefensivo = copia.dataUltimoDefensivo;
        this.dataUltimaAplicacaoDefensivoReal = copia.dataUltimaAplicacaoDefensivoReal;
        this.dataEfetivaColheita = copia.dataEfetivaColheita;
        this.volumeColhido = copia.volumeColhido;
        this.receitaBruta = copia.receitaBruta;
        this.tempoRealCicloDias = copia.tempoRealCicloDias;
        this.dataEncerramentoSinistro = copia.dataEncerramentoSinistro;
        this.percentualPerdaSinistro = copia.percentualPerdaSinistro;
    }

    public String getCulturaVariedadeFormatada() {
        return nomeCultura + " (" + variedadeCultura + ")";
    }

    public String getUnidadeProdutividade() {
        return unidadeMedidaCultura + "/ha";
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getIdentificadorPropriedade() {
        return identificadorPropriedade;
    }

    public String getCodigoTalhao() {
        return codigoTalhao;
    }

    public String getEmailProdutor() {
        return emailProdutor;
    }

    public String getCodigoCultura() {
        return codigoCultura;
    }

    public String getNomeCultura() {
        return nomeCultura;
    }

    public String getVariedadeCultura() {
        return variedadeCultura;
    }

    public int getCicloMedioDias() {
        return cicloMedioDias;
    }

    public int getIntervaloRegaDias() {
        return intervaloRegaDias;
    }

    public int getIntervaloAdubacaoDias() {
        return intervaloAdubacaoDias;
    }

    public int getIntervaloDefensivoDias() {
        return intervaloDefensivoDias;
    }

    public int getPeriodoCarenciaDefensivoDias() {
        return periodoCarenciaDefensivoDias;
    }

    public String getUnidadeMedidaCultura() {
        return unidadeMedidaCultura;
    }

    public BigDecimal getAreaOcupadaHectares() {
        return areaOcupadaHectares;
    }

    public LocalDate getDataPlantio() {
        return dataPlantio;
    }

    public LocalDate getDataPrevistaColheita() {
        return dataPrevistaColheita;
    }

    public StatusPlantio getStatus() {
        return status;
    }

    public LocalDate getDataUltimaRega() {
        return dataUltimaRega;
    }

    public LocalDate getDataUltimaAdubacao() {
        return dataUltimaAdubacao;
    }

    public LocalDate getDataUltimoDefensivo() {
        return dataUltimoDefensivo;
    }

    public LocalDate getDataUltimaAplicacaoDefensivoReal() {
        return dataUltimaAplicacaoDefensivoReal;
    }

    public LocalDate getDataEfetivaColheita() {
        return dataEfetivaColheita;
    }

    public BigDecimal getVolumeColhido() {
        return volumeColhido;
    }

    public BigDecimal getReceitaBruta() {
        return receitaBruta;
    }

    public Integer getTempoRealCicloDias() {
        return tempoRealCicloDias;
    }

    public LocalDate getDataEncerramentoSinistro() {
        return dataEncerramentoSinistro;
    }

    public BigDecimal getPercentualPerdaSinistro() {
        return percentualPerdaSinistro;
    }
}
