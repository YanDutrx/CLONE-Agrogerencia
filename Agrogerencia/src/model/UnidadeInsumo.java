package model;

/**
 * Enumeração das unidades de medida de insumos aplicados no manejo agrícola.
 *
 * Requisitos atendidos:
 * - RF6.1 / CU09: Litros, mL e Kg.
 */
public enum UnidadeInsumo {

    LITROS("Litros"),
    ML("mL"),
    KG("Kg");

    private final String rotulo;

    UnidadeInsumo(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
