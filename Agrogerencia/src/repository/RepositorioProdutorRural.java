package repository;

import model.ProdutorRural;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Repositório responsável pela persistência e consulta de objetos {@link ProdutorRural}.
 *
 * Requisitos atendidos:
 * - RF1.3: Impedir o cadastramento de e-mails ou CPF/CNPJs já existentes na base de dados,
 *   informando o usuário sobre a duplicidade.
 * - RF1.5: Validar credenciais contra a base de dados.
 * - RNF2.1 / Nota do Diagrama de Classes: Suporte a transação atômica com rollback integral em caso de falha.
 *
 * Padrões GRASP aplicados:
 * - Pure Fabrication (Invenção Pura): Isola a responsabilidade de armazenamento e busca de dados,
 *   mantendo o baixo acoplamento (Low Coupling) e alta coesão (High Cohesion) da classe ProdutorRural.
 */
public class RepositorioProdutorRural {

    private static final Path ARQUIVO_DADOS = Paths.get("dados", "produtores_rurais.txt");

    private final List<ProdutorRural> produtoresCadastrados;
    private List<ProdutorRural> snapshotTransacao;

    public RepositorioProdutorRural() {
        this.produtoresCadastrados = new ArrayList<>();
        carregarDoArquivo();
    }

    /**
     * Verifica se o e-mail ou o CPF/CNPJ já existem na base de dados (Diagrama de Comunicação 01 - 1.2.1.2).
     *
     * @param email     E-mail informado no cadastro
     * @param cpfOuCnpj CPF ou CNPJ informado no cadastro
     * @return {@code null} caso não exista duplicidade; ou mensagem de erro informando a duplicidade (RF1.3).
     */
    public synchronized String verificarDuplicidade(String email, String cpfOuCnpj) {
        String emailNormalizado = email != null ? email.trim().toLowerCase() : "";
        String docNormalizado = ProdutorRural.limparDocumento(cpfOuCnpj);

        boolean emailDuplicado = false;
        boolean docDuplicado = false;

        for (ProdutorRural produtor : produtoresCadastrados) {
            if (!emailNormalizado.isEmpty() && produtor.getEmail().equalsIgnoreCase(emailNormalizado)) {
                emailDuplicado = true;
            }
            if (!docNormalizado.isEmpty() && produtor.getCpfOuCnpj().equalsIgnoreCase(docNormalizado)) {
                docDuplicado = true;
            }
        }

        if (emailDuplicado && docDuplicado) {
            return "E-mail e CPF/CNPJ já cadastrados na base de dados.";
        } else if (emailDuplicado) {
            return "E-mail já cadastrado na base de dados.";
        } else if (docDuplicado) {
            return "CPF/CNPJ já cadastrado na base de dados.";
        }

        return null;
    }

    /**
     * Registra um novo ProdutorRural na base de dados (Diagrama de Comunicação 01 - 1.2.5).
     *
     * @param produtorRural Instância de ProdutorRural a ser persistida
     */
    public synchronized void registrarProdutorRural(ProdutorRural produtorRural) {
        if (produtorRural == null) {
            throw new IllegalArgumentException("O Produtor Rural não pode ser nulo.");
        }
        String erroDuplicidade = verificarDuplicidade(produtorRural.getEmail(), produtorRural.getCpfOuCnpj());
        if (erroDuplicidade != null) {
            throw new IllegalStateException(erroDuplicidade);
        }
        this.produtoresCadastrados.add(produtorRural);
        salvarEmArquivo();
    }

    /**
     * Busca um ProdutorRural pelo seu endereço de e-mail (Diagrama de Comunicação 02 - 1.1.1).
     *
     * @param email E-mail do produtor rural
     * @return Instância de {@link ProdutorRural} encontrada, ou {@code null} se não estiver cadastrado.
     */
    public synchronized ProdutorRural buscarProdutorRuralEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        String emailBusca = email.trim().toLowerCase();
        for (ProdutorRural produtor : produtoresCadastrados) {
            if (produtor.getEmail().equalsIgnoreCase(emailBusca)) {
                return produtor;
            }
        }
        return null;
    }

    /**
     * Inicia uma transação atômica criando um ponto de restauração (snapshot).
     */
    public synchronized void iniciarTransacao() {
        this.snapshotTransacao = new ArrayList<>(this.produtoresCadastrados);
    }

    /**
     * Confirma a transação atômica descartando o snapshot temporário.
     */
    public synchronized void confirmarTransacao() {
        this.snapshotTransacao = null;
        salvarEmArquivo();
    }

    /**
     * Reverte (rollback) todas as alterações realizadas na transação em caso de falha.
     */
    public synchronized void reverterTransacao() {
        if (this.snapshotTransacao != null) {
            this.produtoresCadastrados.clear();
            this.produtoresCadastrados.addAll(this.snapshotTransacao);
            this.snapshotTransacao = null;
            salvarEmArquivo();
        }
    }

    public synchronized List<ProdutorRural> listarTodos() {
        return Collections.unmodifiableList(new ArrayList<>(produtoresCadastrados));
    }

    private void carregarDoArquivo() {
        if (!Files.exists(ARQUIVO_DADOS)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(ARQUIVO_DADOS, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }
                String[] partes = linha.split("\\|", -1);
                if (partes.length >= 5) {
                    ProdutorRural produtor = new ProdutorRural(
                            partes[0],
                            partes[1],
                            partes[2],
                            partes[3],
                            partes[4]
                    );
                    produtoresCadastrados.add(produtor);
                }
            }
        } catch (IOException ignored) {
            // Se não for possível ler o arquivo inicial, opera em memória normalmente
        }
    }

    private void salvarEmArquivo() {
        try {
            if (ARQUIVO_DADOS.getParent() != null) {
                Files.createDirectories(ARQUIVO_DADOS.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(
                    ARQUIVO_DADOS,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING)) {
                for (ProdutorRural p : produtoresCadastrados) {
                    String registro = sanitizar(p.getNomeCompleto()) + "|"
                            + sanitizar(p.getCpfOuCnpj()) + "|"
                            + sanitizar(p.getTelefone()) + "|"
                            + sanitizar(p.getEmail()) + "|"
                            + sanitizar(p.getSenhaHash());
                    writer.write(registro);
                    writer.newLine();
                }
            }
        } catch (IOException ignored) {
            // Continua operando em memória caso o diretório seja somente leitura
        }
    }

    private String sanitizar(String valor) {
        return valor == null ? "" : valor.replace("|", " ").replace("\n", " ").replace("\r", "");
    }
}

