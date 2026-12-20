package controller;

import model.ConversorData;
import model.ConversorDecimal;
import model.CulturaAgricola;
import model.EstadoTalhao;
import model.Plantio;
import model.ProdutorRural;
import model.PropriedadeRural;
import model.StatusPlantio;
import model.Talhao;
import repository.RepositorioCulturaAgricola;
import repository.RepositorioPlantio;
import repository.RepositorioPropriedadeRural;
import repository.RepositorioTalhao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Controlador responsável por coordenar os Casos de Uso:
 * - CU06: Implantar Plantio (RF4.1, RF4.2, RF4.3, RF4.5, RF4.6, RN-02, RN-08)
 * - CU07: Ajustar Previsão de Colheita (RF4.4, RN-02)
 * - CU11: Encerrar Plantio por Sinistro (RF6.6)
 *
 * Padrões GRASP aplicados:
 * - Controller (Controlador): Recebe e coordena os eventos da {@code PlantiosInterface}.
 * - Creator (Criador): Instancia {@link Plantio} com cópia isolada da {@link CulturaAgricola} (RF3.3).
 * - Low Coupling (Baixo Acoplamento): Delega persistência aos repositórios com rollback atômico (RNF2.1).
 */
public class ControladorDePlantios {

    private final RepositorioPropriedadeRural repositorioPropriedadeRural;
    private final RepositorioTalhao repositorioTalhao;
    private final RepositorioCulturaAgricola repositorioCulturaAgricola;
    private final RepositorioPlantio repositorioPlantio;
    private ProdutorRural produtorLogado;

    public ControladorDePlantios(
            RepositorioPropriedadeRural repositorioPropriedadeRural,
            RepositorioTalhao repositorioTalhao,
            RepositorioCulturaAgricola repositorioCulturaAgricola,
            RepositorioPlantio repositorioPlantio) {
        this.repositorioPropriedadeRural = repositorioPropriedadeRural;
        this.repositorioTalhao = repositorioTalhao;
        this.repositorioCulturaAgricola = repositorioCulturaAgricola;
        this.repositorioPlantio = repositorioPlantio;
    }

    public void definirProdutorLogado(ProdutorRural produtorLogado) {
        this.produtorLogado = produtorLogado;
    }

    public List<PropriedadeRural> listarPropriedadesDoProdutor() {
        if (produtorLogado == null) {
            return Collections.emptyList();
        }
        return repositorioPropriedadeRural.buscarPropriedadesPorProdutor(produtorLogado.getEmail());
    }

    public List<Talhao> listarTalhoesDisponiveis(String idPropriedade) {
        PropriedadeRural prop = repositorioPropriedadeRural.buscarPropriedadeRural(idPropriedade);
        if (prop == null) {
            return Collections.emptyList();
        }
        List<Talhao> disponiveis = new ArrayList<>();
        for (Talhao t : prop.obterTalhoes()) {
            if (t.getEstado() == EstadoTalhao.DISPONIVEL) {
                disponiveis.add(t);
            }
        }
        return Collections.unmodifiableList(disponiveis);
    }

    public List<CulturaAgricola> listarCulturasDisponiveis() {
        return repositorioCulturaAgricola.buscarCulturas();
    }

    public List<Plantio> listarPlantiosDoProdutor() {
        if (produtorLogado == null) {
            return Collections.emptyList();
        }
        return repositorioPlantio.listarPorProdutor(produtorLogado.getEmail());
    }

    public List<Plantio> listarPlantiosAtivosDoProdutor() {
        if (produtorLogado == null) {
            return Collections.emptyList();
        }
        return repositorioPlantio.listarAtivosPorProdutor(produtorLogado.getEmail());
    }

