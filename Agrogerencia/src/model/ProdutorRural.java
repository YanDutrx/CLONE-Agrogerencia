package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Classe de domínio que representa o Produtor Rural / Gerente da Propriedade.
 *
 * Padrões GRASP aplicados:
 * - Information Expert (Especialista na Informação): detém os atributos cadastrais
 *   do produtor rural e conhece as regras de validação formal de CPF/CNPJ (Módulo 11 - RN-11 / F-11).
 * - High Cohesion (Alta Coesão): foca exclusivamente nos dados e regras intrínsecas ao Produtor Rural.
 */
public class ProdutorRural {

    private String nomeCompleto;
    private String cpfOuCnpj;
    private String telefone;
    private String email;
    private String senhaHash;
    private final List<AceiteTermo> aceitesTermo;

    /**
     * Construtor conforme especificado no Diagrama de Classes e Diagrama de Comunicação 01 (1.2.3).
     *
     * @param nomeCompleto Nome completo do produtor rural
     * @param cpfOuCnpj    CPF ou CNPJ do produtor rural
     * @param telefone     Telefone/WhatsApp do produtor rural
     * @param email        Endereço de e-mail do produtor rural
     * @param senhaHash    Hash criptográfico da senha do produtor rural
     */
    public ProdutorRural(String nomeCompleto, String cpfOuCnpj, String telefone, String email, String senhaHash) {
        this.nomeCompleto = nomeCompleto != null ? nomeCompleto.trim() : "";
        this.cpfOuCnpj = limparDocumento(cpfOuCnpj);
        this.telefone = telefone != null ? telefone.trim() : "";
        this.email = email != null ? email.trim().toLowerCase() : "";
        this.senhaHash = senhaHash;
        this.aceitesTermo = new ArrayList<>();
    }

    /**
     * Valida formalmente o CPF ou CNPJ por meio do algoritmo de dígitos verificadores oficiais (Módulo 11),
     * atendendo aos requisitos RF1.2, RN-11 e fórmula F-11.
     *
     * @param cpfOuCnpj Documento informado (com ou sem máscara)
     * @return {@code null} caso o CPF ou CNPJ seja válido; ou a mensagem de erro correspondente caso seja inválido.
     */
    public static String verificarCpfOuCnpj(String cpfOuCnpj) {
        if (cpfOuCnpj == null || cpfOuCnpj.trim().isEmpty()) {
            return "O campo CPF/CNPJ é obrigatório.";
        }

        String doc = limparDocumento(cpfOuCnpj);

        if (doc.length() == 11) {
            return validarCpf(doc);
        } else if (doc.length() == 14) {
            return validarCnpj(doc);
        } else {
            return "CPF ou CNPJ inválido: informe 11 dígitos para CPF ou 14 caracteres para CNPJ.";
        }
    }

    /**
     * Remove caracteres de formatação (pontos, traços, barras e espaços) do CPF/CNPJ.
     */
    public static String limparDocumento(String documento) {
        if (documento == null) {
            return "";
        }
        return documento.replaceAll("[.\\-/\\s]", "").toUpperCase();
    }

    /**
     * Algoritmo de validação de CPF - Módulo 11 [F-11 / RN-11 / RF1.2].
     */
    private static String validarCpf(String cpf) {
        if (!cpf.matches("\\d{11}")) {
            return "CPF inválido: deve conter apenas números.";
        }

        // Rejeita documentos cujos dígitos sejam todos idênticos entre si (ex: 111.111.111-11, 000.000.000-00)
        if (todosCaracteresIguais(cpf)) {
            return "CPF inválido: documentos com todos os dígitos iguais não são permitidos.";
        }

        // Cálculo do 1º Dígito Verificador (pesos decrescentes de 10 a 2 sobre os 9 primeiros dígitos)
        int soma1 = 0;
        for (int i = 0; i < 9; i++) {
            int digito = cpf.charAt(i) - '0';
            soma1 += digito * (10 - i);
        }
        int d1 = 11 - (soma1 % 11);
        if (d1 >= 10) {
            d1 = 0;
        }

        // Cálculo do 2º Dígito Verificador (pesos decrescentes de 11 a 2 sobre os 10 primeiros dígitos)
        int soma2 = 0;
        for (int i = 0; i < 10; i++) {
            int digito = cpf.charAt(i) - '0';
            soma2 += digito * (11 - i);
        }
        int d2 = 11 - (soma2 % 11);
        if (d2 >= 10) {
            d2 = 0;
        }

        int dv1Informado = cpf.charAt(9) - '0';
        int dv2Informado = cpf.charAt(10) - '0';

        if (d1 != dv1Informado || d2 != dv2Informado) {
            return "CPF inválido: dígitos verificadores incorretos.";
        }

        return null; // Válido
    }

    /**
     * Algoritmo de validação de CNPJ (Numérico/Alfanumérico de 14 posições) - Módulo 11 [F-11 / RN-11 / RF1.2].
     */
    private static String validarCnpj(String cnpj) {
        // Os 12 primeiros caracteres podem ser alfanuméricos (0-9, A-Z) e os 2 últimos são dígitos verificadores (0-9)
        if (!cnpj.matches("[0-9A-Z]{12}\\d{2}")) {
            return "CNPJ inválido: formato incompatível com o padrão de 14 posições.";
        }

        // Rejeita documentos cujos caracteres sejam todos idênticos entre si
        if (todosCaracteresIguais(cnpj)) {
            return "CNPJ inválido: documentos com todos os dígitos iguais não são permitidos.";
        }

        int[] pesosDv1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int[] pesosDv2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

        // DV1: Mapeamento ASCII vi = ASCII(ci) - 48
        int soma1 = 0;
        for (int i = 0; i < 12; i++) {
            int vi = cnpj.charAt(i) - 48;
            soma1 += vi * pesosDv1[i];
        }
        int r1 = soma1 % 11;
        int dv1 = (r1 < 2) ? 0 : (11 - r1);

        // DV2: Repete o cálculo incluindo DV1 na 13ª posição
        int soma2 = 0;
        for (int i = 0; i < 13; i++) {
            int vi = (i < 12) ? (cnpj.charAt(i) - 48) : dv1;
            soma2 += vi * pesosDv2[i];
        }
        int r2 = soma2 % 11;
        int dv2 = (r2 < 2) ? 0 : (11 - r2);

        int dv1Informado = cnpj.charAt(12) - '0';
        int dv2Informado = cnpj.charAt(13) - '0';

        if (dv1 != dv1Informado || dv2 != dv2Informado) {
            return "CNPJ inválido: dígitos verificadores incorretos.";
        }

        return null; // Válido
    }

    private static boolean todosCaracteresIguais(String str) {
        char primeiro = str.charAt(0);
        for (int i = 1; i < str.length(); i++) {
            if (str.charAt(i) != primeiro) {
                return false;
            }
        }
        return true;
    }

    public void adicionarAceiteTermo(AceiteTermo aceiteTermo) {
        if (aceiteTermo != null && !this.aceitesTermo.contains(aceiteTermo)) {
            this.aceitesTermo.add(aceiteTermo);
        }
    }

    public List<AceiteTermo> getAceitesTermo() {
        return Collections.unmodifiableList(aceitesTermo);
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public void setNomeCompleto(String nomeCompleto) {
        this.nomeCompleto = nomeCompleto;
    }

    public String getCpfOuCnpj() {
        return cpfOuCnpj;
    }

    public void setCpfOuCnpj(String cpfOuCnpj) {
        this.cpfOuCnpj = limparDocumento(cpfOuCnpj);
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email != null ? email.trim().toLowerCase() : "";
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }
}

