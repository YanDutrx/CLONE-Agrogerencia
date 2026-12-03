package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Utilitário para conversão e formatação exata de valores decimais com {@link BigDecimal}.
 *
 * Requisitos atendidos:
 * - RN-08 / RNF2.2: Proibição de float/double; precisão decimal exata e arredondamento HALF_UP.
 *
 * Padrões GRASP aplicados:
 * - Pure Fabrication (Invenção Pura): Centraliza o parsing de números no padrão pt-BR ou US
 *   e a formatação para exibição em 2 casas decimais, evitando duplicação nas camadas.
 */
public final class ConversorDecimal {

    private static final Locale LOCALE_PT_BR = Locale.of("pt", "BR");

    private ConversorDecimal() {
    }

    /**
     * Converte uma string numérica (aceitando vírgula ou ponto decimal) para {@link BigDecimal}.
     *
     * @param texto Valor textual informado pelo usuário
     * @return {@link BigDecimal} correspondente ou {@code null} se vazio ou não numérico
     */
    public static BigDecimal converter(String texto) {
        if (texto == null) {
            return null;
        }
        String normalizado = texto.trim();
        if (normalizado.isEmpty()) {
            return null;
        }

        if (normalizado.contains(",")) {
            normalizado = normalizado.replace(".", "").replace(',', '.');
        }

        if (!normalizado.matches("^-?\\d+(\\.\\d+)?$")) {
            return null;
        }

        try {
            return new BigDecimal(normalizado);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Formata um {@link BigDecimal} no padrão brasileiro com 2 casas decimais e arredondamento HALF_UP.
     *
     * @param valor Valor a ser formatado
     * @return String formatada (ex: "1.234,56") ou "0,00" se nulo
     */
    public static String formatar(BigDecimal valor) {
        if (valor == null) {
            return "0,00";
        }
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols(LOCALE_PT_BR);
        DecimalFormat formato = new DecimalFormat("#,##0.00", simbolos);
        formato.setRoundingMode(RoundingMode.HALF_UP);
        return formato.format(valor);
    }
}
