package model;

/**
 * Enumeração dos tipos de intervenção de manejo agrícola suportados pelo sistema.
 *
 * Requisitos atendidos:
 * - RF6.1 / CU09: IRRIGACAO, ADUBACAO e DEFENSIVO_AGRICOLA.
 */
public enum TipoManejo {

    IRRIGACAO("Irrigação"),
    ADUBACAO("Adubação"),
    DEFENSIVO_AGRICOLA("Defensivo Agrícola");

    private final String rotulo;

    TipoManejo(String rotulo) {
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
