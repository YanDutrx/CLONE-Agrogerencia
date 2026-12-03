package controller;

import model.ConversorDecimal;
import model.EstadoTalhao;
import model.ProdutorRural;
import model.PropriedadeRural;
import model.Talhao;
import model.UnidadeMedidaArea;
import repository.RepositorioPropriedadeRural;
import repository.RepositorioTalhao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;

/**
 * Controlador responsável por coordenar o Caso de Uso 04 - Gerenciar Talhões.
 *
 * Segue estritamente os Diagramas de Colaboração DSS04, DSS04.1, DSS04.2, DSS04.3 e DSS04.4:
 * - {@link #consultarTalhoes()} (DSS04 - acessarTalhoes)
 * - {@link #cadastrarTalhao(String, String, String)} (DSS04 - cadastrarTalhoes)
 * - {@link #editarTalhao(String, String, String, String)} (DSS04.1 - editarTalhao)
 * - {@link #desativarTalhao(String)} (DSS04.2 - desativarTalhao)
 * - {@link #excluirTalhao(String)} (DSS04.3 - excluirTalhao)
 * - {@link #alterarEstadoTalhao(String, EstadoTalhao)} (DSS04.4 - alterarEstadoTalhao)
 *
 * Padrões GRASP aplicados:
 * - Controller (Controlador): Recebe e coordena os eventos de sistema da {@code GerenciarTalhoesInterface}.
 * - Low Coupling & High Cohesion: Delega cálculos territoriais à {@link PropriedadeRural},
 *   regras de estado ao {@link Talhao} e persistência ao {@link RepositorioTalhao}.
 */
public class ControladorDeGerenciarTalhoes {

    public static final String MSG_EXCLUSAO_BLOQUEADA_HISTORICO =
            "Não é possível excluir fisicamente um talhão com histórico de plantios. "
            + "Ele somente pode ser desativado logicamente (RF2.8 / RN-09).";

    private final RepositorioPropriedadeRural repositorioPropriedadeRural;
    private final RepositorioTalhao repositorioTalhao;
    private ProdutorRural produtorLogado;
    private String identificadorPropriedade;

    public ControladorDeGerenciarTalhoes(
            RepositorioPropriedadeRural repositorioPropriedadeRural,
            RepositorioTalhao repositorioTalhao) {
        this.repositorioPropriedadeRural = repositorioPropriedadeRural;
        this.repositorioTalhao = repositorioTalhao;
    }

    public void definirProdutorLogado(ProdutorRural produtorLogado) {
        this.produtorLogado = produtorLogado;
        List<PropriedadeRural> propriedades = listarPropriedadesDoProdutor();
        if (propriedades.isEmpty()) {
            this.identificadorPropriedade = null;
        } else if (this.identificadorPropriedade == null
                || repositorioPropriedadeRural.buscarPropriedadeRural(this.identificadorPropriedade) == null) {
            this.identificadorPropriedade = propriedades.get(0).getIdentificador();
        }
    }

    public List<PropriedadeRural> listarPropriedadesDoProdutor() {
        if (produtorLogado == null) {
            return Collections.emptyList();
        }
        return repositorioPropriedadeRural.buscarPropriedadesPorProdutor(produtorLogado.getEmail());
    }

    public void selecionarPropriedade(String identificadorPropriedade) {
        this.identificadorPropriedade = identificadorPropriedade;
    }

    public String getIdentificadorPropriedade() {
        return identificadorPropriedade;
    }

    /**
     * Consulta os talhões, o estado operacional e a área remanescente da propriedade selecionada (DSS04 - acessarTalhoes).
     */
    public ResultadoOperacao<DadosTalhoes> consultarTalhoes() {
        // 1.1.1: propriedadeRural = buscarPropriedadeRural(identificadorPropriedade)
        PropriedadeRural propriedadeRural = repositorioPropriedadeRural.buscarPropriedadeRural(identificadorPropriedade);
        if (propriedadeRural == null) {
            return ResultadoOperacao.erro("Propriedade rural não encontrada para consulta dos talhões.");
        }

        // 1.1.2: talhoes = obterTalhoes()
        List<Talhao> talhoes = propriedadeRural.obterTalhoes();

        // 1.1.3: areaRemanescente = calcularAreaRemanescente()
        BigDecimal areaOcupada = propriedadeRural.calcularAreaOcupada();
        BigDecimal areaRemanescente = propriedadeRural.calcularAreaRemanescente();

        return ResultadoOperacao.sucesso(new DadosTalhoes(propriedadeRural, talhoes, areaOcupada, areaRemanescente));
    }

