package model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Classe de domínio que representa um Talhão / Gleba dentro de uma {@link PropriedadeRural}.
 *
 * Requisitos atendidos:
 * - RF2.4 / RN-12: Código sequencial TAL-XX por propriedade, descrição e área em hectares (BigDecimal).
 * - RF2.7 / RN-13: Controle da máquina de estados (DISPONÍVEL, PLANTIO ATIVO, EM DESCANSO)
 *   e transições manuais permitidas exclusivamente entre DISPONÍVEL e EM DESCANSO.
 * - RF2.8 / RN-09: Desativação lógica (INATIVO) e bloqueio de exclusão física quando houver histórico.
 * - RN-08 / RNF2.2: Precisão decimal com BigDecimal e arredondamento HALF_UP em 2 casas decimais.
 *
 * Padrões GRASP aplicados:
 * - Information Expert (Especialista na Informação): Conhece seu estado operacional, sua área e
 *   seu histórico de plantios, validando transições de estado, edição e desativação.
 * - High Cohesion (Alta Coesão): Mantém apenas responsabilidades intrínsecas ao talhão.
 */
public class Talhao {

    private final String codigo;
    private String identificadorPropriedade;
    private String descricao;
    private BigDecimal areaHectares;
    private EstadoTalhao estado;
    private int quantidadePlantiosVinculados;

    /**
     * Construtor conforme especificado no Diagrama de Colaboração DSS04 (1.2.5.1).
     *
     * @param codigo         Código sequencial TAL-XX
     * @param descricao      Descrição identificadora do talhão
     * @param areaEmHectares Dimensão em hectares (BigDecimal)
     * @param estado         Estado operacional inicial
     */
    public Talhao(String codigo, String descricao, BigDecimal areaEmHectares, EstadoTalhao estado) {
        this.codigo = codigo != null ? codigo.trim().toUpperCase() : "";
        this.descricao = descricao != null ? descricao.trim() : "";
        this.areaHectares = areaEmHectares != null
                ? areaEmHectares.setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.estado = estado != null ? estado : EstadoTalhao.DISPONIVEL;
        this.quantidadePlantiosVinculados = 0;
    }

    /**
     * Atualiza descrição e área em hectares preservando código, estado e histórico (DSS04.1 - 1.2.5).
     */
    public void atualizarDados(String descricao, BigDecimal areaEmHectares) {
        this.descricao = descricao != null ? descricao.trim() : "";
        this.areaHectares = areaEmHectares.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Valida se o talhão pode ser editado (talhões inativos não admitem edição).
     */
    public String validarEdicao() {
        if (this.estado == EstadoTalhao.INATIVO) {
            return "Não é possível editar um talhão INATIVO.";
        }
        return null;
    }

    /**
     * Valida se o talhão pode ser desativado logicamente (DSS04.2 - 1.1.3).
     *
     * @return {@code null} se puder ser desativado; ou mensagem de erro caso contrário.
     */
    public String validarDesativacao() {
        if (this.estado == EstadoTalhao.PLANTIO_ATIVO) {
            return "O talhão possui plantio ativo e não pode ser desativado.";
        }
        if (this.estado == EstadoTalhao.INATIVO) {
            return "O talhão já se encontra INATIVO.";
        }
        return null;
    }

    /**
     * Realiza a desativação lógica do talhão alterando seu estado para INATIVO (DSS04.2 - 1.1.4).
     */
    public void desativar() {
        this.estado = EstadoTalhao.INATIVO;
    }

    /**
     * Verifica se o talhão possui histórico de plantios vinculados (DSS04.3 - 1.1.3 / RF2.8 / RN-09).
     */
    public boolean verificarHistoricoPlantios() {
        return this.quantidadePlantiosVinculados > 0;
    }

    /**
     * Valida a transição manual de estado operacional segundo a máquina de estados RN-13 (DSS04.4 - 1.1.3).
     *
     * @param novoEstado Estado operacional de destino
     * @return {@code null} se a transição for permitida; ou mensagem explicativa em caso de erro.
     */
    public String validarTransicaoEstado(EstadoTalhao novoEstado) {
        if (novoEstado == null) {
            return "Informe o novo estado operacional do talhão.";
        }
        if (this.estado == EstadoTalhao.INATIVO) {
            return "Transição não permitida (RN-13): um talhão INATIVO não pode ter seu estado alterado manualmente.";
        }
        if (this.estado == novoEstado) {
            return "O talhão já está no estado " + novoEstado.getRotulo() + ".";
        }
        boolean transicaoPermitida = (this.estado == EstadoTalhao.DISPONIVEL && novoEstado == EstadoTalhao.EM_DESCANSO)
                || (this.estado == EstadoTalhao.EM_DESCANSO && novoEstado == EstadoTalhao.DISPONIVEL);
        if (!transicaoPermitida) {
            return "Transição não permitida pela regra RN-13: alteração manual é permitida apenas entre Disponível e Em Descanso.";
        }
        return null;
    }

    /**
     * Altera o estado operacional do talhão (DSS04.4 - 1.1.4).
     */
    public void alterarEstado(EstadoTalhao novoEstado) {
        this.estado = novoEstado;
    }

    /**
     * Restaura os atributos anteriores do talhão em caso de rollback transacional (RNF2.1).
     */
    public void restaurar(String descricaoAnterior, BigDecimal areaAnterior, EstadoTalhao estadoAnterior) {
        this.descricao = descricaoAnterior;
        this.areaHectares = areaAnterior;
        this.estado = estadoAnterior;
    }

    /**
     * Incrementa o contador de plantios vinculados ao talhão (utilizado pelo módulo de plantios).
     */
    public void registrarPlantioVinculado() {
        this.quantidadePlantiosVinculados++;
    }

    /**
     * Decrementa o contador de plantios vinculados para rollback atômico em falha de implantação (CU06 / RNF2.1).
     */
    public void desfazerPlantioVinculado() {
        if (this.quantidadePlantiosVinculados > 0) {
            this.quantidadePlantiosVinculados--;
        }
    }

    public String getCodigo() {
        return codigo;
    }

    public String getIdentificadorPropriedade() {
        return identificadorPropriedade;
    }

    public void setIdentificadorPropriedade(String identificadorPropriedade) {
        this.identificadorPropriedade = identificadorPropriedade;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getAreaHectares() {
        return areaHectares;
    }

    public EstadoTalhao getEstado() {
        return estado;
    }

    public int getQuantidadePlantiosVinculados() {
        return quantidadePlantiosVinculados;
    }

    public void setQuantidadePlantiosVinculados(int quantidadePlantiosVinculados) {
        this.quantidadePlantiosVinculados = Math.max(0, quantidadePlantiosVinculados);
    }
}
