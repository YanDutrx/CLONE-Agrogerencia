package view;

import controller.ControladorDeIndicadoresEDashboard;
import controller.ControladorDeIndicadoresEDashboard.IndicadoresSafra;
import controller.ResultadoOperacao;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.ConversorData;
import model.ConversorDecimal;
import model.Plantio;

/**
 * Classe de fronteira (View / Boundary) responsável pelo Caso de Uso 14 - Consultar Indicadores da Safra.
 *
 * Requisitos atendidos:
 * - RF8.1 / F-08: Produtividade por hectare na unidade dinâmica herdada do catálogo.
 * - RF8.2 / F-09: Lucro líquido exclusivo de safras COLHIDAS; custo acumulado em andamento para ativas.
 * - RF8.3 / F-10: Margem de lucro percentual (0,00% quando receita bruta == 0).
 */
public class IndicadoresSafraInterface extends VBox {

    private final ControladorDeIndicadoresEDashboard controlador;
    private final ObservableList<Plantio> safrasLista = FXCollections.observableArrayList();

    private TableView<Plantio> tabelaSafras;
    private Label lblProdutividade;
    private Label lblCustoTotal;
    private Label lblReceitaBruta;
    private Label lblLucroLiquido;
    private Label lblMargem;
    private Label lblCicloReal;
    private Label lblObservacao;

    public IndicadoresSafraInterface(ControladorDeIndicadoresEDashboard controlador) {
        this.controlador = controlador;
        inicializarComponentes();
    }

    public void atualizar() {
        safrasLista.setAll(controlador.listarSafrasDoProdutor());
        if (safrasLista.isEmpty()) {
            limparIndicadores();
            lblObservacao.setText("Não há dados de safra disponíveis para consulta.");
            lblObservacao.setVisible(true);
            lblObservacao.setManaged(true);
        } else {
            Plantio sel = tabelaSafras.getSelectionModel().getSelectedItem();
            if (sel == null) {
                tabelaSafras.getSelectionModel().select(0);
            } else {
                exibirIndicadores(sel);
            }
        }
    }

    private void exibirIndicadores(Plantio plantio) {
        if (plantio == null) {
            limparIndicadores();
            return;
        }
        ResultadoOperacao<IndicadoresSafra> res = controlador.consultarIndicadoresSafra(plantio.getCodigo());
        if (!res.sucesso()) {
            limparIndicadores();
            lblObservacao.setText(res.msgErro());
            lblObservacao.setVisible(true);
            lblObservacao.setManaged(true);
            return;
        }

        IndicadoresSafra ind = res.valor();
        lblCustoTotal.setText("R$ " + ConversorDecimal.formatar(ind.custoTotal()));

        lblProdutividade.setText(ind.produtividadePorHectare() != null
                ? ConversorDecimal.formatar(ind.produtividadePorHectare()) + " " + ind.unidadeProdutividade()
                : "—");
        lblReceitaBruta.setText(ind.receitaBruta() != null
                ? "R$ " + ConversorDecimal.formatar(ind.receitaBruta())
                : "—");
        lblLucroLiquido.setText(ind.lucroLiquido() != null
                ? "R$ " + ConversorDecimal.formatar(ind.lucroLiquido())
                : "—");
        lblMargem.setText(ind.margemLucroPercentual() != null
                ? ConversorDecimal.formatar(ind.margemLucroPercentual()) + "%"
                : "—");
        lblCicloReal.setText(ind.plantio().getTempoRealCicloDias() != null
                ? ind.plantio().getTempoRealCicloDias() + " dia(s)"
                : "—");

        if (ind.observacao() != null && !ind.observacao().isEmpty()) {
            lblObservacao.setText(ind.observacao());
            lblObservacao.setVisible(true);
            lblObservacao.setManaged(true);
        } else {
            lblObservacao.setVisible(false);
            lblObservacao.setManaged(false);
        }
    }

    private void limparIndicadores() {
        lblProdutividade.setText("—");
        lblCustoTotal.setText("R$ 0,00");
        lblReceitaBruta.setText("—");
        lblLucroLiquido.setText("—");
        lblMargem.setText("—");
        lblCicloReal.setText("—");
    }

