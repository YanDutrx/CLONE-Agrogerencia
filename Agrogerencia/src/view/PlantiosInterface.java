package view;

import controller.ControladorDePlantios;
import controller.ResultadoOperacao;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import model.ConversorData;
import model.ConversorDecimal;
import model.CulturaAgricola;
import model.Plantio;
import model.PropriedadeRural;
import model.StatusPlantio;
import model.Talhao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Classe de fronteira (View / Boundary) responsável pelos Casos de Uso:
 * - CU06: Implantar Plantio
 * - CU07: Ajustar Previsão de Colheita
 * - CU11: Encerrar Plantio por Sinistro
 */
public class PlantiosInterface extends VBox {

    private final ControladorDePlantios controlador;
    private final ObservableList<Plantio> plantiosLista = FXCollections.observableArrayList();

    private ComboBox<PropriedadeRural> cmbPropriedade;
    private ComboBox<Talhao> cmbTalhao;
    private ComboBox<CulturaAgricola> cmbCultura;
    private TextField txtAreaOcupada;
    private TextField txtDataPlantio;
    private Label lblFeedbackImplantacao;

    private TableView<Plantio> tabelaPlantios;
    private Label lblPlantioSelecionado;
    private TextField txtNovaPrevisaoColheita;
    private TextField txtPercentualPerda;
    private Button btnAjustarPrevisao;
    private Button btnEncerrarSinistro;
    private Label lblFeedbackAcoes;

    public PlantiosInterface(ControladorDePlantios controlador) {
        this.controlador = controlador;
        inicializarComponentes();
    }

    public void atualizar() {
        List<PropriedadeRural> props = controlador.listarPropriedadesDoProdutor();
        PropriedadeRural propAtual = cmbPropriedade.getValue();
        cmbPropriedade.getItems().setAll(props);

        if (!props.isEmpty()) {
            PropriedadeRural selecionada = props.get(0);
            if (propAtual != null) {
                for (PropriedadeRural p : props) {
                    if (p.getIdentificador().equalsIgnoreCase(propAtual.getIdentificador())) {
                        selecionada = p;
                        break;
                    }
                }
            }
            cmbPropriedade.setValue(selecionada);
            atualizarTalhoesDisponiveis(selecionada.getIdentificador());
        } else {
            cmbTalhao.getItems().clear();
        }

        cmbCultura.getItems().setAll(controlador.listarCulturasDisponiveis());
        plantiosLista.setAll(controlador.listarPlantiosDoProdutor());
        atualizarPainelAcoes(tabelaPlantios.getSelectionModel().getSelectedItem());
    }

    private void atualizarTalhoesDisponiveis(String idPropriedade) {
        List<Talhao> disponiveis = controlador.listarTalhoesDisponiveis(idPropriedade);
        cmbTalhao.getItems().setAll(disponiveis);
        cmbTalhao.setValue(disponiveis.isEmpty() ? null : disponiveis.get(0));
    }

