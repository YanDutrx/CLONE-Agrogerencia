package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Núcleo algorítmico responsável pelo cálculo de prazos de colheita, irrigação
 * (com amortecimento pluviométrico), adubação e aplicação de defensivos.
 *
 * Requisitos atendidos:
 * - RF5.1 a RF5.8 / CU08: Quadro de Avisos ordenado crescentemente pelos dias restantes.
 * - F-03 / RN-03: Contagem regressiva para colheita.
 * - F-04 / RN-04 / RN-05: Rega e amortecimento por chuva >= 10 mm com data >= última rega.
 * - F-05 / RN-06: Contagem regressiva para adubação.
 * - F-06: Contagem regressiva para defensivos agrícolas.
 *
 * Padrões GRASP aplicados:
 * - Pure Fabrication (Invenção Pura) & High Cohesion: Concentra as fórmulas do Motor de Prazos
 *   sem acoplar o domínio de plantio à lista de precipitações ou à interface gráfica.
 */
public class MotorDePrazos {

    /**
     * Resultado detalhado do cálculo da próxima irrigação (F-04 / RN-05).
     */
    public record ResultadoCalculoRega(
            LocalDate dataProximaRega,
            long diasRestantes,
            boolean adiadoPorChuva,
            PrecipitacaoPluviometrica chuvaSignificativa) {
    }

    /**
     * Calcula a próxima data prevista de irrigação considerando o amortecimento pluviométrico (F-04 / RN-05).
     */
    public ResultadoCalculoRega calcularProximaRega(
            Plantio plantio,
            List<PrecipitacaoPluviometrica> chuvasPropriedade,
            LocalDate dataReferencia) {

        LocalDate ultimaRega = plantio.getDataUltimaRega() != null
                ? plantio.getDataUltimaRega()
                : plantio.getDataPlantio();

        PrecipitacaoPluviometrica chuvaAplicavel = null;
        if (chuvasPropriedade != null) {
            for (PrecipitacaoPluviometrica chuva : chuvasPropriedade) {
                if (chuva == null) {
                    continue;
                }
                if (!chuva.getIdentificadorPropriedade().equalsIgnoreCase(plantio.getIdentificadorPropriedade())) {
                    continue;
                }
                if (chuva.isSignificativa() && !chuva.getDataPrecipitacao().isBefore(ultimaRega)) {
                    if (chuvaAplicavel == null
                            || chuva.getDataPrecipitacao().isAfter(chuvaAplicavel.getDataPrecipitacao())
                            || (chuva.getDataPrecipitacao().isEqual(chuvaAplicavel.getDataPrecipitacao())
                                && chuva.getVolumeMm().compareTo(chuvaAplicavel.getVolumeMm()) > 0)) {
                        chuvaAplicavel = chuva;
                    }
                }
            }
        }

        LocalDate dataProximaRega;
        boolean adiadoPorChuva;
        if (chuvaAplicavel != null) {
            dataProximaRega = chuvaAplicavel.getDataPrecipitacao().plusDays(plantio.getIntervaloRegaDias());
            adiadoPorChuva = true;
        } else {
            dataProximaRega = ultimaRega.plusDays(plantio.getIntervaloRegaDias());
            adiadoPorChuva = false;
        }

        long diasRestantes = ChronoUnit.DAYS.between(dataReferencia, dataProximaRega);
        return new ResultadoCalculoRega(dataProximaRega, diasRestantes, adiadoPorChuva, chuvaAplicavel);
    }