    /**
     * Cadastra um novo talhão com código sequencial TAL-XX e validação atômica de capacidade (DSS04 - cadastrarTalhoes).
     */
    public ResultadoOperacao<BigDecimal> cadastrarTalhao(String descricao, String area, String unidadeDeMedida) {
        // 1.2.1: msgErro, areaEmHectares = validarDadosCadastroTalhao(descricao, area, unidadeDeMedida)
        ResultadoOperacao<BigDecimal> validacao = validarDadosCadastroTalhao(descricao, area, unidadeDeMedida);
        if (!validacao.sucesso()) {
            return ResultadoOperacao.erro(validacao.msgErro());
        }
        BigDecimal areaEmHectares = validacao.valor();

        // 1.2.2: propriedadeRural = buscarPropriedadeRural(identificadorPropriedade)
        PropriedadeRural propriedadeRural = repositorioPropriedadeRural.buscarPropriedadeRural(identificadorPropriedade);
        if (propriedadeRural == null) {
            return ResultadoOperacao.erro("Propriedade rural não encontrada para cadastrar o talhão.");
        }

        // Sincronizado por propriedade para impedir extrapolação em operações simultâneas (DSS04)
        synchronized (propriedadeRural) {
            // 1.2.3: msgErro = validarCapacidadeTerritorial(areaEmHectares)
            String msgErro = propriedadeRural.validarCapacidadeTerritorial(areaEmHectares);
            if (msgErro != null) {
                return ResultadoOperacao.erro(msgErro);
            }

            // 1.2.4: codigo = gerarCodigoTalhao()
            String codigo = propriedadeRural.gerarCodigoTalhao();

            // 1.2.5: talhao = criarTalhao(codigo, descricao, areaEmHectares)
            Talhao talhao = propriedadeRural.criarTalhao(codigo, descricao, areaEmHectares);

            // 1.2.6: msgErro = registrarTalhao(talhao, propriedadeRural)
            msgErro = repositorioTalhao.registrarTalhao(talhao, propriedadeRural);
            if (msgErro != null) {
                return ResultadoOperacao.erro(msgErro);
            }

            // 1.2.7: areaRemanescente = calcularAreaRemanescente()
            return ResultadoOperacao.sucesso(propriedadeRural.calcularAreaRemanescente());
        }
    }

    /**
     * Edita a descrição e a área de um talhão preservando seu código e histórico (DSS04.1 - editarTalhao).
     */
    public ResultadoOperacao<BigDecimal> editarTalhao(
            String identificador,
            String descricao,
            String area,
            String unidadeDeMedida) {

        if (identificador == null || identificador.trim().isEmpty()) {
            return ResultadoOperacao.erro("Selecione um talhão para editar.");
        }

        // 1.2.1: msgErro, areaEmHectares = validarDadosEdicaoTalhao(descricao, area, unidadeDeMedida)
        ResultadoOperacao<BigDecimal> validacao = validarDadosCadastroTalhao(descricao, area, unidadeDeMedida);
        if (!validacao.sucesso()) {
            return ResultadoOperacao.erro(validacao.msgErro());
        }
        BigDecimal areaEmHectares = validacao.valor();

        // 1.2.2: propriedadeRural = buscarPropriedadeRural(identificadorPropriedade)
        PropriedadeRural propriedadeRural = repositorioPropriedadeRural.buscarPropriedadeRural(identificadorPropriedade);
        if (propriedadeRural == null) {
            return ResultadoOperacao.erro("Propriedade rural não encontrada para edição do talhão.");
        }

        synchronized (propriedadeRural) {
            // 1.2.3: talhao = obterTalhao(identificador)
            Talhao talhao = propriedadeRural.obterTalhao(identificador);
            if (talhao == null) {
                return ResultadoOperacao.erro("Talhão '" + identificador + "' não encontrado.");
            }

            String erroEdicao = talhao.validarEdicao();
            if (erroEdicao != null) {
                return ResultadoOperacao.erro(erroEdicao);
            }

            // 1.2.4: msgErro = validarCapacidadeTerritorial(identificador, areaEmHectares)
            String msgErro = propriedadeRural.validarCapacidadeTerritorial(identificador, areaEmHectares);
            if (msgErro != null) {
                return ResultadoOperacao.erro(msgErro);
            }

            // Snapshot para rollback em caso de falha de persistência (RNF2.1)
            String descricaoAnterior = talhao.getDescricao();
            BigDecimal areaAnterior = talhao.getAreaHectares();
            EstadoTalhao estadoAnterior = talhao.getEstado();

            // 1.2.5: atualizarDados(descricao, areaEmHectares)
            talhao.atualizarDados(descricao, areaEmHectares);

            // 1.2.6: msgErro = atualizarTalhao(talhao, propriedadeRural)
            msgErro = repositorioTalhao.atualizarTalhao(talhao, propriedadeRural);
            if (msgErro != null) {
                talhao.restaurar(descricaoAnterior, areaAnterior, estadoAnterior);
                return ResultadoOperacao.erro(msgErro);
            }

            // 1.2.7: areaRemanescente = calcularAreaRemanescente()
            return ResultadoOperacao.sucesso(propriedadeRural.calcularAreaRemanescente());
        }
    }

