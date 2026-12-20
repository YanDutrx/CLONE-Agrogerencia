package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Classe de domínio que representa uma intervenção de manejo agrícola realizada em um {@link Plantio}.
 *
 * Requisitos atendidos:
 * - RF6.1 / RF6.2 / RF6.4 / CU09: Histórico rastreável contendo tipo de ação, data de execução,
 *   insumo utilizado, unidade de medida (Litros, mL, Kg) e quantidade aplicada (BigDecimal > 0).
 * - RN-08: Rigor numérico com BigDecimal e arredondamento HALF_UP.
 */
public class ManejoAgricola {

    private String codigo;
    private final String codigoPlantio;
    private final TipoManejo tipoAcao;
    private final LocalDate dataExecucao;
    private final String insumoUtilizado;
    private final UnidadeInsumo unidadeMedida;
    private final BigDecimal quantidadeAplicada;

    public ManejoAgricola(
            String codigoPlantio,
            TipoManejo tipoAcao,
            LocalDate dataExecucao,
            String insumoUtilizado,
            UnidadeInsumo unidadeMedida,
            BigDecimal quantidadeAplicada) {

        this.codigoPlantio = codigoPlantio != null ? codigoPlantio.trim().toUpperCase() : "";
        this.tipoAcao = tipoAcao;
        this.dataExecucao = dataExecucao;
        this.insumoUtilizado = insumoUtilizado != null ? insumoUtilizado.trim() : "";
        this.unidadeMedida = unidadeMedida;
        this.quantidadeAplicada = quantidadeAplicada.setScale(2, RoundingMode.HALF_UP);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getCodigoPlantio() {
        return codigoPlantio;
    }

    public TipoManejo getTipoAcao() {
        return tipoAcao;
    }

    public LocalDate getDataExecucao() {
        return dataExecucao;
    }

    public String getInsumoUtilizado() {
        return insumoUtilizado;
    }

    public UnidadeInsumo getUnidadeMedida() {
        return unidadeMedida;
    }

    public BigDecimal getQuantidadeAplicada() {
        return quantidadeAplicada;
    }
}
