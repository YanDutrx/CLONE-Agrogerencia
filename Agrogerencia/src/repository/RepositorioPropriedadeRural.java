package repository;

import model.ConversorDecimal;
import model.PropriedadeRural;
import model.UnidadeMedidaArea;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Repositório responsável pela persistência e consulta de objetos {@link PropriedadeRural}.
 *
 * Requisitos atendidos:
 * - RF2.1 / RF2.2 / RF2.3: Armazenamento da propriedade com área territorial normalizada em hectares (BigDecimal).
 * - RNF2.1 / RNF2.3: Persistência consistente com rollback em falha de gravação.
 *
 * Padrões GRASP aplicados:
 * - Pure Fabrication (Invenção Pura): Isola o armazenamento em arquivo texto, mantendo baixo acoplamento.
 */
public class RepositorioPropriedadeRural {

    private static final Path ARQUIVO_PROPRIEDADES = Paths.get("dados", "propriedades_rurais.txt");

    private final List<PropriedadeRural> propriedadesCadastradas;

    public RepositorioPropriedadeRural() {
        this.propriedadesCadastradas = new ArrayList<>();
        carregarDoArquivo();
    }

    /**
     * Verifica duplicidade de propriedade pelo nome no mesmo município/UF para o produtor rural.
     */
    public synchronized String verificarDuplicidade(String nome, String municipio, String uf, String emailProdutor) {
        String nomeNorm = nome != null ? nome.trim() : "";
        String munNorm = municipio != null ? municipio.trim() : "";
        String ufNorm = uf != null ? uf.trim() : "";
        String emailNorm = emailProdutor != null ? emailProdutor.trim() : "";

        for (PropriedadeRural p : propriedadesCadastradas) {
            boolean mesmoProdutor = emailNorm.isEmpty() || p.getEmailProdutor().equalsIgnoreCase(emailNorm);
            if (mesmoProdutor
                    && p.getNome().equalsIgnoreCase(nomeNorm)
                    && p.getMunicipio().equalsIgnoreCase(munNorm)
                    && p.getUf().equalsIgnoreCase(ufNorm)) {
                return "Propriedade já cadastrada para este produtor neste município/UF.";
            }
        }
        return null;
    }

    /**
     * Registra uma nova {@link PropriedadeRural} gerando seu identificador sequencial PROP-XXX (DSS03 - 1.2.4).
     *
     * @param propriedadeRural Instância a ser persistida
     * @return {@code null} em caso de sucesso; ou mensagem de erro caso ocorra falha.
     */
    public synchronized String registrarPropriedade(PropriedadeRural propriedadeRural) {
        if (propriedadeRural == null) {
            return "A propriedade rural não pode ser nula.";
        }
        String erroDuplicidade = verificarDuplicidade(
                propriedadeRural.getNome(),
                propriedadeRural.getMunicipio(),
                propriedadeRural.getUf(),
                propriedadeRural.getEmailProdutor()
        );
        if (erroDuplicidade != null) {
            return erroDuplicidade;
        }

        if (propriedadeRural.getIdentificador() == null || propriedadeRural.getIdentificador().trim().isEmpty()) {
            propriedadeRural.setIdentificador(gerarProximoIdentificador());
        }

        propriedadesCadastradas.add(propriedadeRural);
        try {
            salvarEmArquivo();
            return null;
        } catch (IOException e) {
            propriedadesCadastradas.remove(propriedadeRural);
            return "Erro ao persistir propriedade rural: " + e.getMessage();
        }
    }

    /**
     * Busca uma propriedade rural pelo seu identificador único (DSS04 - 1.1.1 / 1.2.2).
     */
    public synchronized PropriedadeRural buscarPropriedadeRural(String identificador) {
        if (identificador == null || identificador.trim().isEmpty()) {
            return null;
        }
        String busca = identificador.trim();
        for (PropriedadeRural p : propriedadesCadastradas) {
            if (p.getIdentificador().equalsIgnoreCase(busca)) {
                return p;
            }
        }
        return null;
    }

    /**
     * Retorna as propriedades pertencentes ao produtor rural informado.
     */
    public synchronized List<PropriedadeRural> buscarPropriedadesPorProdutor(String emailProdutor) {
        List<PropriedadeRural> resultado = new ArrayList<>();
        if (emailProdutor == null || emailProdutor.trim().isEmpty()) {
            return resultado;
        }
        String emailNorm = emailProdutor.trim().toLowerCase();
        for (PropriedadeRural p : propriedadesCadastradas) {
            if (p.getEmailProdutor().equalsIgnoreCase(emailNorm)) {
                resultado.add(p);
            }
        }
        return Collections.unmodifiableList(resultado);
    }

    public synchronized List<PropriedadeRural> listarTodas() {
        return Collections.unmodifiableList(new ArrayList<>(propriedadesCadastradas));
    }

    private String gerarProximoIdentificador() {
        int maior = 0;
        for (PropriedadeRural p : propriedadesCadastradas) {
            String id = p.getIdentificador();
            if (id != null && id.toUpperCase().startsWith("PROP-")) {
                try {
                    int n = Integer.parseInt(id.substring(5));
                    if (n > maior) {
                        maior = n;
                    }
                } catch (NumberFormatException ignored) {
                    // Ignora identificadores fora do padrão numérico
                }
            }
        }
        return String.format("PROP-%03d", maior + 1);
    }

    private void carregarDoArquivo() {
        if (!Files.exists(ARQUIVO_PROPRIEDADES)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(ARQUIVO_PROPRIEDADES, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }
                String[] partes = linha.split("\\|", -1);
                if (partes.length >= 7) {
                    BigDecimal areaHa = ConversorDecimal.converter(partes[6]);
                    if (areaHa == null || areaHa.compareTo(BigDecimal.ZERO) <= 0) {
                        continue;
                    }
                    PropriedadeRural p = new PropriedadeRural(
                            partes[2],
                            partes[3],
                            partes[4],
                            partes[5],
                            areaHa,
                            UnidadeMedidaArea.HECTARE
                    );
                    p.setIdentificador(partes[0]);
                    p.setEmailProdutor(partes[1]);
                    propriedadesCadastradas.add(p);
                }
            }
        } catch (IOException ignored) {
            // Opera em memória caso ocorra erro de leitura inicial
        }
    }

    private void salvarEmArquivo() throws IOException {
        if (ARQUIVO_PROPRIEDADES.getParent() != null) {
            Files.createDirectories(ARQUIVO_PROPRIEDADES.getParent());
        }
        try (BufferedWriter writer = Files.newBufferedWriter(
                ARQUIVO_PROPRIEDADES,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            for (PropriedadeRural p : propriedadesCadastradas) {
                String registro = sanitizar(p.getIdentificador()) + "|"
                        + sanitizar(p.getEmailProdutor()) + "|"
                        + sanitizar(p.getNome()) + "|"
                        + sanitizar(p.getEndereco()) + "|"
                        + sanitizar(p.getMunicipio()) + "|"
                        + sanitizar(p.getUf()) + "|"
                        + p.getAreaTotalHectares().toPlainString();
                writer.write(registro);
                writer.newLine();
            }
        }
    }

    private String sanitizar(String valor) {
        return valor == null ? "" : valor.replace("|", " ").replace("\n", " ").replace("\r", "");
    }
}
