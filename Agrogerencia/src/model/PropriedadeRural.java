package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Classe de domínio que representa uma Propriedade Rural pertencente ao Produtor Rural.
 *
 * Requisitos atendidos:
 * - RF2.1 / RF2.2 / RF2.3: Denominação, endereço, município, UF e área total em hectares (1 alq = 2,42 ha).
 * - RF2.4 / RN-12: Subdivisão em múltiplos talhões com código sequencial TAL-XX.
 * - RF2.5 / RF2.6 / RN-01 / F-02: Validação de capacidade territorial e cálculo de área remanescente.
 * - RN-08 / RNF2.2: Precisão decimal exata com BigDecimal (4 casas intermediárias, 2 casas na persistência, HALF_UP).
 *
 * Padrões GRASP aplicados:
 * - Information Expert (Especialista na Informação): Detém a área total e a coleção de talhões,
 *   calculando área ocupada/remanescente, validando capacidade territorial e gerando códigos TAL-XX.
 * - Creator (Criador): Instancia objetos {@link Talhao} agregados à propriedade.
 */
public class PropriedadeRural {

    public static final BigDecimal FATOR_ALQUEIRE_PAULISTA = new BigDecimal("2.42");

    public static final List<String> UFS_VALIDAS = List.of(
            "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO",
            "MA", "MT", "MS", "MG", "PA", "PB", "PR", "PE", "PI",
            "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO"
    );

    private String identificador;
    private String emailProdutor;
    private String nome;
    private String endereco;
    private String municipio;
    private String uf;
    private BigDecimal areaTotalHectares;
    private final List<Talhao> talhoes;

    /**
     * Construtor conforme especificado no Diagrama de Colaboração DSS03 (1.2.3).
     * Converte automaticamente a área para hectares quando informada em Alqueires Paulistas.
     */
    public PropriedadeRural(
            String nome,
            String endereco,
            String municipio,
            String uf,
            BigDecimal areaTotal,
            UnidadeMedidaArea unidadeDeMedida) {

        this.nome = nome != null ? nome.trim() : "";
        this.endereco = endereco != null ? endereco.trim() : "";
        this.municipio = municipio != null ? municipio.trim() : "";
        this.uf = uf != null ? uf.trim().toUpperCase() : "";

        BigDecimal areaIntermediaria = converteArea(areaTotal, unidadeDeMedida);
        this.areaTotalHectares = areaIntermediaria.setScale(2, RoundingMode.HALF_UP);
        this.talhoes = new ArrayList<>();
    }

    /**
     * Converte uma área para hectares com precisão intermediária de 4 casas decimais (F-01 / RN-08 / RNF2.2).
     *
     * @param area            Dimensão informada
     * @param unidadeDeMedida Unidade original (ha ou alq)
     * @return Área em hectares com escala 4 e arredondamento HALF_UP
     */
    public static BigDecimal converteArea(BigDecimal area, UnidadeMedidaArea unidadeDeMedida) {
        if (area == null) {
            return BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
        }
        if (unidadeDeMedida == UnidadeMedidaArea.ALQUEIRE_PAULISTA) {
            return area.multiply(FATOR_ALQUEIRE_PAULISTA).setScale(4, RoundingMode.HALF_UP);
        }
        return area.setScale(4, RoundingMode.HALF_UP);
    }

    /**
     * Retorna os talhões da propriedade ordenados pelo código TAL-XX (DSS04 - 1.1.2).
     */
    public List<Talhao> obterTalhoes() {
        List<Talhao> copia = new ArrayList<>(talhoes);
        copia.sort(Comparator.comparing(Talhao::getCodigo));
        return Collections.unmodifiableList(copia);
    }

