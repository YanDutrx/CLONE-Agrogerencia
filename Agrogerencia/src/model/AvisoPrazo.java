package model;

import java.time.LocalDate;

/**
 * Registro consolidado de um aviso de prazo exibido no Quadro de Avisos Central (CU08 / RF5.8).
 */
public record AvisoPrazo(
        String codigoPlantio,
        String identificadorPropriedade,
        String codigoTalhao,
        String culturaVariedade,
        String atividade,
        LocalDate dataPrevista,
        long diasRestantes,
        NivelUrgenciaAviso nivelUrgencia,
        boolean adiadoPorChuva,
        String observacao) {
}
