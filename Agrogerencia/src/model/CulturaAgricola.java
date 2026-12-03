package model;

/**
 * Classe de domínio que representa uma Cultura Agrícola e seus parâmetros agronômicos de referência.
 *
 * Requisitos atendidos:
 * - RF3.1: Nome da cultura, variedade, ciclo médio de maturação (dias), intervalos padrão de rega,
 *   adubação e defensivo (dias), período de carência do defensivo (dias) e unidade de medida padrão.
 * - RF3.3: Padrão Item Specification — disponibiliza {@link #copiarEspecificacao()} para isolar os
 *   parâmetros agronômicos no momento da implantação de plantios, garantindo que edições afetem
 *   apenas plantios futuros.
 * - RF3.4: Validação de tempos inteiros positivos na faixa de 1 a 9999 dias (1 a 4 dígitos).
 *
 * Padrões GRASP aplicados:
 * - Information Expert (Especialista na Informação): Encapsula os parâmetros agronômicos da cultura
 *   e valida os limites numéricos de dias (1 a 9999).
 * - High Cohesion (Alta Coesão): Responsável exclusivamente pela especificação da cultura agrícola.
 */
public class CulturaAgricola {

    private String codigo;
    private final String nome;
    private final String variedade;
    private int cicloMedio;
    private int intervaloPadrao;
    private int intervaloAdubacao;
    private int intervaloDefensivo;
    private int periodoCarenciaDefensivo;
    private String unidadeMedida;
    private boolean referencia;

    /**
     * Construtor conforme especificado no Diagrama de Colaboração CU05 (1.2.2).
     *
     * @param nome                     Nome da cultura
     * @param variedade                Variedade da cultura
     * @param cicloMedio               Ciclo médio de maturação em dias (1..9999)
     * @param intervaloPadrao          Intervalo padrão de rega em dias (1..9999)
     * @param intervaloAdubacao        Intervalo de adubação em dias (1..9999)
     * @param intervaloDefensivo       Intervalo de aplicação de defensivos em dias (1..9999)
     * @param periodoCarenciaDefensivo Período de carência do defensivo em dias (1..9999)
     * @param unidadeMedida            Unidade de medida padrão da produção (ex: Sacas (60 kg))
     */
    public CulturaAgricola(
            String nome,
            String variedade,
            int cicloMedio,
            int intervaloPadrao,
            int intervaloAdubacao,
            int intervaloDefensivo,
            int periodoCarenciaDefensivo,
            String unidadeMedida) {

        this.nome = nome != null ? nome.trim() : "";
        this.variedade = variedade != null ? variedade.trim() : "";
        this.cicloMedio = cicloMedio;
        this.intervaloPadrao = intervaloPadrao;
        this.intervaloAdubacao = intervaloAdubacao;
        this.intervaloDefensivo = intervaloDefensivo;
        this.periodoCarenciaDefensivo = periodoCarenciaDefensivo;
        this.unidadeMedida = unidadeMedida != null ? unidadeMedida.trim() : "";
        this.referencia = false;
    }

    /**
     * Atualiza os parâmetros agronômicos da cultura (Diagrama de Colaboração CU05 - editarCultura - 1.2.3).
     * Por seguir o padrão Item Specification (RF3.3), novas implantações de plantio deverão copiar
     * a especificação via {@link #copiarEspecificacao()}, mantendo intactos os plantios já em andamento.
     */
    public void atualizarParametros(
            int cicloMedio,
            int intervaloPadrao,
            int intervaloAdubacao,
            int intervaloDefensivo,
            int periodoCarenciaDefensivo,
            String unidadeMedida) {

        this.cicloMedio = cicloMedio;
        this.intervaloPadrao = intervaloPadrao;
        this.intervaloAdubacao = intervaloAdubacao;
        this.intervaloDefensivo = intervaloDefensivo;
        this.periodoCarenciaDefensivo = periodoCarenciaDefensivo;
        this.unidadeMedida = unidadeMedida != null ? unidadeMedida.trim() : "";
    }

    /**
     * Cria uma cópia isolada da especificação da cultura (padrão Item Specification - RF3.3),
     * utilizada tanto para congelar parâmetros em plantios quanto para rollback transacional.
     */
    public CulturaAgricola copiarEspecificacao() {
        CulturaAgricola copia = new CulturaAgricola(
                this.nome,
                this.variedade,
                this.cicloMedio,
                this.intervaloPadrao,
                this.intervaloAdubacao,
                this.intervaloDefensivo,
                this.periodoCarenciaDefensivo,
                this.unidadeMedida
        );
        copia.setCodigo(this.codigo);
        copia.setReferencia(this.referencia);
        return copia;
    }

    /**
     * Restaura os parâmetros a partir de uma cópia anterior (suporte a rollback em falha de persistência).
     */
    public void restaurarParametros(CulturaAgricola copia) {
        if (copia != null) {
            atualizarParametros(
                    copia.getCicloMedio(),
                    copia.getIntervaloPadrao(),
                    copia.getIntervaloAdubacao(),
                    copia.getIntervaloDefensivo(),
                    copia.getPeriodoCarenciaDefensivo(),
                    copia.getUnidadeMedida()
            );
        }
    }

    /**
     * Converte e valida um valor textual de dias segundo o requisito RF3.4:
     * número inteiro positivo no formato de 1 a 4 dígitos (faixa de 1 a 9999 dias).
     *
     * @param texto Valor informado
     * @return Inteiro entre 1 e 9999, ou {@code null} se inválido
     */
    public static Integer converterDias(String texto) {
        if (texto == null) {
            return null;
        }
        String limpo = texto.trim();
        if (!limpo.matches("^\\d{1,4}$")) {
            return null;
        }
        int valor = Integer.parseInt(limpo);
        if (valor < 1 || valor > 9999) {
            return null;
        }
        return valor;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public String getVariedade() {
        return variedade;
    }

    public int getCicloMedio() {
        return cicloMedio;
    }

    public int getIntervaloPadrao() {
        return intervaloPadrao;
    }

    public int getIntervaloAdubacao() {
        return intervaloAdubacao;
    }

    public int getIntervaloDefensivo() {
        return intervaloDefensivo;
    }

    public int getPeriodoCarenciaDefensivo() {
        return periodoCarenciaDefensivo;
    }

    public String getUnidadeMedida() {
        return unidadeMedida;
    }

    public boolean isReferencia() {
        return referencia;
    }

    public void setReferencia(boolean referencia) {
        this.referencia = referencia;
    }
}
