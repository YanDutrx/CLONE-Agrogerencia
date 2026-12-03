package view;

import controller.ControladorDeCadastrarPropriedadeRural;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.ConversorDecimal;
import model.PropriedadeRural;
import model.UnidadeMedidaArea;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Classe de fronteira (View / Boundary) responsável pelo Caso de Uso 03 - Cadastrar Propriedade Rural.
 *
 * Segue estritamente o Diagrama de Colaboração DSS03 - solicitarCadastroPropriedade:
 * - 1: solicitarCadastroPropriedade(nome, endereco, municipio, UF, areaTotal, unidadeDeMedida)
 * - 1.1: formatoValido = validarFormatoDadosPropriedade(...)
 * - 1.2: [formatoValido == true] msgErro = cadastrarPropriedadeRural(...)
 */
public class CadastroPropriedadeInterface extends VBox {

    private final ControladorDeCadastrarPropriedadeRural controlador;
    private final ObservableList<PropriedadeRural> propriedadesLista = FXCollections.observableArrayList();

    private TextField txtNome;
    private TextField txtEndereco;
    private TextField txtMunicipio;
    private ComboBox<String> cmbUf;
    private TextField txtAreaTotal;
    private ComboBox<UnidadeMedidaArea> cmbUnidade;
    private Label lblPreviaHectares;
    private Label lblMensagemFeedback;
    private TableView<PropriedadeRural> tabelaPropriedades;

    public CadastroPropriedadeInterface(ControladorDeCadastrarPropriedadeRural controlador) {
        this.controlador = controlador;
        inicializarComponentes();
    }

