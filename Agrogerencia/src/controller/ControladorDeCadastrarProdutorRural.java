package controller;

import model.AceiteTermo;
import model.CodificadorSenha;
import model.ProdutorRural;
import repository.RepositorioAceiteTermo;
import repository.RepositorioProdutorRural;

import java.time.LocalDateTime;

/**
 * Controlador responsável por coordenar o Caso de Uso 01 - Cadastrar Produtor Rural.
 *
 * Requisitos atendidos:
 * - RF1.1: Cadastro com Nome Completo, CPF/CNPJ, Telefone/WhatsApp, E-mail e Senha forte.
 * - RF1.2 / RN-11 / F-11: Validação formal de CPF/CNPJ por dígitos verificadores (Módulo 11).
 * - RF1.3: Verificação de duplicidade de e-mail e CPF/CNPJ.
 * - RF1.6 / RNF1.2: Criptografia/hashing seguro da senha via {@link CodificadorSenha}.
 * - RF1.7 / RF1.8 / RF1.9 / RN-10: Validação obrigatória do aceite do Termo de Consentimento LGPD
 *   e registro imutável com data/hora obtida do servidor e versão vigente do termo.
 * - RNF2.1: Registro atômico de {@link ProdutorRural} e {@link AceiteTermo} com rollback em caso de falha.
 *
 * Padrões GRASP aplicados:
 * - Controller (Controlador): Recebe e coordena os eventos de sistema oriundos da {@code CadastroInterface}.
 * - Creator (Criador): Instancia {@link ProdutorRural} (1.2.3) e {@link AceiteTermo} (1.2.4) por possuir
 *   os dados de inicialização necessários.
 * - Low Coupling (Baixo Acoplamento): Delega validação de documento ao especialista ({@link ProdutorRural}),
 *   hashing ao {@link CodificadorSenha} e persistência aos repositórios.
 */
public class ControladorDeCadastrarProdutorRural {

    public static final String VERSAO_VIGENTE_TERMO = "1.0 - LGPD (Lei nº 13.709/2018)";

    private final RepositorioProdutorRural repositorioProdutorRural;
    private final RepositorioAceiteTermo repositorioAceiteTermo;
    private final CodificadorSenha codificadorSenha;

    private AceiteTermo ultimoAceiteRegistrado;

    public ControladorDeCadastrarProdutorRural(
            RepositorioProdutorRural repositorioProdutorRural,
            RepositorioAceiteTermo repositorioAceiteTermo,
            CodificadorSenha codificadorSenha) {
        this.repositorioProdutorRural = repositorioProdutorRural;
        this.repositorioAceiteTermo = repositorioAceiteTermo;
        this.codificadorSenha = codificadorSenha;
    }

    /**
     * Executa o fluxo de cadastro de um novo Produtor Rural conforme Diagrama de Comunicação 01 (mensagem 1.2).
     *
     * @param nomeCompleto Nome completo do produtor rural
     * @param cpfOuCnpj    CPF ou CNPJ do produtor rural
     * @param telefone     Telefone/WhatsApp do produtor rural
     * @param email        E-mail do produtor rural
     * @param senha        Senha em texto plano
     * @param termoAceito  Indica se o produtor aceitou formalmente o Termo de Consentimento LGPD
     * @return {@code null} caso o cadastro seja concluído com sucesso; ou mensagem de erro ({@code msgErro}) em caso de falha.
     */
    public String cadastrarProdutorRural(
            String nomeCompleto,
            String cpfOuCnpj,
            String telefone,
            String email,
            String senha,
            boolean termoAceito) {

        // Nota do Diagrama de Comunicação 01:
        // "O controlador deve garantir a validação dos dados obrigatórios e do consentimento antes da persistência,
        // independentemente das validações realizadas pela interface."
        String erroObrigatorios = validarCamposObrigatoriosEConsentimento(
                nomeCompleto, cpfOuCnpj, telefone, email, senha, termoAceito);
        if (erroObrigatorios != null) {
            return erroObrigatorios;
        }

        // 1.2.1: msgErro = validarDadosCadastro(cpfOuCnpj, email)
        String msgErro = validarDadosCadastro(cpfOuCnpj, email);

        if (msgErro == null) {
            // 1.2.2: [msgErro == null] senhaHash = gerarHash(senha)
            String senhaHash = codificadorSenha.gerarHash(senha);

            // 1.2.3: [msgErro == null] <<create>> ProdutorRural(nomeCompleto, cpfOuCnpj, telefone, email, senhaHash)
            ProdutorRural produtorRural = new ProdutorRural(
                    nomeCompleto,
                    cpfOuCnpj,
                    telefone,
                    email,
                    senhaHash
            );

            // 1.2.4: [msgErro == null] <<create>> AceiteTermo(dataHoraAceite, versaoTermo, produtorRural)
            // "A data e a hora do aceite devem ser obtidas do servidor no momento do cadastro, utilizando a versão vigente do termo."
            LocalDateTime dataHoraAceite = LocalDateTime.now();
            AceiteTermo aceiteTermo = new AceiteTermo(dataHoraAceite, VERSAO_VIGENTE_TERMO, produtorRural);

            // Nota do Diagrama de Classes / Diagrama de Comunicação 01:
            // "O registro de ProdutorRural e do AceiteTermo deve ocorrer em uma única transação.
            // Caso qualquer operação falhe, todas as alterações devem ser revertidas (rollback)."
            repositorioProdutorRural.iniciarTransacao();
            repositorioAceiteTermo.iniciarTransacao();
            try {
                // 1.2.5: [msgErro == null] registrarProdutorRural(produtorRural)
                repositorioProdutorRural.registrarProdutorRural(produtorRural);

                // 1.2.6: [msgErro == null] registrarAceiteTermo(aceiteTermo)
                repositorioAceiteTermo.registrarAceiteTermo(aceiteTermo);

                repositorioProdutorRural.confirmarTransacao();
                repositorioAceiteTermo.confirmarTransacao();
                this.ultimoAceiteRegistrado = aceiteTermo;
            } catch (Exception e) {
                repositorioProdutorRural.reverterTransacao();
                repositorioAceiteTermo.reverterTransacao();
                this.ultimoAceiteRegistrado = null;
                return "Falha transacional ao registrar cadastro (alterações revertidas via rollback): " + e.getMessage();
            }
        }

        return msgErro;
    }