    /**
     * Implanta um novo plantio em talhão disponível de forma atômica (CU06).
     */
    public ResultadoOperacao<Plantio> implantarPlantio(
            String idPropriedade,
            String codigoTalhao,
            String nomeCultura,
            String variedadeCultura,
            String areaOcupadaStr,
            String dataPlantioStr) {

        if (produtorLogado == null || produtorLogado.getEmail().isEmpty()) {
            return ResultadoOperacao.erro("É necessário estar autenticado para implantar um plantio.");
        }
        if (idPropriedade == null || idPropriedade.trim().isEmpty()) {
            return ResultadoOperacao.erro("Selecione uma propriedade rural.");
        }
        PropriedadeRural propriedade = repositorioPropriedadeRural.buscarPropriedadeRural(idPropriedade);
        if (propriedade == null || !propriedade.getEmailProdutor().equalsIgnoreCase(produtorLogado.getEmail())) {
            return ResultadoOperacao.erro("Propriedade rural não encontrada para este produtor.");
        }
        if (codigoTalhao == null || codigoTalhao.trim().isEmpty()) {
            return ResultadoOperacao.erro("Selecione um talhão disponível para implantar o plantio.");
        }
        if (nomeCultura == null || nomeCultura.trim().isEmpty()
                || variedadeCultura == null || variedadeCultura.trim().isEmpty()) {
            return ResultadoOperacao.erro("Selecione uma cultura agrícola do catálogo.");
        }
        CulturaAgricola cultura = repositorioCulturaAgricola.buscarCultura(nomeCultura, variedadeCultura);
        if (cultura == null) {
            return ResultadoOperacao.erro("Cultura agrícola não encontrada no catálogo.");
        }

        BigDecimal areaBruta = ConversorDecimal.converter(areaOcupadaStr);
        if (areaBruta == null) {
            return ResultadoOperacao.erro("Informe uma área ocupada numérica válida.");
        }
        BigDecimal areaOcupada = areaBruta.setScale(2, RoundingMode.HALF_UP);
        if (areaOcupada.compareTo(BigDecimal.ZERO) <= 0) {
            return ResultadoOperacao.erro("A área ocupada pelo plantio deve ser estritamente maior que zero.");
        }

        LocalDate dataPlantio = ConversorData.converter(dataPlantioStr);
        if (dataPlantio == null) {
            return ResultadoOperacao.erro("Informe uma data de semeadura/plantio válida no formato DD/MM/AAAA.");
        }
        if (dataPlantio.isAfter(LocalDate.now())) {
            return ResultadoOperacao.erro("A data de semeadura/plantio não pode ser futura (RN-02 / RF4.3).");
        }

        synchronized (propriedade) {
            Talhao talhao = propriedade.obterTalhao(codigoTalhao);
            if (talhao == null) {
                return ResultadoOperacao.erro("Talhão '" + codigoTalhao + "' não encontrado na propriedade.");
            }
            if (talhao.getEstado() != EstadoTalhao.DISPONIVEL) {
                return ResultadoOperacao.erro("O talhão selecionado não está disponível para um novo plantio.");
            }
            if (areaOcupada.compareTo(talhao.getAreaHectares()) > 0) {
                return ResultadoOperacao.erro("A área cultivada (" + ConversorDecimal.formatar(areaOcupada)
                        + " ha) não pode exceder a área total do talhão ("
                        + ConversorDecimal.formatar(talhao.getAreaHectares()) + " ha).");
            }

            // Snapshot para rollback atômico (RNF2.1 / CU06 linha 6f)
            String descAnterior = talhao.getDescricao();
            BigDecimal areaAnterior = talhao.getAreaHectares();
            EstadoTalhao estadoAnterior = talhao.getEstado();

            Plantio plantio = new Plantio(
                    propriedade.getIdentificador(),
                    talhao.getCodigo(),
                    produtorLogado.getEmail(),
                    cultura,
                    areaOcupada,
                    dataPlantio
            );

            String erroPlantio = repositorioPlantio.registrarPlantio(plantio);
            if (erroPlantio != null) {
                return ResultadoOperacao.erro(erroPlantio);
            }

            talhao.alterarEstado(EstadoTalhao.PLANTIO_ATIVO);
            talhao.registrarPlantioVinculado();
            String erroTalhao = repositorioTalhao.atualizarTalhao(talhao, propriedade);
            if (erroTalhao != null) {
                talhao.restaurar(descAnterior, areaAnterior, estadoAnterior);
                talhao.desfazerPlantioVinculado();
                repositorioPlantio.removerPlantio(plantio);
                return ResultadoOperacao.erro("Falha ao atualizar estado do talhão (operação revertida): " + erroTalhao);
            }

            return ResultadoOperacao.sucesso(plantio);
        }
    }

