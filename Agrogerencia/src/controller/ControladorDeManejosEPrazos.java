package controller;

import model.AvisoPrazo;
import model.ConversorData;
import model.ConversorDecimal;
import model.ManejoAgricola;
import model.MotorDePrazos;
import model.Plantio;
import model.PrecipitacaoPluviometrica;
import model.ProdutorRural;
import model.PropriedadeRural;
import model.StatusPlantio;
import model.TipoManejo;
import model.UnidadeInsumo;
import repository.RepositorioManejoAgricola;
import repository.RepositorioPlantio;
import repository.RepositorioPrecipitacao;
import repository.RepositorioPropriedadeRural;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Controlador responsável por coordenar os Casos de Uso:
 * - CU08: Consultar Quadro de Avisos e Prazos (RF5.1 a RF5.8, RN-02 a RN-06)
 * - CU09: Registrar Manejo Agrícola (RF6.1 a RF6.4, RN-04, RN-06)
 * - CU10: Registrar Precipitação Pluviométrica (RF6.5, RF5.4, RF5.5, RN-04, RN-05)
 *
 * Padrões GRASP aplicados:
 * - Controller (Controlador): Recebe e coordena os eventos das telas de avisos, manejos e chuvas.
 * - Creator (Criador): Instancia {@link ManejoAgricola} e {@link PrecipitacaoPluviometrica}.
 * - Low Coupling: Delega cálculos temporais ao {@link MotorDePrazos} e persistência aos repositórios.
 */
public class ControladorDeManejosEPrazos {

    /**
     * Retorno detalhado do registro de precipitação pluviométrica (CU10).
     */
    public record ResultadoPrecipitacao(
            PrecipitacaoPluviometrica precipitacao,
            List<String> adiamentosEfetuados,
            boolean afetouAlgumPlantio) {
    }

    private final RepositorioPropriedadeRural repositorioPropriedadeRural;
    private final RepositorioPlantio repositorioPlantio;
    private final RepositorioManejoAgricola repositorioManejoAgricola;
    private final RepositorioPrecipitacao repositorioPrecipitacao;
    private final MotorDePrazos motorDePrazos;
    private ProdutorRural produtorLogado;

