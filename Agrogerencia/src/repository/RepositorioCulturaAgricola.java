package repository;

import model.CulturaAgricola;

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
import java.util.Comparator;
import java.util.List;

/**
 * Repositório responsável pela manutenção e persistência do catálogo de {@link CulturaAgricola}.
 *
 * Requisitos atendidos:
 * - RF3.1 / RF3.2 / Apêndice 4.1: Pré-carrega as 6 culturas de referência (CUL-01 a CUL-06).
 * - RF3.5: Garante a unicidade da combinação composta Nome da Cultura + Variedade.
 *
 * Padrões GRASP aplicados:
 * - Pure Fabrication (Invenção Pura): Isola a persistência do catálogo de culturas agrícolas.
 */
public class RepositorioCulturaAgricola {

    private static final Path ARQUIVO_CULTURAS = Paths.get("dados", "culturas_agricolas.txt");

    private final List<CulturaAgricola> culturasCadastradas;

    public RepositorioCulturaAgricola() {
        this.culturasCadastradas = new ArrayList<>();
        carregarOuInicializarCatalogo();
    }

    /**
     * Verifica duplicidade da combinação composta Nome + Variedade (CU05 - 1.2.1.1 / RF3.5).
     */
    public synchronized String verificarDuplicidade(String nome, String variedade) {
        String nomeNorm = nome != null ? nome.trim() : "";
        String variedadeNorm = variedade != null ? variedade.trim() : "";

        for (CulturaAgricola c : culturasCadastradas) {
            if (c.getNome().equalsIgnoreCase(nomeNorm)
                    && c.getVariedade().equalsIgnoreCase(variedadeNorm)) {
                return "Já existe uma cultura cadastrada com o nome '" + nomeNorm
                        + "' e variedade '" + variedadeNorm + "' (RF3.5).";
            }
        }
        return null;
    }

    /**
     * Registra uma nova cultura no catálogo atribuindo o próximo código CUL-XX (CU05 - 1.2.3).
     */
    public synchronized String registrarCultura(CulturaAgricola culturaAgricola) {
        if (culturaAgricola == null) {
            return "A cultura agrícola não pode ser nula.";
        }
        String erroDuplicidade = verificarDuplicidade(culturaAgricola.getNome(), culturaAgricola.getVariedade());
        if (erroDuplicidade != null) {
            return erroDuplicidade;
        }
        if (culturaAgricola.getCodigo() == null || culturaAgricola.getCodigo().trim().isEmpty()) {
            culturaAgricola.setCodigo(gerarProximoCodigo());
        }
        culturasCadastradas.add(culturaAgricola);
        try {
            salvarEmArquivo();
            return null;
        } catch (IOException e) {
            culturasCadastradas.remove(culturaAgricola);
            return "Não foi possível salvar a cultura no catálogo: " + e.getMessage();
        }
    }

    /**
     * Busca uma cultura pela combinação composta Nome + Variedade (CU05 - editarCultura - 1.2.2).
     */
    public synchronized CulturaAgricola buscarCultura(String nome, String variedade) {
        if (nome == null || variedade == null) {
            return null;
        }
        String nomeNorm = nome.trim();
        String varNorm = variedade.trim();
        for (CulturaAgricola c : culturasCadastradas) {
            if (c.getNome().equalsIgnoreCase(nomeNorm)
                    && c.getVariedade().equalsIgnoreCase(varNorm)) {
                return c;
            }
        }
        return null;
    }

    /**
     * Persiste a atualização dos parâmetros agronômicos de uma cultura existente (CU05 - editarCultura - 1.2.4).
     */
    public synchronized String atualizarCultura(CulturaAgricola culturaAgricola) {
        if (culturaAgricola == null) {
            return "Cultura agrícola inválida para atualização.";
        }
        try {
            salvarEmArquivo();
            return null;
        } catch (IOException e) {
            return "Não foi possível atualizar a cultura no catálogo: " + e.getMessage();
        }
    }

    /**
     * Retorna todas as culturas cadastradas ordenadas pelo código (CU05 - 1.2.4 / 1.1.1).
     */
    public synchronized List<CulturaAgricola> buscarCulturas() {
        List<CulturaAgricola> copia = new ArrayList<>(culturasCadastradas);
        copia.sort(Comparator.comparing(CulturaAgricola::getCodigo));
        return Collections.unmodifiableList(copia);
    }

