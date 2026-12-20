package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Utilitário para conversão e formatação estrita de datas no padrão brasileiro (DD/MM/AAAA)
 * e no padrão ISO (AAAA-MM-DD) para persistência em arquivo.
 *
 * Requisitos atendidos:
 * - RF4.3 / RF7.1 / RF7.3 / RF8.4: Captura e exibição de datas na máscara DD/MM/AAAA.
 *
 * Padrões GRASP aplicados:
 * - Pure Fabrication (Invenção Pura): Centraliza o parsing e a formatação de datas,
 *   mantendo validação estrita (ex: rejeitando 31/02/2026) fora das classes de domínio.
 */
public final class ConversorData {

    public static final DateTimeFormatter FORMATO_BR =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    public static final DateTimeFormatter FORMATO_ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    private ConversorData() {
    }

    /**
     * Converte uma data no formato DD/MM/AAAA para {@link LocalDate} usando validação estrita.
     *
     * @param texto Data informada pelo usuário
     * @return {@link LocalDate} válida ou {@code null} se vazia ou inválida
     */
    public static LocalDate converter(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(texto.trim(), FORMATO_BR);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * Converte uma data no formato ISO (AAAA-MM-DD) para {@link LocalDate}.
     *
     * @param texto Data lida da persistência
     * @return {@link LocalDate} válida ou {@code null} se vazia ou inválida
     */
    public static LocalDate converterIso(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(texto.trim(), FORMATO_ISO);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * Formata uma {@link LocalDate} para exibição no padrão DD/MM/AAAA.
     */
    public static String formatar(LocalDate data) {
        if (data == null) {
            return "-";
        }
        return data.format(FORMATO_BR);
    }

    /**
     * Formata uma {@link LocalDate} para persistência no padrão ISO AAAA-MM-DD.
     */
    public static String formatarIso(LocalDate data) {
        if (data == null) {
            return "";
        }
        return data.format(FORMATO_ISO);
    }
}
