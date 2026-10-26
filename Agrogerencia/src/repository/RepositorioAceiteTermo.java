package repository;

import model.AceiteTermo;
import model.ProdutorRural;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Repositório responsável pelo armazenamento imutável e auditável dos registros de {@link AceiteTermo}.
 *
 * Requisitos atendidos:
 * - RF1.8 / RN-10: Registrar de forma imutável a data, hora (no formato AAAA-MM-DDTHH:mm:ss)
 *   e versão do termo aceito pelo produtor rural.
 * - RNF2.1 / Nota do Diagrama de Classes: Suporte a transação atômica com rollback integral em caso de falha.
 *
 * Padrões GRASP aplicados:
 * - Pure Fabrication (Invenção Pura): Isola a persistência dos termos de consentimento LGPD.
 */
public class RepositorioAceiteTermo {

    private static final Path ARQUIVO_ACEITES = Paths.get("dados", "aceites_termo.txt");

    private final List<AceiteTermo> aceitesRegistrados;
    private List<AceiteTermo> snapshotTransacao;

    public RepositorioAceiteTermo() {
        this.aceitesRegistrados = new ArrayList<>();
    }

    public RepositorioAceiteTermo(RepositorioProdutorRural repositorioProdutorRural) {
        this.aceitesRegistrados = new ArrayList<>();
        if (repositorioProdutorRural != null) {
            carregarDoArquivo(repositorioProdutorRural);
        }
    }

    /**
     * Registra o aceite formal do Termo de Consentimento LGPD (Diagrama de Comunicação 01 - 1.2.6).
     *
     * @param aceiteTermo Instância imutável de {@link AceiteTermo}
     */
    public synchronized void registrarAceiteTermo(AceiteTermo aceiteTermo) {
        if (aceiteTermo == null) {
            throw new IllegalArgumentException("O Aceite do Termo não pode ser nulo.");
        }
        this.aceitesRegistrados.add(aceiteTermo);
        salvarEmArquivo();
    }

    /**
     * Busca o último aceite de termo registrado para um determinado produtor rural.
     */
    public synchronized AceiteTermo buscarUltimoAceitePorProdutor(ProdutorRural produtorRural) {
        if (produtorRural == null) {
            return null;
        }
        AceiteTermo ultimo = null;
        for (AceiteTermo aceite : aceitesRegistrados) {
            if (aceite.getProdutorRural().getEmail().equalsIgnoreCase(produtorRural.getEmail())) {
                ultimo = aceite;
            }
        }
        return ultimo;
    }

    /**
     * Inicia uma transação atômica criando um snapshot do estado atual.
     */
    public synchronized void iniciarTransacao() {
        this.snapshotTransacao = new ArrayList<>(this.aceitesRegistrados);
    }

    /**
     * Confirma a transação atômica.
     */
    public synchronized void confirmarTransacao() {
        this.snapshotTransacao = null;
        salvarEmArquivo();
    }

    /**
     * Reverte (rollback) as alterações caso ocorra falha na transação atômica.
     */
    public synchronized void reverterTransacao() {
        if (this.snapshotTransacao != null) {
            this.aceitesRegistrados.clear();
            this.aceitesRegistrados.addAll(this.snapshotTransacao);
            this.snapshotTransacao = null;
            salvarEmArquivo();
        }
    }

    public synchronized List<AceiteTermo> listarTodos() {
        return Collections.unmodifiableList(new ArrayList<>(aceitesRegistrados));
    }

    private void carregarDoArquivo(RepositorioProdutorRural repositorioProdutorRural) {
        if (!Files.exists(ARQUIVO_ACEITES)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(ARQUIVO_ACEITES, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }
                String[] partes = linha.split("\\|", -1);
                if (partes.length >= 3) {
                    String emailProdutor = partes[0];
                    LocalDateTime dataHora = LocalDateTime.parse(partes[1], AceiteTermo.FORMATO_PERSISTENCIA_DOMINIO);
                    String versao = partes[2];
                    ProdutorRural produtor = repositorioProdutorRural.buscarProdutorRuralEmail(emailProdutor);
                    if (produtor != null) {
                        AceiteTermo aceite = new AceiteTermo(dataHora, versao, produtor);
                        aceitesRegistrados.add(aceite);
                    }
                }
            }
        } catch (Exception ignored) {
            // Caso haja erro de leitura, mantém a lista em memória
        }
    }

    private void salvarEmArquivo() {
        try {
            if (ARQUIVO_ACEITES.getParent() != null) {
                Files.createDirectories(ARQUIVO_ACEITES.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(
                    ARQUIVO_ACEITES,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING)) {
                for (AceiteTermo a : aceitesRegistrados) {
                    // RN-10: Persistência do Domínio no padrão AAAA-MM-DDTHH:mm:ss
                    String registro = a.getProdutorRural().getEmail() + "|"
                            + a.getDataHoraFormatoPersistencia() + "|"
                            + a.getVersaoTermo();
                    writer.write(registro);
                    writer.newLine();
                }
            }
        } catch (IOException ignored) {
            // Continua operando em memória caso o diretório seja somente leitura
        }
    }
}