    /**
     * Desativa logicamente um talhão alterando seu estado para INATIVO e liberando sua área (DSS04.2 - desativarTalhao).
     */
    public ResultadoOperacao<BigDecimal> desativarTalhao(String identificador) {
        if (identificador == null || identificador.trim().isEmpty()) {
            return ResultadoOperacao.erro("Selecione um talhão para desativar.");
        }

        // 1.1.1: propriedadeRural = buscarPropriedadeRural(identificadorPropriedade)
        PropriedadeRural propriedadeRural = repositorioPropriedadeRural.buscarPropriedadeRural(identificadorPropriedade);
        if (propriedadeRural == null) {
            return ResultadoOperacao.erro("Propriedade rural não encontrada.");
        }

        synchronized (propriedadeRural) {
            // 1.1.2: talhao = obterTalhao(identificador)
            Talhao talhao = propriedadeRural.obterTalhao(identificador);
            if (talhao == null) {
                return ResultadoOperacao.erro("Talhão '" + identificador + "' não encontrado.");
            }

            // 1.1.3: msgErro = validarDesativacao()
            String msgErro = talhao.validarDesativacao();
            if (msgErro != null) {
                return ResultadoOperacao.erro(msgErro);
            }

            String descricaoAnterior = talhao.getDescricao();
            BigDecimal areaAnterior = talhao.getAreaHectares();
            EstadoTalhao estadoAnterior = talhao.getEstado();

            // 1.1.4: desativar()
            talhao.desativar();

            // 1.1.5: msgErro = atualizarTalhao(talhao, propriedadeRural)
            msgErro = repositorioTalhao.atualizarTalhao(talhao, propriedadeRural);
            if (msgErro != null) {
                talhao.restaurar(descricaoAnterior, areaAnterior, estadoAnterior);
                return ResultadoOperacao.erro(msgErro);
            }

            // 1.1.6: areaRemanescente = calcularAreaRemanescente()
            return ResultadoOperacao.sucesso(propriedadeRural.calcularAreaRemanescente());
        }
    }

    /**
     * Avalia e executa a tentativa de exclusão física do talhão (DSS04.3 - excluirTalhao).
     * Caso possua histórico de plantios vinculados, bloqueia a exclusão física (RF2.8 / RN-09).
     */
    public String excluirTalhao(String identificador) {
        if (identificador == null || identificador.trim().isEmpty()) {
            return "Selecione um talhão para excluir.";
        }

        // 1.1.1: propriedadeRural = buscarPropriedadeRural(identificadorPropriedade)
        PropriedadeRural propriedadeRural = repositorioPropriedadeRural.buscarPropriedadeRural(identificadorPropriedade);
        if (propriedadeRural == null) {
            return "Propriedade rural não encontrada.";
        }

        synchronized (propriedadeRural) {
            // 1.1.2: talhao = obterTalhao(identificador)
            Talhao talhao = propriedadeRural.obterTalhao(identificador);
            if (talhao == null) {
                return "Talhão '" + identificador + "' não encontrado.";
            }

            // 1.1.3: possuiHistorico = verificarHistoricoPlantios()
            if (talhao.verificarHistoricoPlantios()) {
                return MSG_EXCLUSAO_BLOQUEADA_HISTORICO;
            }

            if (talhao.getEstado() == EstadoTalhao.PLANTIO_ATIVO) {
                return "O talhão possui plantio ativo e não pode ser excluído.";
            }

            return repositorioTalhao.removerTalhao(talhao, propriedadeRural);
        }
    }