    public ControladorDeManejosEPrazos(
            RepositorioPropriedadeRural repositorioPropriedadeRural,
            RepositorioPlantio repositorioPlantio,
            RepositorioManejoAgricola repositorioManejoAgricola,
            RepositorioPrecipitacao repositorioPrecipitacao,
            MotorDePrazos motorDePrazos) {
        this.repositorioPropriedadeRural = repositorioPropriedadeRural;
        this.repositorioPlantio = repositorioPlantio;
        this.repositorioManejoAgricola = repositorioManejoAgricola;
        this.repositorioPrecipitacao = repositorioPrecipitacao;
        this.motorDePrazos = motorDePrazos;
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

    public List<Plantio> listarPlantiosAtivosDoProdutor() {
        if (produtorLogado == null) {
            return Collections.emptyList();
        }
        return repositorioPlantio.listarAtivosPorProdutor(produtorLogado.getEmail());
    }

    public List<ManejoAgricola> listarHistoricoManejos(String codigoPlantio) {
        return repositorioManejoAgricola.listarPorPlantio(codigoPlantio);
    }

    public List<PrecipitacaoPluviometrica> listarPrecipitacoes(String idPropriedade) {
        return repositorioPrecipitacao.listarPorPropriedade(idPropriedade);
    }

    /**
     * Consulta o Quadro de Avisos Central com a data atual do sistema (CU08).
     */
    public ResultadoOperacao<List<AvisoPrazo>> consultarQuadroAvisos() {
        return consultarQuadroAvisos(LocalDate.now());
    }

    /**
     * Consulta o Quadro de Avisos Central para uma data de referência (CU08).
     */
    public ResultadoOperacao<List<AvisoPrazo>> consultarQuadroAvisos(LocalDate dataReferencia) {
        if (produtorLogado == null) {
            return ResultadoOperacao.erro("É necessário estar autenticado para consultar o Quadro de Avisos.");
        }
        List<Plantio> plantiosAtivos = repositorioPlantio.listarAtivosPorProdutor(produtorLogado.getEmail());
        List<String> idsProps = new ArrayList<>();
        for (PropriedadeRural prop : listarPropriedadesDoProdutor()) {
            idsProps.add(prop.getIdentificador());
        }
        List<PrecipitacaoPluviometrica> chuvas = repositorioPrecipitacao.listarPorPropriedades(idsProps);
        List<AvisoPrazo> avisos = motorDePrazos.gerarQuadroAvisos(plantiosAtivos, chuvas, dataReferencia);
        return ResultadoOperacao.sucesso(avisos);
    }

    /**
     * Registra um manejo agrícola utilizando a data atual do sistema como limite superior (CU09 / RF6.1).
     */
    public ResultadoOperacao<ManejoAgricola> registrarManejo(
            String codigoPlantio,
            TipoManejo tipoAcao,
            String dataExecucaoStr,
            String insumoUtilizado,
            UnidadeInsumo unidadeMedida,
            String quantidadeStr) {
        return registrarManejo(codigoPlantio, tipoAcao, dataExecucaoStr, insumoUtilizado,
                unidadeMedida, quantidadeStr, LocalDate.now());
    }

    /**
     * Registra um manejo agrícola e recalcula a data do último manejo de forma atômica (CU09 / RF6.1 a RF6.4).
     */
    public ResultadoOperacao<ManejoAgricola> registrarManejo(
            String codigoPlantio,
            TipoManejo tipoAcao,
            String dataExecucaoStr,
            String insumoUtilizado,
            UnidadeInsumo unidadeMedida,
            String quantidadeStr,
            LocalDate dataReferencia) {

        if (produtorLogado == null) {
            return ResultadoOperacao.erro("É necessário estar autenticado.");
        }
        if (codigoPlantio == null || codigoPlantio.trim().isEmpty()) {
            return ResultadoOperacao.erro("Selecione um plantio ativo para registrar o manejo.");
        }
        Plantio plantio = repositorioPlantio.buscarPorCodigo(codigoPlantio);
        if (plantio == null || !plantio.getEmailProdutor().equalsIgnoreCase(produtorLogado.getEmail())) {
            return ResultadoOperacao.erro("Plantio não encontrado para o apontamento.");
        }
        if (plantio.getStatus() != StatusPlantio.EM_ANDAMENTO) {
            return ResultadoOperacao.erro("Somente plantios em andamento admitem novos registros de manejo.");
        }
        if (tipoAcao == null) {
            return ResultadoOperacao.erro("Selecione o Tipo de Ação (Irrigação, Adubação ou Defensivo Agrícola).");
        }

        LocalDate dataExecucao = ConversorData.converter(dataExecucaoStr);
        if (dataExecucao == null) {
            return ResultadoOperacao.erro("Informe uma data de execução válida no formato DD/MM/AAAA.");
        }
        if (dataExecucao.isBefore(plantio.getDataPlantio())) {
            return ResultadoOperacao.erro("A data de execução não pode ser anterior à data do plantio ("
                    + ConversorData.formatar(plantio.getDataPlantio()) + ").");
        }
        LocalDate limite = dataReferencia != null ? dataReferencia : LocalDate.now();
        if (dataExecucao.isAfter(limite)) {
            return ResultadoOperacao.erro("O manejo não pode ser registrado com data futura.");
        }

        if (insumoUtilizado == null || insumoUtilizado.trim().isEmpty()) {
            return ResultadoOperacao.erro("Informe o Insumo Utilizado (obrigatório conforme RF6.1).");
        }
        if (unidadeMedida == null) {
            return ResultadoOperacao.erro("Selecione a Unidade de Medida do insumo (Litros, mL ou Kg).");
        }

        BigDecimal qtdBruta = ConversorDecimal.converter(quantidadeStr);
        if (qtdBruta == null) {
            return ResultadoOperacao.erro("Informe uma Quantidade Aplicada numérica válida.");
        }
        BigDecimal quantidade = qtdBruta.setScale(2, RoundingMode.HALF_UP);
        if (quantidade.compareTo(BigDecimal.ZERO) <= 0) {
            return ResultadoOperacao.erro("A Quantidade Aplicada deve ser estritamente maior que zero (RF6.1).");
        }

        ManejoAgricola manejo = new ManejoAgricola(
                plantio.getCodigo(),
                tipoAcao,
                dataExecucao,
                insumoUtilizado,
                unidadeMedida,
                quantidade
        );

        Plantio copiaPlantio = plantio.copiarEstado();
        String erroRegistro = repositorioManejoAgricola.registrarManejo(manejo);
        if (erroRegistro != null) {
            return ResultadoOperacao.erro(erroRegistro);
        }

        LocalDate maiorData = repositorioManejoAgricola.buscarUltimaDataPorTipo(plantio.getCodigo(), tipoAcao);
        plantio.atualizarDataUltimoManejo(tipoAcao, maiorData);

        String erroPlantio = repositorioPlantio.atualizarPlantio(plantio);
        if (erroPlantio != null) {
            repositorioManejoAgricola.removerManejo(manejo);
            plantio.restaurarEstado(copiaPlantio);
            return ResultadoOperacao.erro("Falha ao atualizar prazos do plantio (operação revertida): " + erroPlantio);
        }

        return ResultadoOperacao.sucesso(manejo);
    }

    /**
     * Registra uma precipitação pluviométrica diária usando a data atual como limite superior (CU10).
     */
    public ResultadoOperacao<ResultadoPrecipitacao> registrarPrecipitacao(
            String idPropriedade,
            String dataChuvaStr,
            String volumeMmStr) {
        return registrarPrecipitacao(idPropriedade, dataChuvaStr, volumeMmStr, LocalDate.now());
    }

    /**
     * Registra uma precipitação pluviométrica diária e informa os adiamentos de irrigação
     * gerados quando o volume for >= 10 mm e a data >= última rega (CU10 / RF5.4 / RF5.5 / RN-05).
     */
    public ResultadoOperacao<ResultadoPrecipitacao> registrarPrecipitacao(
            String idPropriedade,
            String dataChuvaStr,
            String volumeMmStr,
            LocalDate dataReferencia) {

        if (produtorLogado == null) {
            return ResultadoOperacao.erro("É necessário estar autenticado.");
        }
        if (idPropriedade == null || idPropriedade.trim().isEmpty()) {
            return ResultadoOperacao.erro("Selecione uma propriedade rural.");
        }
        PropriedadeRural prop = repositorioPropriedadeRural.buscarPropriedadeRural(idPropriedade);
        if (prop == null || !prop.getEmailProdutor().equalsIgnoreCase(produtorLogado.getEmail())) {
            return ResultadoOperacao.erro("Propriedade rural não encontrada para este produtor.");
        }

        LocalDate dataChuva = ConversorData.converter(dataChuvaStr);
        if (dataChuva == null) {
            return ResultadoOperacao.erro("Informe uma data da precipitação válida no formato DD/MM/AAAA.");
        }
        LocalDate referencia = dataReferencia != null ? dataReferencia : LocalDate.now();
        if (dataChuva.isAfter(referencia)) {
            return ResultadoOperacao.erro("A data da precipitação não pode ser futura.");
        }

        BigDecimal volumeBruto = ConversorDecimal.converter(volumeMmStr);
        if (volumeBruto == null) {
            return ResultadoOperacao.erro("Informe um volume de chuva numérico válido em milímetros (mm).");
        }
        BigDecimal volumeMm = volumeBruto.setScale(2, RoundingMode.HALF_UP);
        if (volumeMm.compareTo(BigDecimal.ZERO) <= 0) {
            return ResultadoOperacao.erro("O volume de chuva deve ser estritamente maior que zero.");
        }

        PrecipitacaoPluviometrica chuva = new PrecipitacaoPluviometrica(
                prop.getIdentificador(), dataChuva, volumeMm);
        String erro = repositorioPrecipitacao.registrarPrecipitacao(chuva);
        if (erro != null) {
            return ResultadoOperacao.erro(erro);
        }

        List<String> adiamentos = new ArrayList<>();
        if (chuva.isSignificativa()) {
            List<Plantio> ativos = repositorioPlantio.listarAtivosPorPropriedade(prop.getIdentificador());
            List<PrecipitacaoPluviometrica> chuvasProp = repositorioPrecipitacao.listarPorPropriedade(prop.getIdentificador());
            for (Plantio plantio : ativos) {
                LocalDate ultimaRega = plantio.getDataUltimaRega() != null
                        ? plantio.getDataUltimaRega()
                        : plantio.getDataPlantio();
                if (!dataChuva.isBefore(ultimaRega)) {
                    MotorDePrazos.ResultadoCalculoRega calc =
                            motorDePrazos.calcularProximaRega(plantio, chuvasProp, referencia);
                    adiamentos.add(plantio.getCodigo() + " (" + plantio.getCodigoTalhao()
                            + " - " + plantio.getNomeCultura() + "): próxima rega em "
                            + ConversorData.formatar(calc.dataProximaRega())
                            + " (" + calc.diasRestantes() + " dia(s) restante(s)).");
                }
            }
        }

        return ResultadoOperacao.sucesso(
                new ResultadoPrecipitacao(chuva, adiamentos, !adiamentos.isEmpty()));
    }
}