    /**
     * Gera o Quadro de Avisos Central com todas as atividades dos plantios ativos,
     * ordenado de forma crescente pelos dias restantes (atrasadas no topo — RF5.8).
     */
    public List<AvisoPrazo> gerarQuadroAvisos(
            List<Plantio> plantiosAtivos,
            List<PrecipitacaoPluviometrica> todasChuvas,
            LocalDate dataReferencia) {

        List<AvisoPrazo> avisos = new ArrayList<>();
        if (plantiosAtivos == null || plantiosAtivos.isEmpty()) {
            return avisos;
        }

        LocalDate referencia = dataReferencia != null ? dataReferencia : LocalDate.now();

        for (Plantio plantio : plantiosAtivos) {
            if (plantio == null || plantio.getStatus() != StatusPlantio.EM_ANDAMENTO) {
                continue;
            }

            // 1. Colheita (F-03 / RN-03)
            LocalDate dataColheita = plantio.getDataPrevistaColheita();
            long diasColheita = ChronoUnit.DAYS.between(referencia, dataColheita);
            avisos.add(new AvisoPrazo(
                    plantio.getCodigo(),
                    plantio.getIdentificadorPropriedade(),
                    plantio.getCodigoTalhao(),
                    plantio.getCulturaVariedadeFormatada(),
                    "Colheita",
                    dataColheita,
                    diasColheita,
                    NivelUrgenciaAviso.classificar(diasColheita),
                    false,
                    "Ciclo previsto: " + plantio.getCicloMedioDias() + " dias"
            ));

            // 2. Irrigação com amortecimento pluviométrico (F-04 / RN-04 / RN-05)
            ResultadoCalculoRega calcRega = calcularProximaRega(plantio, todasChuvas, referencia);
            String obsRega;
            if (calcRega.adiadoPorChuva()) {
                PrecipitacaoPluviometrica chuva = calcRega.chuvaSignificativa();
                obsRega = "Adiado por chuva de " + ConversorDecimal.formatar(chuva.getVolumeMm())
                        + " mm em " + ConversorData.formatar(chuva.getDataPrecipitacao());
            } else {
                obsRega = "Intervalo padrão (" + plantio.getIntervaloRegaDias() + " dias)";
            }
            avisos.add(new AvisoPrazo(
                    plantio.getCodigo(),
                    plantio.getIdentificadorPropriedade(),
                    plantio.getCodigoTalhao(),
                    plantio.getCulturaVariedadeFormatada(),
                    "Irrigação",
                    calcRega.dataProximaRega(),
                    calcRega.diasRestantes(),
                    NivelUrgenciaAviso.classificar(calcRega.diasRestantes()),
                    calcRega.adiadoPorChuva(),
                    obsRega
            ));

            // 3. Adubação (F-05 / RN-06)
            LocalDate ultimaAdubacao = plantio.getDataUltimaAdubacao() != null
                    ? plantio.getDataUltimaAdubacao()
                    : plantio.getDataPlantio();
            LocalDate proximaAdubacao = ultimaAdubacao.plusDays(plantio.getIntervaloAdubacaoDias());
            long diasAdubacao = ChronoUnit.DAYS.between(referencia, proximaAdubacao);
            avisos.add(new AvisoPrazo(
                    plantio.getCodigo(),
                    plantio.getIdentificadorPropriedade(),
                    plantio.getCodigoTalhao(),
                    plantio.getCulturaVariedadeFormatada(),
                    "Adubação",
                    proximaAdubacao,
                    diasAdubacao,
                    NivelUrgenciaAviso.classificar(diasAdubacao),
                    false,
                    "Intervalo padrão (" + plantio.getIntervaloAdubacaoDias() + " dias)"
            ));

            // 4. Defensivo Agrícola (F-06)
            LocalDate ultimoDefensivo = plantio.getDataUltimoDefensivo() != null
                    ? plantio.getDataUltimoDefensivo()
                    : plantio.getDataPlantio();
            LocalDate proximoDefensivo = ultimoDefensivo.plusDays(plantio.getIntervaloDefensivoDias());
            long diasDefensivo = ChronoUnit.DAYS.between(referencia, proximoDefensivo);
            avisos.add(new AvisoPrazo(
                    plantio.getCodigo(),
                    plantio.getIdentificadorPropriedade(),
                    plantio.getCodigoTalhao(),
                    plantio.getCulturaVariedadeFormatada(),
                    "Defensivo Agrícola",
                    proximoDefensivo,
                    diasDefensivo,
                    NivelUrgenciaAviso.classificar(diasDefensivo),
                    false,
                    "Intervalo padrão (" + plantio.getIntervaloDefensivoDias() + " dias)"
            ));
        }

        avisos.sort(Comparator.comparingLong(AvisoPrazo::diasRestantes)
                .thenComparing(AvisoPrazo::codigoPlantio)
                .thenComparing(AvisoPrazo::atividade));

        return avisos;
    }
}