    private String gerarProximoCodigo() {
        int maior = 0;
        for (CulturaAgricola c : culturasCadastradas) {
            String codigo = c.getCodigo();
            if (codigo != null && codigo.toUpperCase().startsWith("CUL-")) {
                try {
                    int n = Integer.parseInt(codigo.substring(4));
                    if (n > maior) {
                        maior = n;
                    }
                } catch (NumberFormatException ignored) {
                    // Ignora códigos fora do padrão numérico
                }
            }
        }
        return String.format("CUL-%02d", maior + 1);
    }

    private void carregarOuInicializarCatalogo() {
        if (Files.exists(ARQUIVO_CULTURAS)) {
            carregarDoArquivo();
        }
        if (culturasCadastradas.isEmpty()) {
            carregarCatalogoReferencia();
            try {
                salvarEmArquivo();
            } catch (IOException ignored) {
                // Mantém o catálogo de referência em memória caso o diretório seja somente leitura
            }
        }
    }

    /**
     * Pré-carrega o catálogo padrão definido no Apêndice 4.1 do Documento de Requisitos (RF3.2).
     */
    private void carregarCatalogoReferencia() {
        adicionarReferencia("CUL-01", "Milho", "Híbrido", 130, 4, 30, 25, 20, "Sacas (60 kg)");
        adicionarReferencia("CUL-02", "Soja", "Convencional", 115, 5, 35, 20, 21, "Sacas (60 kg)");
        adicionarReferencia("CUL-03", "Tomate", "Mesa", 90, 2, 14, 10, 7, "Caixas (20 kg)");
        adicionarReferencia("CUL-04", "Alface", "Crespa", 45, 1, 10, 12, 5, "Caixas / Dúzias");
        adicionarReferencia("CUL-05", "Feijão", "Carioca", 80, 3, 20, 15, 14, "Sacas (60 kg)");
        adicionarReferencia("CUL-06", "Mandioca", "de Mesa", 300, 10, 60, 45, 30, "Toneladas");
    }

    private void adicionarReferencia(
            String codigo,
            String nome,
            String variedade,
            int ciclo,
            int rega,
            int adubacao,
            int defensivo,
            int carencia,
            String unidade) {
        CulturaAgricola cultura = new CulturaAgricola(
                nome, variedade, ciclo, rega, adubacao, defensivo, carencia, unidade);
        cultura.setCodigo(codigo);
        cultura.setReferencia(true);
        culturasCadastradas.add(cultura);
    }

    private void carregarDoArquivo() {
        try (BufferedReader reader = Files.newBufferedReader(ARQUIVO_CULTURAS, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }
                String[] partes = linha.split("\\|", -1);
                if (partes.length >= 10) {
                    try {
                        CulturaAgricola c = new CulturaAgricola(
                                partes[1],
                                partes[2],
                                Integer.parseInt(partes[3].trim()),
                                Integer.parseInt(partes[4].trim()),
                                Integer.parseInt(partes[5].trim()),
                                Integer.parseInt(partes[6].trim()),
                                Integer.parseInt(partes[7].trim()),
                                partes[8]
                        );
                        c.setCodigo(partes[0]);
                        c.setReferencia(Boolean.parseBoolean(partes[9].trim()));
                        culturasCadastradas.add(c);
                    } catch (NumberFormatException ignored) {
                        // Ignora linha corrompida
                    }
                }
            }
        } catch (IOException ignored) {
            // Caso haja erro de leitura, o catálogo de referência será carregado em memória
        }
    }

    private void salvarEmArquivo() throws IOException {
        if (ARQUIVO_CULTURAS.getParent() != null) {
            Files.createDirectories(ARQUIVO_CULTURAS.getParent());
        }
        try (BufferedWriter writer = Files.newBufferedWriter(
                ARQUIVO_CULTURAS,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            for (CulturaAgricola c : culturasCadastradas) {
                String registro = sanitizar(c.getCodigo()) + "|"
                        + sanitizar(c.getNome()) + "|"
                        + sanitizar(c.getVariedade()) + "|"
                        + c.getCicloMedio() + "|"
                        + c.getIntervaloPadrao() + "|"
                        + c.getIntervaloAdubacao() + "|"
                        + c.getIntervaloDefensivo() + "|"
                        + c.getPeriodoCarenciaDefensivo() + "|"
                        + sanitizar(c.getUnidadeMedida()) + "|"
                        + c.isReferencia();
                writer.write(registro);
                writer.newLine();
            }
        }
    }

    private String sanitizar(String valor) {
        return valor == null ? "" : valor.replace("|", " ").replace("\n", " ").replace("\r", "");
    }
}
