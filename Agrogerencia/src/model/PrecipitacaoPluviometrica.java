package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Classe de domínio que representa um registro diário de precipitação pluviométrica na propriedade.
 *
 * Requisitos atendidos:
 * - RF6.5 / RF5.4 / RN-05 / CU10: Volume de chuva em mm (BigDecimal) e identificação de chuva
 *   significativa (>= 10 mm) para o amortecimento pluviométrico.
 */
public class PrecipitacaoPluviometrica {

    public static final BigDecimal LIMITE_CHUVA_SIGNIFICATIVA_MM = new BigDecimal("10.00");

    private String codigo;
    private final String identificadorPropriedade;
    private final LocalDate dataPrecipitacao;
    private final BigDecimal volumeMm;

    public PrecipitacaoPluviometrica(
            String identificadorPropriedade,
            LocalDate dataPrecipitacao,
            BigDecimal volumeMm) {

        this.identificadorPropriedade = identificadorPropriedade != null ? identificadorPropriedade.trim() : "";
        this.dataPrecipitacao = dataPrecipitacao;
        this.volumeMm = volumeMm.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Indica se a precipitação é significativa (>= 10 mm) conforme RN-05 e F-04.
     */
    public boolean isSignificativa() {
        return this.volumeMm.compareTo(LIMITE_CHUVA_SIGNIFICATIVA_MM) >= 0;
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

    public LocalDate getDataPrecipitacao() {
        return dataPrecipitacao;
    }

    public BigDecimal getVolumeMm() {
        return volumeMm;
    }
}
