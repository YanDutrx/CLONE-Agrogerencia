package controller;

import model.CulturaAgricola;
import repository.RepositorioCulturaAgricola;

import java.util.List;

/**
 * Controlador responsável por coordenar o Caso de Uso 05 - Gerenciar Culturas Agrícolas.
 *
 * Segue estritamente os Diagramas de Colaboração do CU05:
 * - {@link #consultarCulturas()} (DSS05/05.1/05.2 - acessarCulturas)
 * - {@link #cadastrarCultura(String, String, String, String, String, String, String, String)} (CU05 - cadastrarCulturas)
 * - {@link #editarCultura(String, String, String, String, String, String, String, String)} (CU05 - editarCultura)
 *
 * Padrões GRASP aplicados:
 * - Controller (Controlador): Recebe e coordena os eventos de sistema da {@code GerenciarCulturasInterface}.
 * - Creator (Criador): Instancia {@link CulturaAgricola} após validação dos dados e unicidade.
 * - Low Coupling (Baixo Acoplamento): Delega validação numérica à {@link CulturaAgricola} e persistência ao repositório.
 */
public class ControladorDeGerenciarCulturas {

    private final RepositorioCulturaAgricola repositorioCulturaAgricola;

    public ControladorDeGerenciarCulturas(RepositorioCulturaAgricola repositorioCulturaAgricola) {
        this.repositorioCulturaAgricola = repositorioCulturaAgricola;
    }

    /**
     * Consulta todas as culturas e variedades do catálogo, incluindo as de referência (DSS05 - 1.1).
     */
    public ResultadoOperacao<List<CulturaAgricola>> consultarCulturas() {
        try {
            // 1.1.1: culturas = buscarCulturas()
            List<CulturaAgricola> culturas = repositorioCulturaAgricola.buscarCulturas();
            return ResultadoOperacao.sucesso(culturas);
        } catch (Exception e) {
            return ResultadoOperacao.erro("Não foi possível recuperar o catálogo de culturas agrícolas: " + e.getMessage());
        }
    }

    /**
     * Cadastra uma nova cultura ou variedade no catálogo (CU05 - cadastrarCulturas - 1.2).
     */
    public ResultadoOperacao<List<CulturaAgricola>> cadastrarCultura(
            String nome,
            String variedade,
            String cicloMedio,
            String intervaloPadrao,
            String intervaloAdubacao,
            String intervaloDefensivo,
            String periodoCarenciaDefensivo,
            String unidadeMedida) {

        // 1.2.1: msgErro = validarDadosCadastroCultural(...)
        String msgErro = validarDadosCadastroCultural(
                nome, variedade, cicloMedio, intervaloPadrao,
                intervaloAdubacao, intervaloDefensivo, periodoCarenciaDefensivo, unidadeMedida);

        // 1.2.1.1: [msgErro == null] msgErro = verificarDuplicidade(nome, variedade)
        if (msgErro == null) {
            msgErro = repositorioCulturaAgricola.verificarDuplicidade(nome, variedade);
        }

        if (msgErro != null) {
            return ResultadoOperacao.erro(msgErro);
        }

        // 1.2.2: [msgErro == null] culturaAgricola = <<create>> CulturaAgricola(...)
        CulturaAgricola culturaAgricola = new CulturaAgricola(
                nome,
                variedade,
                CulturaAgricola.converterDias(cicloMedio),
                CulturaAgricola.converterDias(intervaloPadrao),
                CulturaAgricola.converterDias(intervaloAdubacao),
                CulturaAgricola.converterDias(intervaloDefensivo),
                CulturaAgricola.converterDias(periodoCarenciaDefensivo),
                unidadeMedida
        );

        // 1.2.3: [msgErro == null] msgErro = registrarCultura(culturaAgricola)
        msgErro = repositorioCulturaAgricola.registrarCultura(culturaAgricola);
        if (msgErro != null) {
            return ResultadoOperacao.erro(msgErro);
        }

        // 1.2.4: [msgErro == null] culturas = buscarCulturas()
        return ResultadoOperacao.sucesso(repositorioCulturaAgricola.buscarCulturas());
    }