    /**
     * Valida o CPF/CNPJ (Módulo 11) e a duplicidade de e-mail e documento na base de dados
     * conforme Diagrama de Classes e Diagrama de Comunicação 01 (mensagens 1.2.1, 1.2.1.1 e 1.2.1.2).
     *
     * @param cpfOuCnpj CPF ou CNPJ informado
     * @param email     E-mail informado
     * @return {@code null} se os dados forem válidos e únicos; ou mensagem de erro caso contrário.
     */
    private String validarDadosCadastro(String cpfOuCnpj, String email) {
        // 1.2.1.1: msgErro = verificarCpfOuCnpj(cpfOuCnpj)
        String msgErro = ProdutorRural.verificarCpfOuCnpj(cpfOuCnpj);

        // 1.2.1.2: [msgErro == null] msgErro = verificarDuplicidade(email, cpfOuCnpj)
        if (msgErro == null) {
            msgErro = repositorioProdutorRural.verificarDuplicidade(email, cpfOuCnpj);
        }

        return msgErro;
    }

    /**
     * Garante no controlador a validação dos dados obrigatórios (RF1.1) e do consentimento LGPD (RF1.7 / RN-10)
     * independentemente das validações realizadas pela camada de interface.
     */
    private String validarCamposObrigatoriosEConsentimento(
            String nomeCompleto,
            String cpfOuCnpj,
            String telefone,
            String email,
            String senha,
            boolean termoAceito) {

        if (!termoAceito) {
            return "O aceite formal do Termo de Consentimento e Privacidade (LGPD) é obrigatório para utilizar o sistema.";
        }
        if (nomeCompleto == null || nomeCompleto.trim().length() < 3 || !nomeCompleto.trim().contains(" ")) {
            return "Informe o Nome Completo do produtor rural (nome e sobrenome).";
        }
        if (cpfOuCnpj == null || cpfOuCnpj.trim().isEmpty()) {
            return "O campo CPF/CNPJ é obrigatório.";
        }
        if (telefone == null || telefone.replaceAll("\\D", "").length() < 10
                || telefone.replaceAll("\\D", "").length() > 11) {
            return "Telefone/WhatsApp inválido: informe o DDD seguido do número (ex: 18 999999999).";
        }
        if (email == null || !email.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            return "Informe um endereço de e-mail válido.";
        }
        if (senha == null || senha.length() < 8
                || !senha.matches(".*[A-Z].*")
                || !senha.matches(".*\\d.*")) {
            return "A senha deve possuir no mínimo 8 caracteres, contendo ao menos uma letra maiúscula e ao menos um número inteiro.";
        }
        return null;
    }

    public AceiteTermo getUltimoAceiteRegistrado() {
        return ultimoAceiteRegistrado;
    }
}

