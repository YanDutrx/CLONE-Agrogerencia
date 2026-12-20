package controller;

import model.CategoriaDespesa;
import model.ConversorData;
import model.ConversorDecimal;
import model.DespesaPlantio;
import model.EstadoTalhao;
import model.Plantio;
import model.ProdutorRural;
import model.PropriedadeRural;
import model.StatusPlantio;
import model.Talhao;
import model.TipoManejo;
import repository.RepositorioDespesaPlantio;
import repository.RepositorioManejoAgricola;
import repository.RepositorioPlantio;
import repository.RepositorioPropriedadeRural;
import repository.RepositorioTalhao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Controlador responsável por coordenar os Casos de Uso:
 * - CU12: Registrar Despesa de Plantio (RF7.1, RF7.2, F-07, RN-08)
 * - CU13: Realizar Fechamento de Safra (RF7.3 a RF7.7, RN-07, RN-08, RN-09)
 *
 * Padrões GRASP aplicados:
 * - Controller (Controlador): Recebe e coordena os eventos da {@code CustosEFechamentoInterface}.
 * - Creator (Criador): Instancia {@link DespesaPlantio}.
 * - Low Coupling: Consulta carência exclusivamente pelos manejos {@code DEFENSIVO_AGRICOLA} (RF7.5).
 */
public class ControladorDeCustosEFechamento {

    /**
     * Resultado da verificação de carência fitossanitária pré-colheita (RF7.5 / RN-07).
     */
    public record ResultadoVerificacaoCarencia(
            boolean emCarencia,
            LocalDate dataUltimaAplicacaoDefensivo,
            int diasCarencia,
            LocalDate dataSeguraColheita,
            String mensagemAlerta) {
    }

    private final RepositorioPropriedadeRural repositorioPropriedadeRural;
    private final RepositorioTalhao repositorioTalhao;
    private final RepositorioPlantio repositorioPlantio;
    private final RepositorioManejoAgricola repositorioManejoAgricola;
    private final RepositorioDespesaPlantio repositorioDespesaPlantio;
    private ProdutorRural produtorLogado;

    public ControladorDeCustosEFechamento(
            RepositorioPropriedadeRural repositorioPropriedadeRural,
            RepositorioTalhao repositorioTalhao,
            RepositorioPlantio repositorioPlantio,
            RepositorioManejoAgricola repositorioManejoAgricola,
            RepositorioDespesaPlantio repositorioDespesaPlantio) {
        this.repositorioPropriedadeRural = repositorioPropriedadeRural;
        this.repositorioTalhao = repositorioTalhao;
        this.repositorioPlantio = repositorioPlantio;
        this.repositorioManejoAgricola = repositorioManejoAgricola;
        this.repositorioDespesaPlantio = repositorioDespesaPlantio;
    }

    public void definirProdutorLogado(ProdutorRural produtorLogado) {
        this.produtorLogado = produtorLogado;
    }

    public List<Plantio> listarPlantiosAtivosDoProdutor() {
        if (produtorLogado == null) {
            return Collections.emptyList();
        }
        return repositorioPlantio.listarAtivosPorProdutor(produtorLogado.getEmail());
    }

    public List<DespesaPlantio> listarDespesasPlantio(String codigoPlantio) {
        return repositorioDespesaPlantio.listarPorPlantio(codigoPlantio);
    }

    public BigDecimal calcularCustoAcumulado(String codigoPlantio) {
        return repositorioDespesaPlantio.calcularCustoTotalPlantio(codigoPlantio);
    }

    /**
     * Registra uma despesa vinculada ao plantio usando a data atual como limite superior (CU12).
     */
    public ResultadoOperacao<BigDecimal> registrarDespesa(
            String codigoPlantio,
            String dataDespesaStr,
            CategoriaDespesa categoria,
            String descricao,
            String valorReaisStr) {
        return registrarDespesa(codigoPlantio, dataDespesaStr, categoria, descricao, valorReaisStr, LocalDate.now());
    }

