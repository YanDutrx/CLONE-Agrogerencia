package repository;

import model.ConversorData;
import model.ConversorDecimal;
import model.Plantio;
import model.StatusPlantio;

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
 * Repositório responsável pela persistência e consulta de objetos {@link Plantio}.
 *
 * Requisitos atendidos:
 * - RF4.1 a RF4.6 / CU06 / CU07 / CU11 / CU13: Armazenamento da especificação congelada da cultura,
 *   datas de manejo, previsão de colheita, encerramento e sinistro.
 * - RNF2.1 / RNF2.3: Operações com reversão em memória em caso de falha de persistência.
 *
 * Padrões GRASP aplicados:
 * - Pure Fabrication (Invenção Pura): Isola a persistência dos plantios em arquivo texto.
 */
public class RepositorioPlantio {

    private static final Path ARQUIVO_PLANTIOS = Paths.get("dados", "plantios.txt");

    private final List<Plantio> plantiosCadastrados;

    public RepositorioPlantio() {
        this.plantiosCadastrados = new ArrayList<>();
        carregarDoArquivo();
    }

    /**
     * Registra um novo plantio atribuindo código sequencial PLT-XXX.
     */
    public synchronized String registrarPlantio(Plantio plantio) {
        if (plantio == null) {
            return "O plantio não pode ser nulo.";
        }
        if (plantio.getCodigo() == null || plantio.getCodigo().trim().isEmpty()) {
            plantio.setCodigo(gerarProximoCodigo());
        }
        plantiosCadastrados.add(plantio);
        try {
            salvarEmArquivo();
            return null;
        } catch (IOException e) {
            plantiosCadastrados.remove(plantio);
            return "Erro ao persistir plantio (operação revertida): " + e.getMessage();
        }
    }

    /**
     * Atualiza os dados persistidos de um plantio existente.
     */
    public synchronized String atualizarPlantio(Plantio plantio) {
        if (plantio == null) {
            return "O plantio não pode ser nulo.";
        }
        try {
            salvarEmArquivo();
            return null;
        } catch (IOException e) {
            return "Erro ao atualizar plantio na base de dados: " + e.getMessage();
        }
    }

    /**
     * Remove um plantio do repositório (utilizado para rollback atômico em falha de implantação — CU06).
     */
    public synchronized String removerPlantio(Plantio plantio) {
        if (plantio == null) {
            return "O plantio não pode ser nulo.";
        }
        plantiosCadastrados.remove(plantio);
        try {
            salvarEmArquivo();
            return null;
        } catch (IOException e) {
            plantiosCadastrados.add(plantio);
            return "Erro ao remover plantio no rollback: " + e.getMessage();
        }
    }