    /**
     * Evento de sistema especificado no Diagrama de Sequência e Colaboração DSS03 (mensagem 1).
     */
    public void solicitarCadastroPropriedade(
            String nome,
            String endereco,
            String municipio,
            String uf,
            String areaTotal,
            String unidadeDeMedida) {

        // 1.1: formatoValido = validarFormatoDadosPropriedade(...)
        boolean formatoValido = validarFormatoDadosPropriedade(
                nome, endereco, municipio, uf, areaTotal, unidadeDeMedida);

        // 1.2: [formatoValido == true] msgErro = cadastrarPropriedadeRural(...)
        if (formatoValido) {
            String msgErro = controlador.cadastrarPropriedadeRural(
                    nome, endereco, municipio, uf, areaTotal, unidadeDeMedida);

            if (msgErro == null) {
                PropriedadeRural cadastrada = controlador.getUltimaPropriedadeCadastrada();
                String areaFormatada = cadastrada != null
                        ? ConversorDecimal.formatar(cadastrada.getAreaTotalHectares())
                        : "";
                EstiloAgroGestao.exibirMensagem(
                        lblMensagemFeedback,
                        "Propriedade cadastrada com sucesso! Área registrada: " + areaFormatada + " ha.",
                        false
                );
                limparFormulario();
                atualizar();
            } else {
                EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, msgErro, true);
            }
        }
    }

    /**
     * Valida os campos na camada de interface conforme DSS03 (mensagem 1.1).
     */
    private boolean validarFormatoDadosPropriedade(
            String nome,
            String endereco,
            String municipio,
            String uf,
            String areaTotal,
            String unidadeDeMedida) {

        if (nome == null || nome.trim().isEmpty()) {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, "Informe a Denominação/Nome da propriedade rural.", true);
            return false;
        }
        if (endereco == null || endereco.trim().isEmpty()) {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, "Informe o Endereço da propriedade rural.", true);
            return false;
        }
        if (municipio == null || municipio.trim().isEmpty()) {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, "Informe o Município da propriedade rural.", true);
            return false;
        }
        if (uf == null || uf.trim().isEmpty()) {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, "Selecione a UF da propriedade rural.", true);
            return false;
        }
        BigDecimal area = ConversorDecimal.converter(areaTotal);
        if (area == null) {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, "Informe uma Área Territorial Total numérica válida.", true);
            return false;
        }
        if (area.compareTo(BigDecimal.ZERO) <= 0) {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, "A área territorial total deve ser maior que zero.", true);
            return false;
        }
        if (UnidadeMedidaArea.deSigla(unidadeDeMedida) == null) {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, "Selecione uma unidade válida (hectares ou alqueires paulistas).", true);
            return false;
        }
        return true;
    }

    public void atualizar() {
        propriedadesLista.setAll(controlador.listarPropriedadesDoProdutor());
    }

    private void inicializarComponentes() {
        this.setSpacing(18);
        this.setPadding(new Insets(4));

        VBox cabecalho = new VBox(4);
        cabecalho.getChildren().addAll(
                EstiloAgroGestao.criarTitulo("Propriedade Rural"),
                EstiloAgroGestao.criarSubtitulo("Cadastre sua propriedade rural em hectares (ha) ou alqueires paulistas (1 alq = 2,42 ha).")
        );

        // Card do Formulário de Cadastro
        VBox cardFormulario = EstiloAgroGestao.criarCard();

        Label lblSecaoForm = new Label("Dados da Propriedade Rural");
        lblSecaoForm.setStyle("-fx-text-fill: #183D2B; -fx-font-size: 15px; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(12);

        txtNome = EstiloAgroGestao.criarCampoTexto("Ex: Sítio Boa Esperança");
        txtEndereco = EstiloAgroGestao.criarCampoTexto("Ex: Estrada Vicinal Km 12, Bairro Rural");
        txtMunicipio = EstiloAgroGestao.criarCampoTexto("Ex: Presidente Prudente");

        cmbUf = new ComboBox<>(FXCollections.observableArrayList(PropriedadeRural.UFS_VALIDAS));
        cmbUf.setPromptText("UF");
        cmbUf.setPrefHeight(38);
        cmbUf.setMaxWidth(Double.MAX_VALUE);
        cmbUf.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D0D7DE; "
                + "-fx-border-radius: 8; -fx-background-radius: 8; -fx-font-size: 13px;");

        txtAreaTotal = EstiloAgroGestao.criarCampoTexto("Ex: 10 ou 24,20");

        cmbUnidade = new ComboBox<>(FXCollections.observableArrayList(UnidadeMedidaArea.values()));
        cmbUnidade.setValue(UnidadeMedidaArea.HECTARE);
        cmbUnidade.setPrefHeight(38);
        cmbUnidade.setMaxWidth(Double.MAX_VALUE);
        cmbUnidade.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D0D7DE; "
                + "-fx-border-radius: 8; -fx-background-radius: 8; -fx-font-size: 13px;");

        lblPreviaHectares = new Label("");
        lblPreviaHectares.setStyle("-fx-text-fill: #23533B; -fx-font-size: 12px; -fx-font-weight: bold;");

        txtAreaTotal.textProperty().addListener((obs, o, n) -> atualizarPreviaHectares());
        cmbUnidade.valueProperty().addListener((obs, o, n) -> atualizarPreviaHectares());

        VBox boxNome = criarGrupoCampo("Denominação / Nome *", txtNome);
        VBox boxEndereco = criarGrupoCampo("Endereço *", txtEndereco);
        VBox boxMunicipio = criarGrupoCampo("Município *", txtMunicipio);
        VBox boxUf = criarGrupoCampo("UF *", cmbUf);
        VBox boxArea = criarGrupoCampo("Área Territorial Total *", txtAreaTotal);
        VBox boxUnidade = criarGrupoCampo("Unidade de Medida *", cmbUnidade);

        GridPane.setHgrow(boxNome, Priority.ALWAYS);
        GridPane.setHgrow(boxEndereco, Priority.ALWAYS);
        GridPane.setHgrow(boxMunicipio, Priority.ALWAYS);
        GridPane.setHgrow(boxArea, Priority.ALWAYS);

        grid.add(boxNome, 0, 0, 2, 1);
        grid.add(boxEndereco, 0, 1, 2, 1);
        grid.add(boxMunicipio, 0, 2);
        grid.add(boxUf, 1, 2);
        grid.add(boxArea, 0, 3);
        grid.add(boxUnidade, 1, 3);

        lblMensagemFeedback = EstiloAgroGestao.criarRotuloFeedback();

        HBox boxAcoes = new HBox(12);
        boxAcoes.setAlignment(Pos.CENTER_LEFT);
        Button btnCadastrar = EstiloAgroGestao.criarBotaoPrimario("Cadastrar Propriedade");
        btnCadastrar.setOnAction(e -> acionarCadastro());

        Button btnLimpar = EstiloAgroGestao.criarBotaoSecundario("Limpar Campos");
        btnLimpar.setOnAction(e -> {
            limparFormulario();
            EstiloAgroGestao.ocultarMensagem(lblMensagemFeedback);
        });

        boxAcoes.getChildren().addAll(btnCadastrar, btnLimpar, lblPreviaHectares);

        cardFormulario.getChildren().addAll(lblSecaoForm, grid, lblMensagemFeedback, boxAcoes);

        // Card da Tabela "Minhas propriedades"
        VBox cardTabela = EstiloAgroGestao.criarCard();
        Label lblTituloTabela = new Label("Minhas propriedades");
        lblTituloTabela.setStyle("-fx-text-fill: #183D2B; -fx-font-size: 15px; -fx-font-weight: bold;");

        tabelaPropriedades = criarTabelaPropriedades();
        tabelaPropriedades.setItems(propriedadesLista);
        tabelaPropriedades.setPrefHeight(230);

        cardTabela.getChildren().addAll(lblTituloTabela, tabelaPropriedades);

        this.getChildren().addAll(cabecalho, cardFormulario, cardTabela);
        atualizar();
    }

    @SuppressWarnings("unchecked")
    private TableView<PropriedadeRural> criarTabelaPropriedades() {
        TableView<PropriedadeRural> tabela = new TableView<>();
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setPlaceholder(new Label("Nenhuma propriedade cadastrada."));

        TableColumn<PropriedadeRural, String> colId = new TableColumn<>("Identificador");
        colId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getIdentificador()));
        colId.setMaxWidth(130);

        TableColumn<PropriedadeRural, String> colNome = new TableColumn<>("Denominação");
        colNome.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNome()));

        TableColumn<PropriedadeRural, String> colEndereco = new TableColumn<>("Endereço");
        colEndereco.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEndereco()));

        TableColumn<PropriedadeRural, String> colMunUf = new TableColumn<>("Município / UF");
        colMunUf.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getMunicipio() + " - " + d.getValue().getUf()));

        TableColumn<PropriedadeRural, String> colArea = new TableColumn<>("Área (ha)");
        colArea.setCellValueFactory(d -> new SimpleStringProperty(
                ConversorDecimal.formatar(d.getValue().getAreaTotalHectares()) + " ha"));
        colArea.setMaxWidth(150);

        tabela.getColumns().addAll(colId, colNome, colEndereco, colMunUf, colArea);
        return tabela;
    }

    private VBox criarGrupoCampo(String rotulo, javafx.scene.Node campo) {
        VBox box = new VBox(5);
        box.getChildren().addAll(EstiloAgroGestao.criarRotuloCampo(rotulo), campo);
        return box;
    }

    private void atualizarPreviaHectares() {
        UnidadeMedidaArea unidade = cmbUnidade.getValue();
        BigDecimal valor = ConversorDecimal.converter(txtAreaTotal.getText());
        if (unidade == UnidadeMedidaArea.ALQUEIRE_PAULISTA && valor != null && valor.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal ha = PropriedadeRural.converteArea(valor, unidade).setScale(2, RoundingMode.HALF_UP);
            lblPreviaHectares.setText("≈ " + ConversorDecimal.formatar(ha) + " ha");
        } else {
            lblPreviaHectares.setText("");
        }
    }

    private void acionarCadastro() {
        UnidadeMedidaArea unidade = cmbUnidade.getValue();
        String siglaUnidade = unidade != null ? unidade.getSigla() : "";
        solicitarCadastroPropriedade(
                txtNome.getText(),
                txtEndereco.getText(),
                txtMunicipio.getText(),
                cmbUf.getValue(),
                txtAreaTotal.getText(),
                siglaUnidade
        );
    }

    private void limparFormulario() {
        txtNome.clear();
        txtEndereco.clear();
        txtMunicipio.clear();
        cmbUf.setValue(null);
        txtAreaTotal.clear();
        cmbUnidade.setValue(UnidadeMedidaArea.HECTARE);
        lblPreviaHectares.setText("");
    }
}
