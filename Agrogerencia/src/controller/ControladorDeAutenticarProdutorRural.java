package controller;

import model.CodificadorSenha;
import model.ProdutorRural;
import repository.RepositorioProdutorRural;

/**
 * Controlador responsável por coordenar o Caso de Uso 02 - Autenticar Produtor Rural.
 *
 * Requisitos atendidos:
 * - RF1.4: Permitir a autenticação do produtor rural mediante o fornecimento de e-mail e senha.
 * - RF1.5: Validar as credenciais informadas contra a base de dados, bloqueando o acesso e
 *   exibindo mensagem caso sejam inválidas ("E-mail não cadastrado" ou "Senha Inválida").
 * - RF1.9 / RN-10: Deslogar imediatamente o usuário e bloquear o acesso caso o termo seja recusado.
 *
 * Padrões GRASP aplicados:
 * - Controller (Controlador): Recebe e processa a solicitação de acesso oriunda da {@code SolicitacaoInterface}.
 * - Low Coupling (Baixo Acoplamento) & High Cohesion (Alta Coesão): Delega a busca ao
 *   {@link RepositorioProdutorRural} e a verificação criptográfica ao {@link CodificadorSenha}.
 */
public class ControladorDeAutenticarProdutorRural {

    private final RepositorioProdutorRural repositorioProdutorRural;
    private final CodificadorSenha codificadorSenha;
    private ProdutorRural produtorAutenticado;

    public ControladorDeAutenticarProdutorRural(
            RepositorioProdutorRural repositorioProdutorRural,
            CodificadorSenha codificadorSenha) {
        this.repositorioProdutorRural = repositorioProdutorRural;
        this.codificadorSenha = codificadorSenha;
    }

    /**
     * Autentica o produtor rural com base no e-mail e senha informados,
     * seguindo estritamente o Diagrama de Comunicação 02 (mensagens 1.1, 1.1.1 e 1.1.2).
     *
     * @param email E-mail informado pelo produtor rural
     * @param senha Senha informada pelo produtor rural
     * @return {@code null} se as credenciais forem válidas (acesso liberado);
     *         ou {@code "E-mail não cadastrado"} / {@code "Senha Inválida"} quando houver falha na autenticação.
     */
    public String autenticarProdutor(String email, String senha) {
        this.produtorAutenticado = null;

        if (email == null || email.trim().isEmpty()) {
            return "E-mail não cadastrado";
        }
        if (senha == null || senha.isEmpty()) {
            return "Senha Inválida";
        }

        // 1.1.1: produtorRural = buscarProdutorRuralEmail(email)
        ProdutorRural produtorRural = repositorioProdutorRural.buscarProdutorRuralEmail(email);

        if (produtorRural == null) {
            return "E-mail não cadastrado";
        }

        // 1.1.2: [produtorRural != null] senhaValida = verificarSenha(senha, produtorRural.senhaHash) : bool
        boolean senhaValida = codificadorSenha.verificarSenha(senha, produtorRural.getSenhaHash());

        if (!senhaValida) {
            return "Senha Inválida";
        }

        this.produtorAutenticado = produtorRural;
        return null;
    }

    /**
     * Encerra imediatamente a sessão do produtor rural (RF1.9 / RN-10).
     */
    public void encerrarSessao() {
        this.produtorAutenticado = null;
    }

    public ProdutorRural getProdutorAutenticado() {
        return produtorAutenticado;
    }
}

