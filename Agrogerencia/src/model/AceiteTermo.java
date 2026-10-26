package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Classe de domínio imutável que representa o registro formal e auditável do
 * Aceite do Termo de Consentimento e Privacidade (LGPD - Lei Federal nº 13.709/2018).
 *
 * Requisitos atendidos:
 * - RF1.7 / RF1.8 / RN-10: Registro imutável de data, hora e versão do termo aceito pelo produtor rural.
 * - RN-10 (Persistência do Domínio): Timestamp gravado no padrão AAAA-MM-DDTHH:mm:ss.
 * - RN-10 (Exibição na Interface): Apresentado no formato local DD/MM/AAAA HH:mm:ss.
 *
 * Padrões GRASP aplicados:
 * - Information Expert: Encapsula os dados do aceite e as regras de formatação temporal de domínio e exibição.
 */
public class AceiteTermo {

    public static final DateTimeFormatter FORMATO_PERSISTENCIA_DOMINIO =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    public static final DateTimeFormatter FORMATO_EXIBICAO_INTERFACE =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final LocalDateTime dataHoraAceite;
    private final String versaoTermo;
    private final ProdutorRural produtorRural;

    /**
     * Construtor conforme especificado no Diagrama de Classes e Diagrama de Comunicação 01 (1.2.4).
     *
     * @param dataHoraAceite Data e hora obtidas do servidor no momento do aceite
     * @param versaoTermo    Versão vigente do Termo de Consentimento LGPD
     * @param produtorRural  Instância do ProdutorRural que realizou o aceite
     */
    public AceiteTermo(LocalDateTime dataHoraAceite, String versaoTermo, ProdutorRural produtorRural) {
        if (dataHoraAceite == null) {
            throw new IllegalArgumentException("A data e hora do aceite são obrigatórias.");
        }
        if (versaoTermo == null || versaoTermo.trim().isEmpty()) {
            throw new IllegalArgumentException("A versão do termo é obrigatória.");
        }
        if (produtorRural == null) {
            throw new IllegalArgumentException("O produtor rural vinculado ao aceite é obrigatório.");
        }
        this.dataHoraAceite = dataHoraAceite.truncatedTo(ChronoUnit.SECONDS);
        this.versaoTermo = versaoTermo.trim();
        this.produtorRural = produtorRural;
        this.produtorRural.adicionarAceiteTermo(this);
    }

    public LocalDateTime getDataHoraAceite() {
        return dataHoraAceite;
    }

    public String getVersaoTermo() {
        return versaoTermo;
    }

    public ProdutorRural getProdutorRural() {
        return produtorRural;
    }

    /**
     * Retorna o timestamp formatado conforme RN-10 para persistência: AAAA-MM-DDTHH:mm:ss.
     */
    public String getDataHoraFormatoPersistencia() {
        return dataHoraAceite.format(FORMATO_PERSISTENCIA_DOMINIO);
    }

    /**
     * Retorna o timestamp formatado conforme RN-10 para exibição na interface: DD/MM/AAAA HH:mm:ss.
     */
    public String getDataHoraFormatoExibicao() {
        return dataHoraAceite.format(FORMATO_EXIBICAO_INTERFACE);
    }
}

