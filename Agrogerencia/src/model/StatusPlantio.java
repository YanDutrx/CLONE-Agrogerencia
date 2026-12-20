package model;

/**
 * Enumeração dos estados do ciclo de vida de um {@link Plantio}.
 *
 * Requisitos atendidos:
 * - RF4.5 / CU06: Plantio criado com status {@code EM_ANDAMENTO}.
 * - RF7.7 / CU13: Plantio encerrado por colheita com status {@code COLHIDO}.
 * - RF6.6 / CU11: Plantio encerrado antecipadamente por perda total com status {@code ENCERRADO_SINISTRO}.
 */
public enum StatusPlantio {

    EM_ANDAMENTO("Em Andamento"),
    COLHIDO("Colhido"),
    ENCERRADO_SINISTRO("Encerrado por Sinistro");

    private final String rotulo;

    StatusPlantio(String rotulo) {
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