    private void inicializarComponentes() {
        this.setSpacing(16);
        this.setPadding(new Insets(4));

        VBox cabecalho = new VBox(4);
        cabecalho.getChildren().addAll(
                EstiloAgroGestao.criarTitulo("Indicadores da Safra"),
                EstiloAgroGestao.criarSubtitulo("Consulte produtividade por hectare, custo acumulado, lucro líquido e margem percentual de lucro.")
        );

        VBox cardTabela = EstiloAgroGestao.criarCard();
        Label lblTituloTab = new Label("Safras Cadastradas");
        lblTituloTab.setStyle("-fx-text-fill: #183D2B; -fx-font-size: 15px; -fx-font-weight: bold;");

        tabelaSafras = criarTabelaSafras();
        tabelaSafras.setItems(safrasLista);
        tabelaSafras.setPrefHeight(220);
        tabelaSafras.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> exibirIndicadores(n));

        cardTabela.getChildren().addAll(lblTituloTab, tabelaSafras);

        VBox cardIndicadores = EstiloAgroGestao.criarCard();
        Label lblTituloInd = new Label("Resultados da Safra Selecionada");
        lblTituloInd.setStyle("-fx-text-fill: #183D2B; -fx-font-size: 15px; -fx-font-weight: bold;");

        lblProdutividade = new Label("—");
        lblCustoTotal = new Label("R$ 0,00");
        lblReceitaBruta = new Label("—");
        lblLucroLiquido = new Label("—");
        lblMargem = new Label("—");
        lblCicloReal = new Label("—");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);

        VBox k1 = EstiloAgroGestao.criarCartaoIndicador("Produtividade / Hectare", lblProdutividade);
        VBox k2 = EstiloAgroGestao.criarCartaoIndicador("Custo Total de Produção", lblCustoTotal);
        VBox k3 = EstiloAgroGestao.criarCartaoIndicador("Receita Bruta", lblReceitaBruta);
        VBox k4 = EstiloAgroGestao.criarCartaoIndicador("Lucro Líquido", lblLucroLiquido);
        VBox k5 = EstiloAgroGestao.criarCartaoIndicador("Margem de Lucro (%)", lblMargem);
        VBox k6 = EstiloAgroGestao.criarCartaoIndicador("Tempo Real de Ciclo", lblCicloReal);

        for (VBox k : new VBox[]{k1, k2, k3, k4, k5, k6}) {
            GridPane.setHgrow(k, Priority.ALWAYS);
            k.setMaxWidth(Double.MAX_VALUE);
        }

        grid.add(k1, 0, 0);
        grid.add(k2, 1, 0);
        grid.add(k3, 2, 0);
        grid.add(k4, 0, 1);
        grid.add(k5, 1, 1);
        grid.add(k6, 2, 1);

        lblObservacao = new Label();
        lblObservacao.setWrapText(true);
        lblObservacao.setMaxWidth(Double.MAX_VALUE);
        lblObservacao.setStyle("-fx-text-fill: #8A4B08; -fx-background-color: #FEF6E7; "
                + "-fx-padding: 8 12 8 12; -fx-background-radius: 6; -fx-font-size: 12.5px; -fx-font-weight: bold;");
        lblObservacao.setVisible(false);
        lblObservacao.setManaged(false);

        cardIndicadores.getChildren().addAll(lblTituloInd, grid, lblObservacao);

        this.getChildren().addAll(cabecalho, cardTabela, cardIndicadores);
        atualizar();
    }

    @SuppressWarnings("unchecked")
    private TableView<Plantio> criarTabelaSafras() {
        TableView<Plantio> tabela = new TableView<>();
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setPlaceholder(new Label("Não há dados de safra disponíveis."));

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
        colPlantio.setCellValueFactory(d -> new SimpleStringProperty(ConversorData.formatar(d.getValue().getDataPlantio())));
        colPlantio.setMaxWidth(110);

        TableColumn<Plantio, String> colColheita = new TableColumn<>("Colheita");
        colColheita.setCellValueFactory(d -> new SimpleStringProperty(ConversorData.formatar(d.getValue().getDataEfetivaColheita())));
        colColheita.setMaxWidth(110);

        TableColumn<Plantio, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus().getRotulo()));
        colStatus.setMaxWidth(160);

        tabela.getColumns().addAll(colCod, colTalhao, colCultura, colArea, colPlantio, colColheita, colStatus);
        return tabela;
    }
}