    public synchronized Plantio buscarPorCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            return null;
        }
        String busca = codigo.trim();
        for (Plantio p : plantiosCadastrados) {
            if (p.getCodigo().equalsIgnoreCase(busca)) {
                return p;
            }
        }
        return null;
    }

    public synchronized List<Plantio> listarPorProdutor(String emailProdutor) {
        List<Plantio> resultado = new ArrayList<>();
        if (emailProdutor == null || emailProdutor.trim().isEmpty()) {
            return resultado;
        }
        String emailNorm = emailProdutor.trim().toLowerCase();
        for (Plantio p : plantiosCadastrados) {
            if (p.getEmailProdutor().equalsIgnoreCase(emailNorm)) {
                resultado.add(p);
            }
        }
        resultado.sort(Comparator.comparing(Plantio::getCodigo));
        return Collections.unmodifiableList(resultado);
    }

    public synchronized List<Plantio> listarAtivosPorProdutor(String emailProdutor) {
        List<Plantio> resultado = new ArrayList<>();
        for (Plantio p : listarPorProdutor(emailProdutor)) {
            if (p.getStatus() == StatusPlantio.EM_ANDAMENTO) {
                resultado.add(p);
            }
        }
        return Collections.unmodifiableList(resultado);
    }

    public synchronized List<Plantio> listarAtivosPorPropriedade(String idPropriedade) {
        List<Plantio> resultado = new ArrayList<>();
        if (idPropriedade == null || idPropriedade.trim().isEmpty()) {
            return resultado;
        }
        for (Plantio p : plantiosCadastrados) {
            if (p.getIdentificadorPropriedade().equalsIgnoreCase(idPropriedade.trim())
                    && p.getStatus() == StatusPlantio.EM_ANDAMENTO) {
                resultado.add(p);
            }
        }
        resultado.sort(Comparator.comparing(Plantio::getCodigo));
        return Collections.unmodifiableList(resultado);
    }

    public synchronized List<Plantio> listarTodos() {
        List<Plantio> copia = new ArrayList<>(plantiosCadastrados);
        copia.sort(Comparator.comparing(Plantio::getCodigo));
        return Collections.unmodifiableList(copia);
    }

    private String gerarProximoCodigo() {
        int maior = 0;
        for (Plantio p : plantiosCadastrados) {
            String cod = p.getCodigo();
            if (cod != null && cod.toUpperCase().startsWith("PLT-")) {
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
        return String.format("PLT-%03d", maior + 1);
    }

    private void carregarDoArquivo() {
        if (!Files.exists(ARQUIVO_PLANTIOS)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(ARQUIVO_PLANTIOS, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }
                String[] partes = linha.split("\\|", -1);
                if (partes.length < 27) {
                    continue;
                }
                try {
                    BigDecimal areaHa = ConversorDecimal.converter(partes[13]);
                    LocalDate dataPlantio = ConversorData.converterIso(partes[14]);
                    LocalDate dataPrevista = ConversorData.converterIso(partes[15]);
                    if (areaHa == null || dataPlantio == null || dataPrevista == null) {
                        continue;
                    }

                    StatusPlantio status;
                    try {
                        status = StatusPlantio.valueOf(partes[16].trim());
                    } catch (IllegalArgumentException e) {
                        status = StatusPlantio.EM_ANDAMENTO;
                    }

                    LocalDate ultRega = ConversorData.converterIso(partes[17]);
                    LocalDate ultAdub = ConversorData.converterIso(partes[18]);
                    LocalDate ultDef = ConversorData.converterIso(partes[19]);
                    LocalDate ultDefReal = ConversorData.converterIso(partes[20]);
                    LocalDate dataColheita = ConversorData.converterIso(partes[21]);
                    BigDecimal volume = ConversorDecimal.converter(partes[22]);
                    BigDecimal receita = ConversorDecimal.converter(partes[23]);
                    Integer tempoCiclo = partes[24].trim().isEmpty() ? null : Integer.parseInt(partes[24].trim());
                    LocalDate dataSinistro = ConversorData.converterIso(partes[25]);
                    BigDecimal percSinistro = ConversorDecimal.converter(partes[26]);

                    Plantio p = new Plantio(
                            partes[0],
                            partes[1],
                            partes[2],
                            partes[3],
                            partes[4],
                            partes[5],
                            partes[6],
                            Integer.parseInt(partes[7].trim()),
                            Integer.parseInt(partes[8].trim()),
                            Integer.parseInt(partes[9].trim()),
                            Integer.parseInt(partes[10].trim()),
                            Integer.parseInt(partes[11].trim()),
                            partes[12],
                            areaHa,
                            dataPlantio,
                            dataPrevista,
                            status,
                            ultRega != null ? ultRega : dataPlantio,
                            ultAdub != null ? ultAdub : dataPlantio,
                            ultDef != null ? ultDef : dataPlantio,
                            ultDefReal,
                            dataColheita,
                            volume,
                            receita,
                            tempoCiclo,
                            dataSinistro,
                            percSinistro
                    );
                    plantiosCadastrados.add(p);
                } catch (Exception ignored) {
                    // Ignora linha corrompida
                }
            }
        } catch (IOException ignored) {
            // Opera em memória caso ocorra erro de leitura inicial
        }
    }

    private void salvarEmArquivo() throws IOException {
        if (ARQUIVO_PLANTIOS.getParent() != null) {
            Files.createDirectories(ARQUIVO_PLANTIOS.getParent());
        }
        try (BufferedWriter writer = Files.newBufferedWriter(
                ARQUIVO_PLANTIOS,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            for (Plantio p : plantiosCadastrados) {
                String registro = String.join("|",
                        sanitizar(p.getCodigo()),
                        sanitizar(p.getIdentificadorPropriedade()),
                        sanitizar(p.getCodigoTalhao()),
                        sanitizar(p.getEmailProdutor()),
                        sanitizar(p.getCodigoCultura()),
                        sanitizar(p.getNomeCultura()),
                        sanitizar(p.getVariedadeCultura()),
                        String.valueOf(p.getCicloMedioDias()),
                        String.valueOf(p.getIntervaloRegaDias()),
                        String.valueOf(p.getIntervaloAdubacaoDias()),
                        String.valueOf(p.getIntervaloDefensivoDias()),
                        String.valueOf(p.getPeriodoCarenciaDefensivoDias()),
                        sanitizar(p.getUnidadeMedidaCultura()),
                        p.getAreaOcupadaHectares().toPlainString(),
                        ConversorData.formatarIso(p.getDataPlantio()),
                        ConversorData.formatarIso(p.getDataPrevistaColheita()),
                        p.getStatus().name(),
                        ConversorData.formatarIso(p.getDataUltimaRega()),
                        ConversorData.formatarIso(p.getDataUltimaAdubacao()),
                        ConversorData.formatarIso(p.getDataUltimoDefensivo()),
                        ConversorData.formatarIso(p.getDataUltimaAplicacaoDefensivoReal()),
                        ConversorData.formatarIso(p.getDataEfetivaColheita()),
                        p.getVolumeColhido() != null ? p.getVolumeColhido().toPlainString() : "",
                        p.getReceitaBruta() != null ? p.getReceitaBruta().toPlainString() : "",
                        p.getTempoRealCicloDias() != null ? String.valueOf(p.getTempoRealCicloDias()) : "",
                        ConversorData.formatarIso(p.getDataEncerramentoSinistro()),
                        p.getPercentualPerdaSinistro() != null ? p.getPercentualPerdaSinistro().toPlainString() : ""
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