    /**
     * Edita os parâmetros agronômicos de uma cultura existente, afetando exclusivamente plantios futuros (RF3.3).
     */
    public ResultadoOperacao<List<CulturaAgricola>> editarCultura(
            String nome,
            String variedade,
            String cicloMedio,
            String intervaloPadrao,
            String intervaloAdubacao,
            String intervaloDefensivo,
            String periodoCarenciaDefensivo,
            String unidadeMedida) {

        // 1.2.1: msgErro = validarDadosEdicaoCultura(...)
        String msgErro = validarDadosEdicaoCultura(
                nome, variedade, cicloMedio, intervaloPadrao,
                intervaloAdubacao, intervaloDefensivo, periodoCarenciaDefensivo, unidadeMedida);
        if (msgErro != null) {
            return ResultadoOperacao.erro(msgErro);
        }

        // 1.2.2: [msgErro == null] culturaAgricola = buscarCultura(nome, variedade)
        CulturaAgricola culturaAgricola = repositorioCulturaAgricola.buscarCultura(nome, variedade);
        if (culturaAgricola == null) {
            return ResultadoOperacao.erro("Cultura '" + nome + " - " + variedade + "' não encontrada no catálogo.");
        }

        CulturaAgricola copiaAnterior = culturaAgricola.copiarEspecificacao();

        // 1.2.3: [msgErro == null && culturaAgricola != null] atualizarParametros(...)
        culturaAgricola.atualizarParametros(
                CulturaAgricola.converterDias(cicloMedio),
                CulturaAgricola.converterDias(intervaloPadrao),
                CulturaAgricola.converterDias(intervaloAdubacao),
                CulturaAgricola.converterDias(intervaloDefensivo),
                CulturaAgricola.converterDias(periodoCarenciaDefensivo),
                unidadeMedida
        );

        // 1.2.4: [msgErro == null] msgErro = atualizarCultura(culturaAgricola)
        msgErro = repositorioCulturaAgricola.atualizarCultura(culturaAgricola);
        if (msgErro != null) {
            culturaAgricola.restaurarParametros(copiaAnterior);
            return ResultadoOperacao.erro(msgErro);
        }

        // 1.2.5: [msgErro == null] culturas = buscarCulturas()
        return ResultadoOperacao.sucesso(repositorioCulturaAgricola.buscarCulturas());
    }

    private String validarDadosCadastroCultural(
            String nome,
            String variedade,
            String cicloMedio,
            String intervaloPadrao,
            String intervaloAdubacao,
            String intervaloDefensivo,
            String periodoCarenciaDefensivo,
            String unidadeMedida) {

        if (nome == null || nome.trim().isEmpty()) {
            return "O Nome da Cultura é obrigatório.";
        }
        if (variedade == null || variedade.trim().isEmpty()) {
            return "A Variedade da cultura é obrigatória.";
        }
        if (CulturaAgricola.converterDias(cicloMedio) == null) {
            return "O campo Ciclo Médio (dias) deve ser um número inteiro entre 1 e 9999 dias.";
        }
        if (CulturaAgricola.converterDias(intervaloPadrao) == null) {
            return "O campo Intervalo de Rega (dias) deve ser um número inteiro entre 1 e 9999 dias.";
        }
        if (CulturaAgricola.converterDias(intervaloAdubacao) == null) {
            return "O campo Intervalo de Adubação (dias) deve ser um número inteiro entre 1 e 9999 dias.";
        }
        if (CulturaAgricola.converterDias(intervaloDefensivo) == null) {
            return "O campo Intervalo de Defensivo (dias) deve ser um número inteiro entre 1 e 9999 dias.";
        }
        if (CulturaAgricola.converterDias(periodoCarenciaDefensivo) == null) {
            return "O campo Período de Carência (dias) deve ser um número inteiro entre 1 e 9999 dias.";
        }
        if (unidadeMedida == null || unidadeMedida.trim().isEmpty()) {
            return "A Unidade de Medida Padrão é obrigatória.";
        }
        return null;
    }

    private String validarDadosEdicaoCultura(
            String nome,
            String variedade,
            String cicloMedio,
            String intervaloPadrao,
            String intervaloAdubacao,
            String intervaloDefensivo,
            String periodoCarenciaDefensivo,
            String unidadeMedida) {

        return validarDadosCadastroCultural(
                nome, variedade, cicloMedio, intervaloPadrao,
                intervaloAdubacao, intervaloDefensivo, periodoCarenciaDefensivo, unidadeMedida);
    }
}