    /**
     * Ajusta manualmente a data prevista de colheita de um plantio em andamento (CU07 / RF4.4 / RN-02).
     * Exige que a nova previsão seja maior ou igual à data de semeadura/plantio.
     */
    public ResultadoOperacao<Plantio> ajustarPrevisaoColheita(String codigoPlantio, String novaDataColheitaStr) {
        if (produtorLogado == null) {
            return ResultadoOperacao.erro("É necessário estar autenticado.");
        }
        if (codigoPlantio == null || codigoPlantio.trim().isEmpty()) {
            return ResultadoOperacao.erro("Selecione um plantio para ajustar a previsão de colheita.");
        }
        Plantio plantio = repositorioPlantio.buscarPorCodigo(codigoPlantio);
        if (plantio == null || !plantio.getEmailProdutor().equalsIgnoreCase(produtorLogado.getEmail())) {
            return ResultadoOperacao.erro("Plantio não encontrado.");
        }
        if (plantio.getStatus() != StatusPlantio.EM_ANDAMENTO) {
            return ResultadoOperacao.erro("Somente plantios em andamento podem ter a previsão de colheita ajustada.");
        }

        LocalDate novaData = ConversorData.converter(novaDataColheitaStr);
        if (novaData == null) {
            return ResultadoOperacao.erro("Informe uma nova data prevista válida no formato DD/MM/AAAA.");
        }
        if (novaData.isBefore(plantio.getDataPlantio())) {
            return ResultadoOperacao.erro("A nova previsão de colheita não pode ser anterior à data do plantio ("
                    + ConversorData.formatar(plantio.getDataPlantio()) + ").");
        }

        Plantio copia = plantio.copiarEstado();
        plantio.ajustarPrevisaoColheita(novaData);
        String erro = repositorioPlantio.atualizarPlantio(plantio);
        if (erro != null) {
            plantio.restaurarEstado(copia);
            return ResultadoOperacao.erro(erro);
        }
        return ResultadoOperacao.sucesso(plantio);
    }

    /**
     * Encerra antecipadamente um plantio por sinistro com perda total de 100%,
     * liberando o talhão vinculado para DISPONÍVEL em operação atômica (CU11 / RF6.6).
     */
    public ResultadoOperacao<Plantio> encerrarPlantioPorSinistro(String codigoPlantio, String percentualPerdaStr) {
        if (produtorLogado == null) {
            return ResultadoOperacao.erro("É necessário estar autenticado.");
        }
        if (codigoPlantio == null || codigoPlantio.trim().isEmpty()) {
            return ResultadoOperacao.erro("Selecione um plantio para encerrar por sinistro.");
        }
        Plantio plantio = repositorioPlantio.buscarPorCodigo(codigoPlantio);
        if (plantio == null || !plantio.getEmailProdutor().equalsIgnoreCase(produtorLogado.getEmail())) {
            return ResultadoOperacao.erro("Plantio não encontrado.");
        }
        if (plantio.getStatus() != StatusPlantio.EM_ANDAMENTO) {
            return ResultadoOperacao.erro("Somente plantios em andamento podem ser encerrados por sinistro.");
        }

        BigDecimal percentual = ConversorDecimal.converter(percentualPerdaStr);
        if (percentual == null) {
            return ResultadoOperacao.erro("Informe o percentual de perda da lavoura (ex: 100).");
        }
        if (percentual.compareTo(new BigDecimal("100")) != 0) {
            return ResultadoOperacao.erro("O encerramento antecipado por sinistro está previsto apenas para perda total da lavoura (100%).");
        }

        PropriedadeRural propriedade = repositorioPropriedadeRural.buscarPropriedadeRural(
                plantio.getIdentificadorPropriedade());
        if (propriedade == null) {
            return ResultadoOperacao.erro("Propriedade vinculada ao plantio não encontrada.");
        }

        synchronized (propriedade) {
            Talhao talhao = propriedade.obterTalhao(plantio.getCodigoTalhao());
            if (talhao == null) {
                return ResultadoOperacao.erro("Talhão vinculado ao plantio não encontrado.");
            }

            Plantio copiaPlantio = plantio.copiarEstado();
            String descAnterior = talhao.getDescricao();
            BigDecimal areaAnterior = talhao.getAreaHectares();
            EstadoTalhao estadoAnterior = talhao.getEstado();

            plantio.encerrarPorSinistro(LocalDate.now(), new BigDecimal("100.00"));
            talhao.alterarEstado(EstadoTalhao.DISPONIVEL);

            String erroPlantio = repositorioPlantio.atualizarPlantio(plantio);
            if (erroPlantio != null) {
                plantio.restaurarEstado(copiaPlantio);
                talhao.restaurar(descAnterior, areaAnterior, estadoAnterior);
                return ResultadoOperacao.erro(erroPlantio);
            }

            String erroTalhao = repositorioTalhao.atualizarTalhao(talhao, propriedade);
            if (erroTalhao != null) {
                plantio.restaurarEstado(copiaPlantio);
                talhao.restaurar(descAnterior, areaAnterior, estadoAnterior);
                repositorioPlantio.atualizarPlantio(plantio);
                return ResultadoOperacao.erro("Falha ao liberar talhão (operação revertida): " + erroTalhao);
            }

            return ResultadoOperacao.sucesso(plantio);
        }
    }
}