    /**
     * Registra uma despesa de plantio e retorna o novo custo acumulado total (CU12 / RF7.1 / RF7.2 / F-07).
     * Permite data anterior ao plantio (compra antecipada), mas rejeita data futura.
     */
    public ResultadoOperacao<BigDecimal> registrarDespesa(
            String codigoPlantio,
            String dataDespesaStr,
            CategoriaDespesa categoria,
            String descricao,
            String valorReaisStr,
            LocalDate dataReferencia) {

        if (produtorLogado == null) {
            return ResultadoOperacao.erro("É necessário estar autenticado.");
        }
        if (codigoPlantio == null || codigoPlantio.trim().isEmpty()) {
            return ResultadoOperacao.erro("Selecione um plantio para vincular a despesa.");
        }
        Plantio plantio = repositorioPlantio.buscarPorCodigo(codigoPlantio);
        if (plantio == null || !plantio.getEmailProdutor().equalsIgnoreCase(produtorLogado.getEmail())) {
            return ResultadoOperacao.erro("Plantio não encontrado para vincular a despesa.");
        }
        if (plantio.getStatus() != StatusPlantio.EM_ANDAMENTO) {
            return ResultadoOperacao.erro("Somente plantios em andamento aceitam novos lançamentos de despesa.");
        }

        LocalDate dataDespesa = ConversorData.converter(dataDespesaStr);
        if (dataDespesa == null) {
            return ResultadoOperacao.erro("Informe uma data da despesa válida no formato DD/MM/AAAA.");
        }
        LocalDate limite = dataReferencia != null ? dataReferencia : LocalDate.now();
        if (dataDespesa.isAfter(limite)) {
            return ResultadoOperacao.erro("A data da despesa não pode ser futura.");
        }

        if (categoria == null) {
            return ResultadoOperacao.erro("Selecione a categoria da despesa (Insumos, Adubos, Químicos ou Manutenção).");
        }
        if (descricao == null || descricao.trim().isEmpty()) {
            return ResultadoOperacao.erro("Informe a descrição da despesa.");
        }

        BigDecimal valorBruto = ConversorDecimal.converter(valorReaisStr);
        if (valorBruto == null) {
            return ResultadoOperacao.erro("Informe um valor monetário numérico válido em R$.");
        }
        BigDecimal valorReais = valorBruto.setScale(2, RoundingMode.HALF_UP);
        if (valorReais.compareTo(BigDecimal.ZERO) <= 0) {
            return ResultadoOperacao.erro("O valor da despesa deve ser estritamente maior que zero.");
        }

        DespesaPlantio despesa = new DespesaPlantio(
                plantio.getCodigo(), dataDespesa, categoria, descricao, valorReais);
        String erro = repositorioDespesaPlantio.registrarDespesa(despesa);
        if (erro != null) {
            return ResultadoOperacao.erro(erro);
        }

        return ResultadoOperacao.sucesso(
                repositorioDespesaPlantio.calcularCustoTotalPlantio(plantio.getCodigo()));
    }

    /**
     * Verifica o período de carência fitossanitária com base exclusivamente nos apontamentos
     * de manejo do tipo {@link TipoManejo#DEFENSIVO_AGRICOLA} (RF7.5 / RN-07 / CU13).
     */
    public ResultadoOperacao<ResultadoVerificacaoCarencia> verificarCarenciaParaColheita(
            String codigoPlantio,
            String dataColheitaStr) {

        if (produtorLogado == null) {
            return ResultadoOperacao.erro("É necessário estar autenticado.");
        }
        if (codigoPlantio == null || codigoPlantio.trim().isEmpty()) {
            return ResultadoOperacao.erro("Selecione um plantio para fechamento de safra.");
        }
        Plantio plantio = repositorioPlantio.buscarPorCodigo(codigoPlantio);
        if (plantio == null || !plantio.getEmailProdutor().equalsIgnoreCase(produtorLogado.getEmail())) {
            return ResultadoOperacao.erro("Plantio não encontrado.");
        }
        if (plantio.getStatus() != StatusPlantio.EM_ANDAMENTO) {
            return ResultadoOperacao.erro("Somente plantios em andamento podem ser fechados.");
        }

        LocalDate dataColheita = ConversorData.converter(dataColheitaStr);
        if (dataColheita == null) {
            return ResultadoOperacao.erro("Informe uma data efetiva da colheita válida no formato DD/MM/AAAA.");
        }
        if (dataColheita.isBefore(plantio.getDataPlantio())) {
            return ResultadoOperacao.erro("A data de colheita não pode ser anterior à data do plantio ("
                    + ConversorData.formatar(plantio.getDataPlantio()) + ").");
        }

        LocalDate ultimaAplicacao = repositorioManejoAgricola.buscarUltimaDataPorTipo(
                plantio.getCodigo(), TipoManejo.DEFENSIVO_AGRICOLA);
        int diasCarencia = plantio.getPeriodoCarenciaDefensivoDias();

        if (ultimaAplicacao != null && diasCarencia > 0) {
            LocalDate dataSegura = ultimaAplicacao.plusDays(diasCarencia);
            if (dataColheita.isBefore(dataSegura)) {
                String alerta = "ALERTA CRÍTICO DE SEGURANÇA ALIMENTAR (RN-07 / RF7.5):\n"
                        + "Última aplicação de defensivo agrícola: " + ConversorData.formatar(ultimaAplicacao) + "\n"
                        + "Período de carência da cultura: " + diasCarencia + " dia(s)\n"
                        + "Data segura para colheita: " + ConversorData.formatar(dataSegura) + "\n"
                        + "Data informada: " + ConversorData.formatar(dataColheita) + ".";
                return ResultadoOperacao.sucesso(new ResultadoVerificacaoCarencia(
                        true, ultimaAplicacao, diasCarencia, dataSegura, alerta));
            }
        }

        return ResultadoOperacao.sucesso(new ResultadoVerificacaoCarencia(
                false, ultimaAplicacao, diasCarencia, null, null));
    }

