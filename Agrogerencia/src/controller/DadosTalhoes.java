package controller;

import model.PropriedadeRural;
import model.Talhao;

import java.math.BigDecimal;
import java.util.List;

/**
 * Objeto de transferência de dados retornado por {@link ControladorDeGerenciarTalhoes#consultarTalhoes()}
 * conforme Diagrama de Colaboração DSS04 - acessarTalhoes.
 */
public record DadosTalhoes(
        PropriedadeRural propriedade,
        List<Talhao> talhoes,
        BigDecimal areaOcupada,
        BigDecimal areaRemanescente) {
}
