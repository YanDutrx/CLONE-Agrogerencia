package model;

/**
 * Enumeração das unidades de medida agrária admitidas para área territorial.
 *
 * Requisitos atendidos:
 * - RF2.2 / F-01: Área territorial informada em Hectares (ha) ou Alqueires Paulistas (alq),
 *   convertendo internamente para hectares (1 alq = 2,42 ha).
 */
public enum UnidadeMedidaArea {

    HECTARE("ha", "Hectares (ha)"),
    ALQUEIRE_PAULISTA("alq", "Alqueires Paulistas (alq)");

    private final String sigla;
    private final String rotulo;

    UnidadeMedidaArea(String sigla, String rotulo) {
        this.sigla = sigla;
        this.rotulo = rotulo;
    }

    public String getSigla() {
        return sigla;
    }

    public String getRotulo() {
        return rotulo;
    }

    @Override
    public String toString() {
        return rotulo;
    }

    /**
     * Converte uma string (sigla, nome do enum ou rótulo) para {@link UnidadeMedidaArea},
     * sem diferenciar maiúsculas de minúsculas.
     *
     * @param valor Texto da unidade informada
     * @return Instância correspondente ou {@code null} se for inválida
     */
    public static UnidadeMedidaArea deSigla(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }
        String normalizado = valor.trim();
        for (UnidadeMedidaArea unidade : values()) {
            if (unidade.sigla.equalsIgnoreCase(normalizado)
                    || unidade.name().equalsIgnoreCase(normalizado)
                    || unidade.rotulo.equalsIgnoreCase(normalizado)) {
                return unidade;
            }
        }
        return null;
    }
}