    /**
     * Realiza o fechamento de safra de forma atômica, alterando o plantio para COLHIDO
     * e liberando o talhão para DISPONÍVEL (CU13 / RF7.3 a RF7.7 / RNF2.1).
     */
    public ResultadoOperacao<Plantio> realizarFechamentoSafra(
            String codigoPlantio,
            String dataColheitaStr,
            String volumeColhidoStr,
            String receitaBrutaStr,
            boolean confirmacaoExpressaCarencia) {

        ResultadoOperacao<ResultadoVerificacaoCarencia> verifCarencia =
                verificarCarenciaParaColheita(codigoPlantio, dataColheitaStr);
        if (!verifCarencia.sucesso()) {
            return ResultadoOperacao.erro(verifCarencia.msgErro());
        }

        if (verifCarencia.valor().emCarencia() && !confirmacaoExpressaCarencia) {
            return ResultadoOperacao.erro(verifCarencia.valor().mensagemAlerta()
                    + "\nÉ necessária confirmação expressa do produtor para prosseguir.");
        }

        BigDecimal volumeBruto = ConversorDecimal.converter(volumeColhidoStr);
        if (volumeBruto == null) {
            return ResultadoOperacao.erro("Informe um volume físico colhido numérico válido.");
        }
        BigDecimal volumeColhido = volumeBruto.setScale(2, RoundingMode.HALF_UP);
        if (volumeColhido.compareTo(BigDecimal.ZERO) <= 0) {
            return ResultadoOperacao.erro("O volume físico produzido deve ser estritamente maior que zero.");
        }

        BigDecimal receitaBrutaVal = ConversorDecimal.converter(receitaBrutaStr);
        if (receitaBrutaVal == null) {
            return ResultadoOperacao.erro("Informe um valor de receita bruta numérico válido em R$.");
        }
        BigDecimal receitaBruta = receitaBrutaVal.setScale(2, RoundingMode.HALF_UP);
        if (receitaBruta.compareTo(BigDecimal.ZERO) < 0) {
            return ResultadoOperacao.erro("A receita bruta não pode ser negativa.");
        }

        LocalDate dataColheita = ConversorData.converter(dataColheitaStr);
        Plantio plantio = repositorioPlantio.buscarPorCodigo(codigoPlantio);
        PropriedadeRural propriedade = repositorioPropriedadeRural.buscarPropriedadeRural(
                plantio.getIdentificadorPropriedade());
        if (propriedade == null) {
            return ResultadoOperacao.erro("Propriedade rural vinculada ao plantio não encontrada.");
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

            plantio.fecharSafra(dataColheita, volumeColhido, receitaBruta);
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
                return ResultadoOperacao.erro("Falha ao liberar talhão (alterações revertidas): " + erroTalhao);
            }

            return ResultadoOperacao.sucesso(plantio);
        }
    }
}
