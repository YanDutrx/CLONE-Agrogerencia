package controller;

import model.AvisoPrazo;
import model.ConversorData;
import model.MotorDePrazos;
import model.NivelUrgenciaAviso;
import model.Plantio;
import model.PrecipitacaoPluviometrica;
import model.ProdutorRural;
import model.PropriedadeRural;
import model.StatusPlantio;
import repository.RepositorioDespesaPlantio;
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
 * - CU14: Consultar Indicadores da Safra (RF8.1, RF8.2, RF8.3, F-08, F-09, F-10, RN-08)
 * - CU15: Consultar Dashboard Gerencial (RF8.4, RN-01, RN-03, RN-04, RN-06, RN-08)
 *
 * Padrões GRASP aplicados:
 * - Controller (Controlador): Recebe e consolida consultas de indicadores e dashboard.
 * - Low Coupling: Reaproveita {@link MotorDePrazos} e cálculos dos objetos {@link Plantio}.
 */
public class ControladorDeIndicadoresEDashboard {

    public enum TipoFiltroDashboard {
        TODOS("Todos os Períodos"),
        ANO_CIVIL("Safra / Ano Civil"),
        PERIODO_PERSONALIZADO("Período Personalizado");

        private final String rotulo;

        TipoFiltroDashboard(String rotulo) {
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

    public record IndicadoresSafra(
            Plantio plantio,
            BigDecimal custoTotal,
            BigDecimal receitaBruta,
            BigDecimal lucroLiquido,
            BigDecimal margemLucroPercentual,
            BigDecimal produtividadePorHectare,
            String unidadeProdutividade,
            String observacao) {
    }

    public record ResumoDashboard(
            BigDecimal areaTotalPropriedades,
            BigDecimal areaEmCultivo,
            int quantidadePlantiosAtivos,
            BigDecimal custoAcumuladoPlantiosAtivos,
            int quantidadeSafrasColhidas,
            BigDecimal receitaTotalColhidas,
            BigDecimal custoTotalColhidas,
            BigDecimal balancoFinanceiroColhidas,
            int totalManejosAtrasados,
            int totalManejosUrgentes,
            int totalManejosIminentes,
            int totalManejosIminentesOuAtrasados,
            List<AvisoPrazo> avisosAtencao,
            boolean possuiPropriedade,
            String avisoSemDados) {
    }

    private final RepositorioPropriedadeRural repositorioPropriedadeRural;
    private final RepositorioPlantio repositorioPlantio;
    private final RepositorioDespesaPlantio repositorioDespesaPlantio;
    private final RepositorioPrecipitacao repositorioPrecipitacao;
    private final MotorDePrazos motorDePrazos;
    private ProdutorRural produtorLogado;

    public ControladorDeIndicadoresEDashboard(
            RepositorioPropriedadeRural repositorioPropriedadeRural,
            RepositorioPlantio repositorioPlantio,
            RepositorioDespesaPlantio repositorioDespesaPlantio,
            RepositorioPrecipitacao repositorioPrecipitacao,
            MotorDePrazos motorDePrazos) {
        this.repositorioPropriedadeRural = repositorioPropriedadeRural;
        this.repositorioPlantio = repositorioPlantio;
        this.repositorioDespesaPlantio = repositorioDespesaPlantio;
        this.repositorioPrecipitacao = repositorioPrecipitacao;
        this.motorDePrazos = motorDePrazos;
    }

    public void definirProdutorLogado(ProdutorRural produtorLogado) {
        this.produtorLogado = produtorLogado;
    }

    public List<Plantio> listarSafrasDoProdutor() {
        if (produtorLogado == null) {
            return Collections.emptyList();
        }
        return repositorioPlantio.listarPorProdutor(produtorLogado.getEmail());
    }

    /**
     * Calcula e retorna os indicadores produtivos e financeiros de uma safra (CU14).
     * Lucro líquido, margem percentual e produtividade operam exclusivamente sobre safras COLHIDAS (RF8.2 / RF8.3).
     */
    public ResultadoOperacao<IndicadoresSafra> consultarIndicadoresSafra(String codigoPlantio) {
        if (produtorLogado == null) {
            return ResultadoOperacao.erro("É necessário estar autenticado.");
        }
        if (codigoPlantio == null || codigoPlantio.trim().isEmpty()) {
            return ResultadoOperacao.erro("Selecione uma safra para consulta.");
        }
        Plantio plantio = repositorioPlantio.buscarPorCodigo(codigoPlantio);
        if (plantio == null || !plantio.getEmailProdutor().equalsIgnoreCase(produtorLogado.getEmail())) {
            return ResultadoOperacao.erro("Safra selecionada não localizada ou sem dados suficientes.");
        }

        BigDecimal custoTotal = repositorioDespesaPlantio.calcularCustoTotalPlantio(plantio.getCodigo());

        if (plantio.getStatus() == StatusPlantio.COLHIDO) {
            BigDecimal produtividade = plantio.calcularProdutividadePorHectare();
            BigDecimal lucroLiquido = plantio.calcularLucroLiquido(custoTotal);
            BigDecimal margem = plantio.calcularMargemLucroPercentual(custoTotal);

            StringBuilder obs = new StringBuilder();
            if (produtividade == null) {
                obs.append("Não é possível calcular a produtividade por hectare sem área cultivada válida. ");
            }
            if (plantio.getReceitaBruta() != null && plantio.getReceitaBruta().compareTo(BigDecimal.ZERO) == 0) {
                obs.append("Receita bruta igual a zero: margem fixada em 0,00% (F-10).");
            }
            return ResultadoOperacao.sucesso(new IndicadoresSafra(
                    plantio,
                    custoTotal,
                    plantio.getReceitaBruta(),
                    lucroLiquido,
                    margem,
                    produtividade,
                    plantio.getUnidadeProdutividade(),
                    obs.toString().trim()
            ));
        }

        if (plantio.getStatus() == StatusPlantio.EM_ANDAMENTO) {
            return ResultadoOperacao.sucesso(new IndicadoresSafra(
                    plantio,
                    custoTotal,
                    null,
                    null,
                    null,
                    null,
                    plantio.getUnidadeProdutividade(),
                    "Plantio em andamento: exibindo apenas o custo acumulado. Lucro líquido, margem e produtividade são apurados após o fechamento da safra."
            ));
        }

        return ResultadoOperacao.sucesso(new IndicadoresSafra(
                plantio,
                custoTotal,
                null,
                null,
                null,
                null,
                plantio.getUnidadeProdutividade(),
                "Plantio encerrado por sinistro (perda total 100%). Exibindo apenas o custo acumulado."
        ));
    }

    /**
     * Consulta o Dashboard Gerencial usando a data atual do sistema (CU15 / RF8.4).
     */
    public ResultadoOperacao<ResumoDashboard> consultarDashboard(
            TipoFiltroDashboard tipoFiltro,
            String anoCivilStr,
            String dataInicialStr,
            String dataFinalStr) {
        return consultarDashboard(tipoFiltro, anoCivilStr, dataInicialStr, dataFinalStr, LocalDate.now());
    }

    /**
     * Consulta o Dashboard Gerencial consolidado com suporte a filtros (CU15 / RF8.4).
     */
    public ResultadoOperacao<ResumoDashboard> consultarDashboard(
            TipoFiltroDashboard tipoFiltro,
            String anoCivilStr,
            String dataInicialStr,
            String dataFinalStr,
            LocalDate dataReferencia) {

        if (produtorLogado == null) {
            return ResultadoOperacao.erro("É necessário estar autenticado.");
        }

        TipoFiltroDashboard filtro = tipoFiltro != null ? tipoFiltro : TipoFiltroDashboard.TODOS;
        Integer anoFiltro = null;
        LocalDate dataInicioFiltro = null;
        LocalDate dataFimFiltro = null;

        if (filtro == TipoFiltroDashboard.ANO_CIVIL) {
            if (anoCivilStr == null || !anoCivilStr.trim().matches("^\\d{4}$")) {
                return ResultadoOperacao.erro("Informe um Ano Civil válido com 4 dígitos (ex: 2026).");
            }
            anoFiltro = Integer.parseInt(anoCivilStr.trim());
        } else if (filtro == TipoFiltroDashboard.PERIODO_PERSONALIZADO) {
            dataInicioFiltro = ConversorData.converter(dataInicialStr);
            dataFimFiltro = ConversorData.converter(dataFinalStr);
            if (dataInicioFiltro == null || dataFimFiltro == null) {
                return ResultadoOperacao.erro("Informe Data Inicial e Data Final válidas no formato DD/MM/AAAA.");
            }
            if (dataInicioFiltro.isAfter(dataFimFiltro)) {
                return ResultadoOperacao.erro("A Data Inicial não pode ser posterior à Data Final.");
            }
        }

        List<PropriedadeRural> propriedades = repositorioPropriedadeRural.buscarPropriedadesPorProdutor(
                produtorLogado.getEmail());
        BigDecimal areaTotalProps = BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
        List<String> idsProps = new ArrayList<>();
        for (PropriedadeRural prop : propriedades) {
            areaTotalProps = areaTotalProps.add(prop.getAreaTotalHectares().setScale(4, RoundingMode.HALF_UP));
            idsProps.add(prop.getIdentificador());
        }

        List<Plantio> todosPlantios = repositorioPlantio.listarPorProdutor(produtorLogado.getEmail());
        List<Plantio> plantiosAtivosFiltrados = new ArrayList<>();
        List<Plantio> safrasColhidasFiltradas = new ArrayList<>();

        for (Plantio p : todosPlantios) {
            if (p.getStatus() == StatusPlantio.EM_ANDAMENTO) {
                if (atendeFiltro(p.getDataPlantio(), filtro, anoFiltro, dataInicioFiltro, dataFimFiltro)) {
                    plantiosAtivosFiltrados.add(p);
                }
            } else if (p.getStatus() == StatusPlantio.COLHIDO && p.getDataEfetivaColheita() != null) {
                if (atendeFiltro(p.getDataEfetivaColheita(), filtro, anoFiltro, dataInicioFiltro, dataFimFiltro)) {
                    safrasColhidasFiltradas.add(p);
                }
            }
        }

        BigDecimal areaEmCultivo = BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
        BigDecimal custoAtivos = BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
        for (Plantio p : plantiosAtivosFiltrados) {
            areaEmCultivo = areaEmCultivo.add(p.getAreaOcupadaHectares().setScale(4, RoundingMode.HALF_UP));
            custoAtivos = custoAtivos.add(
                    repositorioDespesaPlantio.calcularCustoTotalPlantio(p.getCodigo()).setScale(4, RoundingMode.HALF_UP));
        }

        BigDecimal receitaColhidas = BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
        BigDecimal custoColhidas = BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
        for (Plantio p : safrasColhidasFiltradas) {
            if (p.getReceitaBruta() != null) {
                receitaColhidas = receitaColhidas.add(p.getReceitaBruta().setScale(4, RoundingMode.HALF_UP));
            }
            custoColhidas = custoColhidas.add(
                    repositorioDespesaPlantio.calcularCustoTotalPlantio(p.getCodigo()).setScale(4, RoundingMode.HALF_UP));
        }
        BigDecimal balancoColhidas = receitaColhidas.subtract(custoColhidas);

        List<PrecipitacaoPluviometrica> chuvas = repositorioPrecipitacao.listarPorPropriedades(idsProps);
        LocalDate referencia = dataReferencia != null ? dataReferencia : LocalDate.now();
        List<AvisoPrazo> todosAvisos = motorDePrazos.gerarQuadroAvisos(plantiosAtivosFiltrados, chuvas, referencia);

        int atrasados = 0;
        int urgentes = 0;
        int iminentes = 0;
        List<AvisoPrazo> avisosAtencao = new ArrayList<>();

        for (AvisoPrazo aviso : todosAvisos) {
            NivelUrgenciaAviso nivel = aviso.nivelUrgencia();
            if (nivel == NivelUrgenciaAviso.ATRASADO) {
                atrasados++;
                avisosAtencao.add(aviso);
            } else if (nivel == NivelUrgenciaAviso.URGENTE) {
                urgentes++;
                avisosAtencao.add(aviso);
            } else if (nivel == NivelUrgenciaAviso.IMINENTE) {
                iminentes++;
                avisosAtencao.add(aviso);
            }
        }

        boolean possuiPropriedade = !propriedades.isEmpty();
        String avisoSemDados = "";
        if (!possuiPropriedade) {
            avisoSemDados = "Nenhuma propriedade rural cadastrada ainda. Cadastre sua propriedade para iniciar o monitoramento.";
        } else if (todosPlantios.isEmpty()) {
            avisoSemDados = "Ainda não existem plantios cadastrados para esta propriedade.";
        } else if (plantiosAtivosFiltrados.isEmpty() && safrasColhidasFiltradas.isEmpty()) {
            avisoSemDados = "Nenhum plantio ou safra encerrada encontrado para o filtro selecionado.";
        }

        return ResultadoOperacao.sucesso(new ResumoDashboard(
                areaTotalProps.setScale(2, RoundingMode.HALF_UP),
                areaEmCultivo.setScale(2, RoundingMode.HALF_UP),
                plantiosAtivosFiltrados.size(),
                custoAtivos.setScale(2, RoundingMode.HALF_UP),
                safrasColhidasFiltradas.size(),
                receitaColhidas.setScale(2, RoundingMode.HALF_UP),
                custoColhidas.setScale(2, RoundingMode.HALF_UP),
                balancoColhidas.setScale(2, RoundingMode.HALF_UP),
                atrasados,
                urgentes,
                iminentes,
                atrasados + urgentes + iminentes,
                Collections.unmodifiableList(avisosAtencao),
                possuiPropriedade,
                avisoSemDados
        ));
    }

    private boolean atendeFiltro(
            LocalDate data,
            TipoFiltroDashboard filtro,
            Integer anoFiltro,
            LocalDate inicio,
            LocalDate fim) {
        if (filtro == TipoFiltroDashboard.TODOS) {
            return true;
        }
        if (data == null) {
            return false;
        }
        if (filtro == TipoFiltroDashboard.ANO_CIVIL) {
            return anoFiltro != null && data.getYear() == anoFiltro;
        }
        return !data.isBefore(inicio) && !data.isAfter(fim);
    }
}