    private void inicializarComponentes() {
        this.setSpacing(16);
        this.setPadding(new Insets(4));

        VBox cabecalho = new VBox(4);
        cabecalho.getChildren().addAll(
                EstiloAgroGestao.criarTitulo("Gestão de Plantios"),
                EstiloAgroGestao.criarSubtitulo("Implante novos cultivos em talhões disponíveis, ajuste a previsão de colheita ou encerre por sinistro de perda total.")
        );

        // Card 1: Implantar Plantio (CU06)
        VBox cardImplantar = EstiloAgroGestao.criarCard();
        Label lblTituloImp = new Label("Implantar Novo Plantio");
        lblTituloImp.setStyle("-fx-text-fill: #183D2B; -fx-font-size: 15px; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);

        cmbPropriedade = new ComboBox<>();
        cmbPropriedade.setPrefHeight(38);
        cmbPropriedade.setMaxWidth(Double.MAX_VALUE);
        cmbPropriedade.setPromptText("Selecione a propriedade");
        cmbPropriedade.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D0D7DE; -fx-border-radius: 8; -fx-background-radius: 8;");
        cmbPropriedade.setConverter(new StringConverter<>() {
            @Override
            public String toString(PropriedadeRural p) {
                return p == null ? "" : p.getIdentificador() + " — " + p.getNome();
            }

            @Override
            public PropriedadeRural fromString(String s) {
                return null;
            }
        });
        cmbPropriedade.setOnAction(e -> {
            PropriedadeRural sel = cmbPropriedade.getValue();
            if (sel != null) {
                atualizarTalhoesDisponiveis(sel.getIdentificador());
            }
        });

        cmbTalhao = new ComboBox<>();
        cmbTalhao.setPrefHeight(38);
        cmbTalhao.setMaxWidth(Double.MAX_VALUE);
        cmbTalhao.setPromptText("Sem talhão disponível");
        cmbTalhao.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D0D7DE; -fx-border-radius: 8; -fx-background-radius: 8;");
        cmbTalhao.setConverter(new StringConverter<>() {
            @Override
            public String toString(Talhao t) {
                return t == null ? "" : t.getCodigo() + " — " + t.getDescricao()
                        + " (" + ConversorDecimal.formatar(t.getAreaHectares()) + " ha)";
            }

            @Override
            public Talhao fromString(String s) {
                return null;
            }
        });

        cmbCultura = new ComboBox<>();
        cmbCultura.setPrefHeight(38);
        cmbCultura.setMaxWidth(Double.MAX_VALUE);
        cmbCultura.setPromptText("Selecione a cultura");
        cmbCultura.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D0D7DE; -fx-border-radius: 8; -fx-background-radius: 8;");
        cmbCultura.setConverter(new StringConverter<>() {
            @Override
            public String toString(CulturaAgricola c) {
                return c == null ? "" : c.getCodigo() + " — " + c.getNome()
                        + " (" + c.getVariedade() + ") • Ciclo: " + c.getCicloMedio() + " d";
            }

            @Override
            public CulturaAgricola fromString(String s) {
                return null;
            }
        });

        txtAreaOcupada = EstiloAgroGestao.criarCampoTexto("Ex: 5,00");
        txtDataPlantio = EstiloAgroGestao.criarCampoTexto("DD/MM/AAAA");
        txtDataPlantio.setText(ConversorData.formatar(LocalDate.now()));

        VBox gProp = new VBox(4, EstiloAgroGestao.criarRotuloCampo("Propriedade Rural *"), cmbPropriedade);
        VBox gTalhao = new VBox(4, EstiloAgroGestao.criarRotuloCampo("Talhão Disponível *"), cmbTalhao);
        VBox gCultura = new VBox(4, EstiloAgroGestao.criarRotuloCampo("Cultura Agrícola *"), cmbCultura);
        VBox gArea = new VBox(4, EstiloAgroGestao.criarRotuloCampo("Área Ocupada (ha) *"), txtAreaOcupada);
        VBox gData = new VBox(4, EstiloAgroGestao.criarRotuloCampo("Data de Semeadura (DD/MM/AAAA) *"), txtDataPlantio);

        GridPane.setHgrow(gProp, Priority.ALWAYS);
        GridPane.setHgrow(gTalhao, Priority.ALWAYS);
        GridPane.setHgrow(gCultura, Priority.ALWAYS);
        GridPane.setHgrow(gArea, Priority.ALWAYS);
        GridPane.setHgrow(gData, Priority.ALWAYS);

        grid.add(gProp, 0, 0);
        grid.add(gTalhao, 1, 0);
        grid.add(gCultura, 0, 1, 2, 1);
        grid.add(gArea, 0, 2);
        grid.add(gData, 1, 2);

        lblFeedbackImplantacao = EstiloAgroGestao.criarRotuloFeedback();

        Button btnImplantar = EstiloAgroGestao.criarBotaoPrimario("Implantar Plantio");
        btnImplantar.setOnAction(e -> acionarImplantacao());

        cardImplantar.getChildren().addAll(lblTituloImp, grid, lblFeedbackImplantacao, btnImplantar);

        // Card 2: Tabela de Plantios
        VBox cardTabela = EstiloAgroGestao.criarCard();
        Label lblTituloTab = new Label("Plantios Cadastrados");
        lblTituloTab.setStyle("-fx-text-fill: #183D2B; -fx-font-size: 15px; -fx-font-weight: bold;");

        tabelaPlantios = criarTabelaPlantios();
        tabelaPlantios.setItems(plantiosLista);
        tabelaPlantios.setPrefHeight(220);
        tabelaPlantios.getSelectionModel().selectedItemProperty().addListener((obs, o, n) ->
                atualizarPainelAcoes(n));

        cardTabela.getChildren().addAll(lblTituloTab, tabelaPlantios);

        // Card 3: Ações sobre o plantio selecionado (CU07 e CU11)
        VBox cardAcoes = EstiloAgroGestao.criarCard();
        lblPlantioSelecionado = new Label("Selecione um plantio em andamento na tabela acima para ajustar a previsão ou encerrar por sinistro.");
        lblPlantioSelecionado.setStyle("-fx-text-fill: #183D2B; -fx-font-size: 13.5px; -fx-font-weight: bold;");
        lblPlantioSelecionado.setWrapText(true);

        txtNovaPrevisaoColheita = EstiloAgroGestao.criarCampoTexto("DD/MM/AAAA");
        txtNovaPrevisaoColheita.setPrefWidth(160);
        btnAjustarPrevisao = EstiloAgroGestao.criarBotaoSecundario("Ajustar Previsão de Colheita");
        btnAjustarPrevisao.setOnAction(e -> acionarAjustePrevisao());

        HBox boxAjuste = new HBox(10,
                new VBox(4, EstiloAgroGestao.criarRotuloCampo("Nova Data Prevista (DD/MM/AAAA)"), txtNovaPrevisaoColheita),
                new VBox(4, new Label(" "), btnAjustarPrevisao)
        );
        boxAjuste.setAlignment(Pos.BOTTOM_LEFT);

        txtPercentualPerda = EstiloAgroGestao.criarCampoTexto("100");
        txtPercentualPerda.setPrefWidth(110);
        btnEncerrarSinistro = EstiloAgroGestao.criarBotaoPerigo("Encerrar por Sinistro (100%)");
        btnEncerrarSinistro.setPrefHeight(40);
        btnEncerrarSinistro.setOnAction(e -> acionarEncerramentoSinistro());

        HBox boxSinistro = new HBox(10,
                new VBox(4, EstiloAgroGestao.criarRotuloCampo("Perda da Lavoura (%)"), txtPercentualPerda),
                new VBox(4, new Label(" "), btnEncerrarSinistro)
        );
        boxSinistro.setAlignment(Pos.BOTTOM_LEFT);

        HBox linhaAcoes = new HBox(28, boxAjuste, boxSinistro);
        linhaAcoes.setAlignment(Pos.BOTTOM_LEFT);

        lblFeedbackAcoes = EstiloAgroGestao.criarRotuloFeedback();

        cardAcoes.getChildren().addAll(lblPlantioSelecionado, linhaAcoes, lblFeedbackAcoes);

        this.getChildren().addAll(cabecalho, cardImplantar, cardTabela, cardAcoes);
        atualizar();
    }

    private void acionarImplantacao() {
        PropriedadeRural prop = cmbPropriedade.getValue();
        Talhao talhao = cmbTalhao.getValue();
        CulturaAgricola cultura = cmbCultura.getValue();

        ResultadoOperacao<Plantio> res = controlador.implantarPlantio(
                prop != null ? prop.getIdentificador() : null,
                talhao != null ? talhao.getCodigo() : null,
                cultura != null ? cultura.getNome() : null,
                cultura != null ? cultura.getVariedade() : null,
                txtAreaOcupada.getText(),
                txtDataPlantio.getText()
        );

        if (res.sucesso()) {
            Plantio p = res.valor();
            EstiloAgroGestao.exibirMensagem(
                    lblFeedbackImplantacao,
                    "Plantio " + p.getCodigo() + " implantado no talhão " + p.getCodigoTalhao()
                            + "! Previsão de colheita: " + ConversorData.formatar(p.getDataPrevistaColheita())
                            + " | Primeiras intervenções inicializadas no Quadro de Avisos.",
                    false
            );
            txtAreaOcupada.clear();
            atualizar();
        } else {
            EstiloAgroGestao.exibirMensagem(lblFeedbackImplantacao, res.msgErro(), true);
        }
    }

    private void acionarAjustePrevisao() {
        Plantio sel = tabelaPlantios.getSelectionModel().getSelectedItem();
        if (sel == null) {
            return;
        }
        ResultadoOperacao<Plantio> res = controlador.ajustarPrevisaoColheita(
                sel.getCodigo(), txtNovaPrevisaoColheita.getText());
        if (res.sucesso()) {
            EstiloAgroGestao.exibirMensagem(
                    lblFeedbackAcoes,
                    "Previsão de colheita do plantio " + sel.getCodigo() + " ajustada para "
                            + ConversorData.formatar(res.valor().getDataPrevistaColheita()) + ".",
                    false
            );
            atualizar();
        } else {
            EstiloAgroGestao.exibirMensagem(lblFeedbackAcoes, res.msgErro(), true);
        }
    }

    private void acionarEncerramentoSinistro() {
        Plantio sel = tabelaPlantios.getSelectionModel().getSelectedItem();
        if (sel == null) {
            return;
        }
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Confirmar Encerramento por Sinistro");
        confirmacao.setHeaderText("Encerrar plantio " + sel.getCodigo() + " (" + sel.getCulturaVariedadeFormatada() + ")");
        confirmacao.setContentText("Deseja confirmar o encerramento antecipado por sinistro com perda informada de "
                + txtPercentualPerda.getText() + "%?\nCaso seja 100%, o talhão " + sel.getCodigoTalhao()
                + " será liberado para DISPONÍVEL.");

        Optional<ButtonType> resposta = confirmacao.showAndWait();
        if (resposta.isEmpty() || resposta.get() != ButtonType.OK) {
            return;
        }

        ResultadoOperacao<Plantio> res = controlador.encerrarPlantioPorSinistro(
                sel.getCodigo(), txtPercentualPerda.getText());
        if (res.sucesso()) {
            EstiloAgroGestao.exibirMensagem(
                    lblFeedbackAcoes,
                    "Plantio " + sel.getCodigo() + " encerrado por sinistro (100%). Talhão "
                            + sel.getCodigoTalhao() + " liberado para DISPONÍVEL.",
                    false
            );
            txtPercentualPerda.clear();
            atualizar();
        } else {
            EstiloAgroGestao.exibirMensagem(lblFeedbackAcoes, res.msgErro(), true);
        }
    }

    private void atualizarPainelAcoes(Plantio sel) {
        boolean ativo = sel != null && sel.getStatus() == StatusPlantio.EM_ANDAMENTO;
        txtNovaPrevisaoColheita.setDisable(!ativo);
        btnAjustarPrevisao.setDisable(!ativo);
        txtPercentualPerda.setDisable(!ativo);
        btnEncerrarSinistro.setDisable(!ativo);

        if (sel == null) {
            lblPlantioSelecionado.setText("Selecione um plantio em andamento na tabela acima para ajustar a previsão ou encerrar por sinistro.");
            txtNovaPrevisaoColheita.clear();
        } else if (!ativo) {
            lblPlantioSelecionado.setText("Plantio " + sel.getCodigo() + " está com status '"
                    + sel.getStatus().getRotulo() + "' (não admite ajustes nem encerramento por sinistro).");
            txtNovaPrevisaoColheita.setText(ConversorData.formatar(sel.getDataPrevistaColheita()));
        } else {
            lblPlantioSelecionado.setText("Ações para o plantio " + sel.getCodigo()
                    + " — " + sel.getCodigoTalhao() + " / " + sel.getCulturaVariedadeFormatada());
            txtNovaPrevisaoColheita.setText(ConversorData.formatar(sel.getDataPrevistaColheita()));
        }
    }

    @SuppressWarnings("unchecked")
    private TableView<Plantio> criarTabelaPlantios() {
        TableView<Plantio> tabela = new TableView<>();
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setPlaceholder(new Label("Não há plantios cadastrados."));

        TableColumn<Plantio, String> colCod = new TableColumn<>("Código");
        colCod.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colCod.setMaxWidth(95);

        TableColumn<Plantio, String> colTalhao = new TableColumn<>("Talhão");
        colTalhao.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoTalhao()));
        colTalhao.setMaxWidth(90);

