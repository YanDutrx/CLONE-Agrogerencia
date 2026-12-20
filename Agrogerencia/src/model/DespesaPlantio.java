package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Classe de domínio que representa uma despesa operacional vinculada a um {@link Plantio}.
 *
 * Requisitos atendidos:
 * - RF7.1 / RF7.2 / RN-08 / CU12: Data, categoria, descrição e valor monetário em R$ (BigDecimal > 0).
 */
public class DespesaPlantio {

    private String codigo;
    private final String codigoPlantio;
    private final LocalDate dataDespesa;
    private final CategoriaDespesa categoria;
    private final String descricao;
    private final BigDecimal valorReais;

    public DespesaPlantio(
            String codigoPlantio,
            LocalDate dataDespesa,
            CategoriaDespesa categoria,
            String descricao,
            BigDecimal valorReais) {

        this.codigoPlantio = codigoPlantio != null ? codigoPlantio.trim().toUpperCase() : "";
        this.dataDespesa = dataDespesa;
        this.categoria = categoria;
        this.descricao = descricao != null ? descricao.trim() : "";
        this.valorReais = valorReais.setScale(2, RoundingMode.HALF_UP);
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

    public LocalDate getDataDespesa() {
        return dataDespesa;
    }

    public CategoriaDespesa getCategoria() {
        return categoria;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getValorReais() {
        return valorReais;
    }
}