    /**
     * Localiza um talhão da propriedade pelo código identificador (DSS04.1/04.2/04.3/04.4).
     */
    public Talhao obterTalhao(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            return null;
        }
        String busca = codigo.trim();
        for (Talhao talhao : talhoes) {
            if (talhao.getCodigo().equalsIgnoreCase(busca)) {
                return talhao;
            }
        }
        return null;
    }

    /**
     * Calcula a soma das áreas dos talhões ativos/disponíveis/em descanso,
     * desconsiderando os talhões INATIVOS conforme RF2.8 e F-02.
     */
    public BigDecimal calcularAreaOcupada() {
        BigDecimal soma = BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
        for (Talhao talhao : talhoes) {
            if (talhao.getEstado() != EstadoTalhao.INATIVO) {
                soma = soma.add(talhao.getAreaHectares().setScale(4, RoundingMode.HALF_UP));
            }
        }
        return soma.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calcula a área territorial disponível/remanescente da propriedade em hectares (F-02 / RF2.6).
     */
    public BigDecimal calcularAreaRemanescente() {
        BigDecimal somaIntermediaria = BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
        for (Talhao talhao : talhoes) {
            if (talhao.getEstado() != EstadoTalhao.INATIVO) {
                somaIntermediaria = somaIntermediaria.add(talhao.getAreaHectares().setScale(4, RoundingMode.HALF_UP));
            }
        }
        BigDecimal remanescente = areaTotalHectares.setScale(4, RoundingMode.HALF_UP).subtract(somaIntermediaria);
        return remanescente.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Valida a capacidade territorial para inclusão de um novo talhão (DSS04 - 1.2.3 / RN-01 / F-02).
     *
     * @param areaHa Área do novo talhão em hectares
     * @return {@code null} se couber na capacidade territorial; ou mensagem de erro caso exceda.
     */
    public String validarCapacidadeTerritorial(BigDecimal areaHa) {
        return validarCapacidadeTerritorial(null, areaHa);
    }

    /**
     * Valida a capacidade territorial considerando edição (substituindo a área anterior pela nova)
     * e desconsiderando talhões INATIVOS (DSS04.1 - 1.2.4 / RN-01 / F-02).
     *
     * @param identificadorTalhao Código do talhão em edição (ou {@code null} para novo cadastro)
     * @param novaAreaHa          Nova área em hectares
     * @return {@code null} se a soma das áreas <= área total; ou mensagem de erro caso exceda.
     */
    public String validarCapacidadeTerritorial(String identificadorTalhao, BigDecimal novaAreaHa) {
        BigDecimal areaNormalizada = novaAreaHa.setScale(2, RoundingMode.HALF_UP);
        BigDecimal somaOutros = BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);

        for (Talhao talhao : talhoes) {
            if (talhao.getEstado() == EstadoTalhao.INATIVO) {
                continue;
            }
            if (identificadorTalhao != null && talhao.getCodigo().equalsIgnoreCase(identificadorTalhao)) {
                continue;
            }
            somaOutros = somaOutros.add(talhao.getAreaHectares().setScale(4, RoundingMode.HALF_UP));
        }

        BigDecimal somaProjetada = somaOutros.add(areaNormalizada.setScale(4, RoundingMode.HALF_UP));
        BigDecimal capacidadeTotal = areaTotalHectares.setScale(4, RoundingMode.HALF_UP);

        if (somaProjetada.compareTo(capacidadeTotal) > 0) {
            BigDecimal disponivelParaOperacao = capacidadeTotal.subtract(somaOutros).setScale(2, RoundingMode.HALF_UP);
            return "A área solicitada (" + ConversorDecimal.formatar(areaNormalizada)
                    + " ha) excede a capacidade territorial da propriedade. Área disponível: "
                    + ConversorDecimal.formatar(disponivelParaOperacao) + " ha.";
        }
        return null;
    }

    /**
     * Gera o próximo código sequencial no formato TAL-XX para esta propriedade (DSS04 - 1.2.4 / RF2.4 / RN-12).
     */
    public String gerarCodigoTalhao() {
        int maiorNumero = 0;
        for (Talhao talhao : talhoes) {
            String codigo = talhao.getCodigo();
            if (codigo != null && codigo.toUpperCase().startsWith("TAL-")) {
                try {
                    int num = Integer.parseInt(codigo.substring(4));
                    if (num > maiorNumero) {
                        maiorNumero = num;
                    }
                } catch (NumberFormatException ignored) {
                    // Ignora códigos fora do padrão numérico
                }
            }
        }
        return String.format("TAL-%02d", maiorNumero + 1);
    }

    /**
     * Instancia um novo {@link Talhao} no estado inicial DISPONÍVEL vinculado a esta propriedade (DSS04 - 1.2.5 / GRASP Creator).
     */
    public Talhao criarTalhao(String codigo, String descricao, BigDecimal areaHa) {
        Talhao talhao = new Talhao(codigo, descricao, areaHa, EstadoTalhao.DISPONIVEL);
        talhao.setIdentificadorPropriedade(this.identificador);
        return talhao;
    }

    public void adicionarTalhao(Talhao talhao) {
        if (talhao != null && !this.talhoes.contains(talhao)) {
            talhao.setIdentificadorPropriedade(this.identificador);
            this.talhoes.add(talhao);
        }
    }

    public void removerTalhao(Talhao talhao) {
        if (talhao != null) {
            this.talhoes.remove(talhao);
        }
    }

    public String getIdentificador() {
        return identificador;
    }

    public void setIdentificador(String identificador) {
        this.identificador = identificador;
    }

    public String getEmailProdutor() {
        return emailProdutor;
    }

    public void setEmailProdutor(String emailProdutor) {
        this.emailProdutor = emailProdutor != null ? emailProdutor.trim().toLowerCase() : "";
    }

    public String getNome() {
        return nome;
    }

    public String getEndereco() {
        return endereco;
    }

    public String getMunicipio() {
        return municipio;
    }

    public String getUf() {
        return uf;
    }

    public BigDecimal getAreaTotalHectares() {
        return areaTotalHectares;
    }
}