        TableColumn<Plantio, String> colCultura = new TableColumn<>("Cultura / Variedade");
        colCultura.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCulturaVariedadeFormatada()));

        TableColumn<Plantio, String> colArea = new TableColumn<>("Área (ha)");
        colArea.setCellValueFactory(d -> new SimpleStringProperty(
                ConversorDecimal.formatar(d.getValue().getAreaOcupadaHectares()) + " ha"));
        colArea.setMaxWidth(110);

        TableColumn<Plantio, String> colPlantio = new TableColumn<>("Plantio");
        colPlantio.setCellValueFactory(d -> new SimpleStringProperty(
                ConversorData.formatar(d.getValue().getDataPlantio())));
        colPlantio.setMaxWidth(110);

        TableColumn<Plantio, String> colPrev = new TableColumn<>("Previsão Colheita");
        colPrev.setCellValueFactory(d -> new SimpleStringProperty(
                ConversorData.formatar(d.getValue().getDataPrevistaColheita())));
        colPrev.setMaxWidth(130);

        TableColumn<Plantio, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus().getRotulo()));
        colStatus.setMaxWidth(160);
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText(item);
                Plantio p = getTableRow() != null ? getTableRow().getItem() : null;
                if (p == null) {
                    setStyle("-fx-font-weight: bold;");
                    return;
                }
                switch (p.getStatus()) {
                    case EM_ANDAMENTO -> setStyle("-fx-text-fill: #1D4ED8; -fx-font-weight: bold;");
                    case COLHIDO -> setStyle("-fx-text-fill: #067647; -fx-font-weight: bold;");
                    case ENCERRADO_SINISTRO -> setStyle("-fx-text-fill: #B42318; -fx-font-weight: bold;");
                }
            }
        });

        tabela.getColumns().addAll(colCod, colTalhao, colCultura, colArea, colPlantio, colPrev, colStatus);
        return tabela;
    }
}
