package model;

/**
 * Enumeração dos estados operacionais do ciclo de vida de um {@link Talhao}.
 *
 * Requisitos atendidos:
 * - RF2.7 / RN-13: Máquina de estados do talhão (DISPONÍVEL, PLANTIO ATIVO, EM DESCANSO).
 * - RF2.8 / RN-09: Estado INATIVO para desativação lógica preservando vínculos históricos.
 */
public enum EstadoTalhao {

    DISPONIVEL("Disponível"),
    PLANTIO_ATIVO("Plantio Ativo"),
    EM_DESCANSO("Em Descanso"),
    INATIVO("Inativo");

    private final String rotulo;

    EstadoTalhao(String rotulo) {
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
