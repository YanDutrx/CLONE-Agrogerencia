package repository;

import model.ConversorDecimal;
import model.EstadoTalhao;
import model.PropriedadeRural;
import model.Talhao;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

/**
 * Repositório responsável pela persistência atômica de {@link Talhao} vinculados às propriedades rurais.
 *
 * Requisitos atendidos:
 * - RF2.4 / RF2.5 / RF2.8 / RN-12: Persistência de talhões com área em hectares e estado operacional.
 * - RNF2.1 / RNF2.3: Operações com rollback em memória caso ocorra falha de persistência.
 *
 * Padrões GRASP aplicados:
 * - Pure Fabrication (Invenção Pura): Isola a persistência dos talhões em arquivo texto.
 */
public class RepositorioTalhao {

    private static final Path ARQUIVO_TALHOES = Paths.get("dados", "talhoes.txt");

    private final RepositorioPropriedadeRural repositorioPropriedadeRural;

    public RepositorioTalhao(RepositorioPropriedadeRural repositorioPropriedadeRural) {
        this.repositorioPropriedadeRural = repositorioPropriedadeRural;
        carregarDoArquivo();
    }

    /**
     * Registra um novo talhão na propriedade e persiste em arquivo (DSS04 - 1.2.6).
     * Em caso de falha na gravação, reverte a adição em memória.
     */
    public synchronized String registrarTalhao(Talhao talhao, PropriedadeRural propriedadeRural) {
        if (talhao == null || propriedadeRural == null) {
            return "Talhão e propriedade são obrigatórios para o registro.";
        }
        propriedadeRural.adicionarTalhao(talhao);
        try {
            salvarEmArquivo();
            return null;
        } catch (IOException e) {
            propriedadeRural.removerTalhao(talhao);
            return "Erro ao persistir talhão (alterações revertidas): " + e.getMessage();
        }
    }

    /**
     * Persiste a atualização de dados ou estado de um talhão (DSS04.1 - 1.2.6 / DSS04.2 - 1.1.5 / DSS04.4 - 1.1.5).
     */
    public synchronized String atualizarTalhao(Talhao talhao, PropriedadeRural propriedadeRural) {
        if (talhao == null || propriedadeRural == null) {
            return "Talhão e propriedade são obrigatórios para atualização.";
        }
        try {
            salvarEmArquivo();
            return null;
        } catch (IOException e) {
            return "Erro ao atualizar talhão na base de dados: " + e.getMessage();
        }
    }

    /**
     * Remove fisicamente um talhão sem histórico de plantios (DSS04.3).
     * Em caso de falha na gravação, reverte a remoção em memória.
     */
    public synchronized String removerTalhao(Talhao talhao, PropriedadeRural propriedadeRural) {
        if (talhao == null || propriedadeRural == null) {
            return "Talhão e propriedade são obrigatórios para exclusão.";
        }
        propriedadeRural.removerTalhao(talhao);
        try {
            salvarEmArquivo();
            return null;
        } catch (IOException e) {
            propriedadeRural.adicionarTalhao(talhao);
            return "Erro ao excluir talhão (alterações revertidas): " + e.getMessage();
        }
    }

    private void carregarDoArquivo() {
        if (repositorioPropriedadeRural == null || !Files.exists(ARQUIVO_TALHOES)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(ARQUIVO_TALHOES, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }
                String[] partes = linha.split("\\|", -1);
                if (partes.length >= 6) {
                    String idProp = partes[0];
                    PropriedadeRural prop = repositorioPropriedadeRural.buscarPropriedadeRural(idProp);
                    if (prop == null) {
                        continue;
                    }
                    BigDecimal areaHa = ConversorDecimal.converter(partes[3]);
                    if (areaHa == null || areaHa.compareTo(BigDecimal.ZERO) <= 0) {
                        continue;
                    }
                    EstadoTalhao estado;
                    try {
                        estado = EstadoTalhao.valueOf(partes[4].trim());
                    } catch (IllegalArgumentException e) {
                        estado = EstadoTalhao.DISPONIVEL;
                    }
                    int qtdPlantios = 0;
                    try {
                        qtdPlantios = Integer.parseInt(partes[5].trim());
                    } catch (NumberFormatException ignored) {
                        qtdPlantios = 0;
                    }

                    Talhao talhao = new Talhao(partes[1], partes[2], areaHa, estado);
                    talhao.setQuantidadePlantiosVinculados(qtdPlantios);
                    prop.adicionarTalhao(talhao);
                }
            }
        } catch (IOException ignored) {
            // Opera em memória caso haja erro de leitura inicial
        }
    }

    private void salvarEmArquivo() throws IOException {
        if (ARQUIVO_TALHOES.getParent() != null) {
            Files.createDirectories(ARQUIVO_TALHOES.getParent());
        }
        try (BufferedWriter writer = Files.newBufferedWriter(
                ARQUIVO_TALHOES,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            for (PropriedadeRural prop : repositorioPropriedadeRural.listarTodas()) {
                for (Talhao t : prop.obterTalhoes()) {
                    String registro = sanitizar(prop.getIdentificador()) + "|"
                            + sanitizar(t.getCodigo()) + "|"
                            + sanitizar(t.getDescricao()) + "|"
                            + t.getAreaHectares().toPlainString() + "|"
                            + t.getEstado().name() + "|"
                            + t.getQuantidadePlantiosVinculados();
                    writer.write(registro);
                    writer.newLine();
                }
            }
        }
    }

    private String sanitizar(String valor) {
        return valor == null ? "" : valor.replace("|", " ").replace("\n", " ").replace("\r", "");
    }
}
