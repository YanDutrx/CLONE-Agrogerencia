package model;

/**
 * Enumeração das categorias de despesas de plantio admitidas pelo sistema.
 *
 * Requisitos atendidos:
 * - RF7.1 / CU12: Insumos, Adubos, Químicos e Manutenção.
 */
public enum CategoriaDespesa {

    INSUMOS("Insumos"),
    ADUBOS("Adubos"),
    QUIMICOS("Químicos"),
    MANUTENCAO("Manutenção");

    private final String rotulo;

    CategoriaDespesa(String rotulo) {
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
