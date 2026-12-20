package repository;

import model.ConversorData;
import model.ConversorDecimal;
import model.ManejoAgricola;
import model.TipoManejo;
import model.UnidadeInsumo;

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
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Repositório responsável pela persistência e consulta do histórico de {@link ManejoAgricola}.
 *
 * Requisitos atendidos:
 * - RF6.1 / RF6.4 / RF7.5 / CU09 / CU13: Histórico rastreável de manejos por plantio e consulta
 *   da última aplicação de defensivo agrícola para conferência de carência.
 *
 * Padrões GRASP aplicados:
 * - Pure Fabrication (Invenção Pura): Isola a persistência dos manejos em arquivo texto.
 */
public class RepositorioManejoAgricola {

    private static final Path ARQUIVO_MANEJOS = Paths.get("dados", "manejos_agricolas.txt");

    private final List<ManejoAgricola> manejosRegistrados;

    public RepositorioManejoAgricola() {
        this.manejosRegistrados = new ArrayList<>();
        carregarDoArquivo();
    }

    /**
     * Registra uma intervenção de manejo gerando código sequencial MAN-XXX.
     */
    public synchronized String registrarManejo(ManejoAgricola manejo) {
        if (manejo == null) {
            return "O registro de manejo não pode ser nulo.";
        }
        if (manejo.getCodigo() == null || manejo.getCodigo().trim().isEmpty()) {
            manejo.setCodigo(gerarProximoCodigo());
        }
        manejosRegistrados.add(manejo);
        try {
            salvarEmArquivo();
            return null;
        } catch (IOException e) {
            manejosRegistrados.remove(manejo);
            return "Erro ao persistir manejo agrícola (operação revertida): " + e.getMessage();
        }
    }

    /**
     * Remove um manejo do histórico (utilizado apenas para rollback atômico em falha — CU09 linha 5e).
     */
    public synchronized String removerManejo(ManejoAgricola manejo) {
        if (manejo == null) {
            return "O registro de manejo não pode ser nulo.";
        }
        manejosRegistrados.remove(manejo);
        try {
            salvarEmArquivo();
            return null;
        } catch (IOException e) {
            manejosRegistrados.add(manejo);
            return "Erro ao reverter manejo no rollback: " + e.getMessage();
        }
    }

    /**
     * Lista o histórico rastreável de manejos de um plantio ordenado da data mais recente para a mais antiga.
     */
    public synchronized List<ManejoAgricola> listarPorPlantio(String codigoPlantio) {
        List<ManejoAgricola> resultado = new ArrayList<>();
        if (codigoPlantio == null || codigoPlantio.trim().isEmpty()) {
            return resultado;
        }
        for (ManejoAgricola m : manejosRegistrados) {
            if (m.getCodigoPlantio().equalsIgnoreCase(codigoPlantio.trim())) {
                resultado.add(m);
            }
        }
        resultado.sort(Comparator.comparing(ManejoAgricola::getDataExecucao).reversed()
                .thenComparing(ManejoAgricola::getCodigo, Comparator.reverseOrder()));
        return Collections.unmodifiableList(resultado);
    }

    /**
     * Retorna a maior data de execução registrada para o plantio e tipo de manejo informados.
     */
    public synchronized LocalDate buscarUltimaDataPorTipo(String codigoPlantio, TipoManejo tipo) {
        if (codigoPlantio == null || tipo == null) {
            return null;
        }
        LocalDate maior = null;
        for (ManejoAgricola m : manejosRegistrados) {
            if (m.getCodigoPlantio().equalsIgnoreCase(codigoPlantio.trim()) && m.getTipoAcao() == tipo) {
                if (maior == null || m.getDataExecucao().isAfter(maior)) {
                    maior = m.getDataExecucao();
                }
            }
        }
        return maior;
    }

    private String gerarProximoCodigo() {
        int maior = 0;
        for (ManejoAgricola m : manejosRegistrados) {
            String cod = m.getCodigo();
            if (cod != null && cod.toUpperCase().startsWith("MAN-")) {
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
        return String.format("MAN-%03d", maior + 1);
    }

    private void carregarDoArquivo() {
        if (!Files.exists(ARQUIVO_MANEJOS)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(ARQUIVO_MANEJOS, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }
                String[] partes = linha.split("\\|", -1);
                if (partes.length < 7) {
                    continue;
                }
                try {
                    TipoManejo tipo = TipoManejo.valueOf(partes[2].trim());
                    LocalDate data = ConversorData.converterIso(partes[3]);
                    UnidadeInsumo unidade = UnidadeInsumo.valueOf(partes[5].trim());
                    BigDecimal qtd = ConversorDecimal.converter(partes[6]);
                    if (data == null || qtd == null || qtd.compareTo(BigDecimal.ZERO) <= 0) {
                        continue;
                    }
                    ManejoAgricola m = new ManejoAgricola(partes[1], tipo, data, partes[4], unidade, qtd);
                    m.setCodigo(partes[0]);
                    manejosRegistrados.add(m);
                } catch (Exception ignored) {
                    // Ignora linha corrompida
                }
            }
        } catch (IOException ignored) {
            // Opera em memória caso ocorra erro de leitura inicial
        }
    }

    private void salvarEmArquivo() throws IOException {
        if (ARQUIVO_MANEJOS.getParent() != null) {
            Files.createDirectories(ARQUIVO_MANEJOS.getParent());
        }
        try (BufferedWriter writer = Files.newBufferedWriter(
                ARQUIVO_MANEJOS,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            for (ManejoAgricola m : manejosRegistrados) {
                String registro = String.join("|",
                        sanitizar(m.getCodigo()),
                        sanitizar(m.getCodigoPlantio()),
                        m.getTipoAcao().name(),
                        ConversorData.formatarIso(m.getDataExecucao()),
                        sanitizar(m.getInsumoUtilizado()),
                        m.getUnidadeMedida().name(),
                        m.getQuantidadeAplicada().toPlainString()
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
