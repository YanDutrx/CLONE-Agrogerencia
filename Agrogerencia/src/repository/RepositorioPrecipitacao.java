package repository;

import model.ConversorData;
import model.ConversorDecimal;
import model.PrecipitacaoPluviometrica;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Repositório responsável pela persistência e consulta dos registros de {@link PrecipitacaoPluviometrica}.
 *
 * Requisitos atendidos:
 * - RF6.5 / RF5.4 / RN-05 / CU10: Registro diário de precipitação por propriedade em mm.
 *
 * Padrões GRASP aplicados:
 * - Pure Fabrication (Invenção Pura): Isola a persistência das chuvas em arquivo texto.
 */
public class RepositorioPrecipitacao {

    private static final Path ARQUIVO_PRECIPITACOES = Paths.get("dados", "precipitacoes.txt");

    private final List<PrecipitacaoPluviometrica> precipitacoesRegistradas;

    public RepositorioPrecipitacao() {
        this.precipitacoesRegistradas = new ArrayList<>();
        carregarDoArquivo();
    }

    /**
     * Registra uma precipitação pluviométrica atribuindo código sequencial CHU-XXX.
     */
    public synchronized String registrarPrecipitacao(PrecipitacaoPluviometrica precipitacao) {
        if (precipitacao == null) {
            return "O registro de precipitação não pode ser nulo.";
        }
        if (precipitacao.getCodigo() == null || precipitacao.getCodigo().trim().isEmpty()) {
            precipitacao.setCodigo(gerarProximoCodigo());
        }
        precipitacoesRegistradas.add(precipitacao);
        try {
            salvarEmArquivo();
            return null;
        } catch (IOException e) {
            precipitacoesRegistradas.remove(precipitacao);
            return "Erro ao salvar registro pluviométrico: " + e.getMessage();
        }
    }

    public synchronized List<PrecipitacaoPluviometrica> listarPorPropriedade(String idPropriedade) {
        List<PrecipitacaoPluviometrica> resultado = new ArrayList<>();
        if (idPropriedade == null || idPropriedade.trim().isEmpty()) {
            return resultado;
        }
        for (PrecipitacaoPluviometrica p : precipitacoesRegistradas) {
            if (p.getIdentificadorPropriedade().equalsIgnoreCase(idPropriedade.trim())) {
                resultado.add(p);
            }
        }
        resultado.sort(Comparator.comparing(PrecipitacaoPluviometrica::getDataPrecipitacao).reversed()
                .thenComparing(PrecipitacaoPluviometrica::getCodigo, Comparator.reverseOrder()));
        return Collections.unmodifiableList(resultado);
    }

    public synchronized List<PrecipitacaoPluviometrica> listarPorPropriedades(Collection<String> idsPropriedades) {
        List<PrecipitacaoPluviometrica> resultado = new ArrayList<>();
        if (idsPropriedades == null || idsPropriedades.isEmpty()) {
            return resultado;
        }
        Set<String> ids = new HashSet<>();
        for (String id : idsPropriedades) {
            if (id != null) {
                ids.add(id.trim().toUpperCase());
            }
        }
        for (PrecipitacaoPluviometrica p : precipitacoesRegistradas) {
            if (ids.contains(p.getIdentificadorPropriedade().toUpperCase())) {
                resultado.add(p);
            }
        }
        return Collections.unmodifiableList(resultado);
    }

    private String gerarProximoCodigo() {
        int maior = 0;
        for (PrecipitacaoPluviometrica p : precipitacoesRegistradas) {
            String cod = p.getCodigo();
            if (cod != null && cod.toUpperCase().startsWith("CHU-")) {
                try {
                    int n = Integer.parseInt(cod.substring(4));
                    if (n > maior) {
                        maior = n;
                    }
                } catch (NumberFormatException ignored) {
                    // Ignora códigos fora do padrão numérico
                }
            }
        }
        return String.format("CHU-%03d", maior + 1);
    }

    private void carregarDoArquivo() {
        if (!Files.exists(ARQUIVO_PRECIPITACOES)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(ARQUIVO_PRECIPITACOES, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }
                String[] partes = linha.split("\\|", -1);
                if (partes.length < 4) {
                    continue;
                }
                try {
                    LocalDate data = ConversorData.converterIso(partes[2]);
                    BigDecimal volume = ConversorDecimal.converter(partes[3]);
                    if (data == null || volume == null || volume.compareTo(BigDecimal.ZERO) <= 0) {
                        continue;
                    }
                    PrecipitacaoPluviometrica p = new PrecipitacaoPluviometrica(partes[1], data, volume);
                    p.setCodigo(partes[0]);
                    precipitacoesRegistradas.add(p);
                } catch (Exception ignored) {
                    // Ignora linha corrompida
                }
            }
        } catch (IOException ignored) {
            // Opera em memória caso ocorra erro de leitura inicial
        }
    }

    private void salvarEmArquivo() throws IOException {
        if (ARQUIVO_PRECIPITACOES.getParent() != null) {
            Files.createDirectories(ARQUIVO_PRECIPITACOES.getParent());
        }
        try (BufferedWriter writer = Files.newBufferedWriter(
                ARQUIVO_PRECIPITACOES,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            for (PrecipitacaoPluviometrica p : precipitacoesRegistradas) {
                String registro = String.join("|",
                        sanitizar(p.getCodigo()),
                        sanitizar(p.getIdentificadorPropriedade()),
                        ConversorData.formatarIso(p.getDataPrecipitacao()),
                        p.getVolumeMm().toPlainString()
                );
                writer.write(registro);
                writer.newLine();
            }
        }
    }

    private String sanitizar(String valor) {
        return valor == null ? "" : valor.replace("|", " ").replace("\n", " ").replace("\r", "");
    }
}
