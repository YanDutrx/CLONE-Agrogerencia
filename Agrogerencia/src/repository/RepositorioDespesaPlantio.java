package repository;

import model.CategoriaDespesa;
import model.ConversorData;
import model.ConversorDecimal;
import model.DespesaPlantio;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Repositório responsável pela persistência e soma acumulada de {@link DespesaPlantio}.
 *
 * Requisitos atendidos:
 * - RF7.1 / RF7.2 / F-07 / RN-08 / CU12: Lançamento de despesas e cálculo exato do custo acumulado.
 *
 * Padrões GRASP aplicados:
 * - Pure Fabrication (Invenção Pura): Isola a persistência das despesas em arquivo texto.
 */
public class RepositorioDespesaPlantio {

    private static final Path ARQUIVO_DESPESAS = Paths.get("dados", "despesas_plantio.txt");

    private final List<DespesaPlantio> despesasRegistradas;

    public RepositorioDespesaPlantio() {
        this.despesasRegistradas = new ArrayList<>();
        carregarDoArquivo();
    }

    /**
     * Registra uma nova despesa de plantio atribuindo código sequencial DSP-XXX.
     */
    public synchronized String registrarDespesa(DespesaPlantio despesa) {
        if (despesa == null) {
            return "A despesa não pode ser nula.";
        }
        if (despesa.getCodigo() == null || despesa.getCodigo().trim().isEmpty()) {
            despesa.setCodigo(gerarProximoCodigo());
        }
        despesasRegistradas.add(despesa);
        try {
            salvarEmArquivo();
            return null;
        } catch (IOException e) {
            despesasRegistradas.remove(despesa);
            return "Erro ao registrar despesa: " + e.getMessage();
        }
    }

    /**
     * Lista as despesas de um plantio ordenadas da mais recente para a mais antiga.
     */
    public synchronized List<DespesaPlantio> listarPorPlantio(String codigoPlantio) {
        List<DespesaPlantio> resultado = new ArrayList<>();
        if (codigoPlantio == null || codigoPlantio.trim().isEmpty()) {
            return resultado;
        }
        for (DespesaPlantio d : despesasRegistradas) {
            if (d.getCodigoPlantio().equalsIgnoreCase(codigoPlantio.trim())) {
                resultado.add(d);
            }
        }
        resultado.sort(Comparator.comparing(DespesaPlantio::getDataDespesa).reversed()
                .thenComparing(DespesaPlantio::getCodigo, Comparator.reverseOrder()));
        return Collections.unmodifiableList(resultado);
    }

    /**
     * Calcula o Custo Acumulado Total do Plantio (F-07 / RN-08) com precisão intermediária de 4 casas.
     */
    public synchronized BigDecimal calcularCustoTotalPlantio(String codigoPlantio) {
        BigDecimal soma = BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
        if (codigoPlantio == null || codigoPlantio.trim().isEmpty()) {
            return soma.setScale(2, RoundingMode.HALF_UP);
        }
        for (DespesaPlantio d : despesasRegistradas) {
            if (d.getCodigoPlantio().equalsIgnoreCase(codigoPlantio.trim())) {
                soma = soma.add(d.getValorReais().setScale(4, RoundingMode.HALF_UP));
            }
        }
        return soma.setScale(2, RoundingMode.HALF_UP);
    }

    private String gerarProximoCodigo() {
        int maior = 0;
        for (DespesaPlantio d : despesasRegistradas) {
            String cod = d.getCodigo();
            if (cod != null && cod.toUpperCase().startsWith("DSP-")) {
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
        return String.format("DSP-%03d", maior + 1);
    }

    private void carregarDoArquivo() {
        if (!Files.exists(ARQUIVO_DESPESAS)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(ARQUIVO_DESPESAS, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }
                String[] partes = linha.split("\\|", -1);
                if (partes.length < 6) {
                    continue;
                }
                try {
                    LocalDate data = ConversorData.converterIso(partes[2]);
                    CategoriaDespesa categoria = CategoriaDespesa.valueOf(partes[3].trim());
                    BigDecimal valor = ConversorDecimal.converter(partes[5]);
                    if (data == null || valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
                        continue;
                    }
                    DespesaPlantio d = new DespesaPlantio(partes[1], data, categoria, partes[4], valor);
                    d.setCodigo(partes[0]);
                    despesasRegistradas.add(d);
                } catch (Exception ignored) {
                    // Ignora linha corrompida
                }
            }
        } catch (IOException ignored) {
            // Opera em memória caso ocorra erro de leitura inicial
        }
    }

    private void salvarEmArquivo() throws IOException {
        if (ARQUIVO_DESPESAS.getParent() != null) {
            Files.createDirectories(ARQUIVO_DESPESAS.getParent());
        }
        try (BufferedWriter writer = Files.newBufferedWriter(
                ARQUIVO_DESPESAS,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            for (DespesaPlantio d : despesasRegistradas) {
                String registro = String.join("|",
                        sanitizar(d.getCodigo()),
                        sanitizar(d.getCodigoPlantio()),
                        ConversorData.formatarIso(d.getDataDespesa()),
                        d.getCategoria().name(),
                        sanitizar(d.getDescricao()),
                        d.getValorReais().toPlainString()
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