    /**
     * Altera manualmente o estado operacional do talhão entre DISPONÍVEL e EM DESCANSO (DSS04.4 - alterarEstadoTalhao).
     */
    public String alterarEstadoTalhao(String identificador, EstadoTalhao novoEstado) {
        if (identificador == null || identificador.trim().isEmpty()) {
            return "Selecione um talhão para alterar o estado.";
        }

        // 1.1.1: propriedadeRural = buscarPropriedadeRural(identificadorPropriedade)
        PropriedadeRural propriedadeRural = repositorioPropriedadeRural.buscarPropriedadeRural(identificadorPropriedade);
        if (propriedadeRural == null) {
            return "Propriedade rural não encontrada.";
        }

        synchronized (propriedadeRural) {
            // 1.1.2: talhao = obterTalhao(identificador)
            Talhao talhao = propriedadeRural.obterTalhao(identificador);
            if (talhao == null) {
                return "Talhão '" + identificador + "' não encontrado.";
            }

            // 1.1.3: msgErro = validarTransicaoEstado(novoEstado)
            String msgErro = talhao.validarTransicaoEstado(novoEstado);
            if (msgErro != null) {
                return msgErro;
            }

            String descricaoAnterior = talhao.getDescricao();
            BigDecimal areaAnterior = talhao.getAreaHectares();
            EstadoTalhao estadoAnterior = talhao.getEstado();

            // 1.1.4: alterarEstado(novoEstado)
            talhao.alterarEstado(novoEstado);

            // 1.1.5: msgErro = atualizarTalhao(talhao, propriedadeRural)
            msgErro = repositorioTalhao.atualizarTalhao(talhao, propriedadeRural);
            if (msgErro != null) {
                talhao.restaurar(descricaoAnterior, areaAnterior, estadoAnterior);
                return msgErro;
            }

            return null;
        }
    }

    /**
     * Valida os dados de cadastro/edição do talhão independentemente da interface (DSS04 - 1.2.1 / DSS04.1 - 1.2.1).
     */
    private ResultadoOperacao<BigDecimal> validarDadosCadastroTalhao(
            String descricao,
            String area,
            String unidadeDeMedida) {

        if (descricao == null || descricao.trim().isEmpty()) {
            return ResultadoOperacao.erro("A Descrição do talhão é obrigatória.");
        }

        BigDecimal valorArea = ConversorDecimal.converter(area);
        if (valorArea == null) {
            return ResultadoOperacao.erro("A Área do talhão deve ser um valor numérico válido.");
        }
        if (valorArea.compareTo(BigDecimal.ZERO) <= 0) {
            return ResultadoOperacao.erro("A Área do talhão deve ser estritamente maior que zero (Área > 0).");
        }

        UnidadeMedidaArea unidade = UnidadeMedidaArea.deSigla(unidadeDeMedida);
        if (unidade == null) {
            return ResultadoOperacao.erro("Informe uma unidade válida: hectares (ha) ou alqueires paulistas (alq).");
        }

        // 1.2.1.1: [unidadeDeMedida == alq] converte para hectares com precisão 4 e HALF_UP para 2
        BigDecimal areaIntermediaria = PropriedadeRural.converteArea(valorArea, unidade);
        BigDecimal areaFinalHa = areaIntermediaria.setScale(2, RoundingMode.HALF_UP);

        if (areaFinalHa.compareTo(BigDecimal.ZERO) <= 0) {
            return ResultadoOperacao.erro("A área do talhão em hectares deve permanecer maior que zero após arredondamento.");
        }

        return ResultadoOperacao.sucesso(areaFinalHa);
    }
}
