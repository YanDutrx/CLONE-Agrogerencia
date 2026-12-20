package model;

/**
 * Classificação de urgência das atividades no Quadro de Avisos e Prazos e no Dashboard.
 *
 * Critério definido para CU08 e CU15:
 * - {@code dias < 0}: {@link #ATRASADO}
 * - {@code 0 <= dias <= 3}: {@link #URGENTE}
 * - {@code 4 <= dias <= 7}: {@link #IMINENTE}
 * - {@code dias > 7}: {@link #NO_PRAZO}
 */
public enum NivelUrgenciaAviso {

    ATRASADO("Atrasado"),
    URGENTE("Urgente"),
    IMINENTE("Iminente"),
    NO_PRAZO("No Prazo");

    private final String rotulo;

    NivelUrgenciaAviso(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }

    /**
     * Classifica os dias restantes conforme regra de urgência acordada.
     */
    public static NivelUrgenciaAviso classificar(long diasRestantes) {
        if (diasRestantes < 0) {
            return ATRASADO;
        }
        if (diasRestantes <= 3) {
            return URGENTE;
        }
        if (diasRestantes <= 7) {
            return IMINENTE;
        }
        return NO_PRAZO;
    }

    /**
     * Indica se a atividade exige atenção no painel (atrasada, urgente ou iminente — {@code dias <= 7}).
     */
    public boolean requerAtencao() {
        return this != NO_PRAZO;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
