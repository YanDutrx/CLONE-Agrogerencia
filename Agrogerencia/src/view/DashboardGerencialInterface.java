package view;

import controller.ControladorDeIndicadoresEDashboard;
import controller.ControladorDeIndicadoresEDashboard.ResumoDashboard;
import controller.ControladorDeIndicadoresEDashboard.TipoFiltroDashboard;
import controller.ResultadoOperacao;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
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
import model.AvisoPrazo;
import model.ConversorData;
import model.ConversorDecimal;

import java.time.LocalDate;

/**
 * Classe de fronteira (View / Boundary) responsável pelo Caso de Uso 15 - Consultar Dashboard Gerencial.
 *
 * Requisitos atendidos:
 * - CU15 / RF8.4: Indicadores consolidados de área total vs área em cultivo, plantios ativos e custos,
 *   balanço financeiro de safras encerradas (COLHIDO) e contagem de manejos atrasados/urgentes/iminentes,
 *   com filtros por Todos os Períodos, Safra/Ano Civil e Período Personalizado (DD/MM/AAAA).
 */
public class DashboardGerencialInterface extends VBox {

    private final ControladorDeIndicadoresEDashboard controlador;
    private final ObservableList<AvisoPrazo> avisosLista = FXCollections.observableArrayList();

    private ComboBox<TipoFiltroDashboard> cmbFiltro;
    private TextField txtAnoCivil;
    private TextField txtDataInicial;
    private TextField txtDataFinal;
    private Label lblMensagemFeedback;
    private Label lblAvisoDados;

    private Label lblAreaValor;
    private Label lblAreaDetalhe;
    private Label lblPlantiosAtivosValor;
    private Label lblPlantiosAtivosDetalhe;
    private Label lblBalancoValor;
    private Label lblBalancoDetalhe;
    private Label lblManejosValor;
    private Label lblManejosDetalhe;

    public DashboardGerencialInterface(ControladorDeIndicadoresEDashboard controlador) {
        this.controlador = controlador;
        inicializarComponentes();
    }

    public void atualizar() {
        carregarDashboard();
    }

    private void carregarDashboard() {
        TipoFiltroDashboard filtro = cmbFiltro.getValue() != null
                ? cmbFiltro.getValue()
                : TipoFiltroDashboard.TODOS;

        ResultadoOperacao<ResumoDashboard> resultado = controlador.consultarDashboard(
                filtro,
                txtAnoCivil.getText(),
                txtDataInicial.getText(),
                txtDataFinal.getText()
        );

        if (!resultado.sucesso()) {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, resultado.msgErro(), true);
            return;
        }
        EstiloAgroGestao.ocultarMensagem(lblMensagemFeedback);

        ResumoDashboard r = resultado.valor();
        lblAreaValor.setText(ConversorDecimal.formatar(r.areaTotalPropriedades()) + " ha");
        lblAreaDetalhe.setText("Em cultivo: " + ConversorDecimal.formatar(r.areaEmCultivo()) + " ha");

        lblPlantiosAtivosValor.setText(String.valueOf(r.quantidadePlantiosAtivos()));
        lblPlantiosAtivosDetalhe.setText("Custo acumulado: R$ " + ConversorDecimal.formatar(r.custoAcumuladoPlantiosAtivos()));

        lblBalancoValor.setText("R$ " + ConversorDecimal.formatar(r.balancoFinanceiroColhidas()));
        lblBalancoDetalhe.setText("Safras colhidas: " + r.quantidadeSafrasColhidas()
                + " | Receita: R$ " + ConversorDecimal.formatar(r.receitaTotalColhidas())
                + " | Custos: R$ " + ConversorDecimal.formatar(r.custoTotalColhidas()));

        lblManejosValor.setText(String.valueOf(r.totalManejosIminentesOuAtrasados()));
        lblManejosDetalhe.setText("Atrasados: " + r.totalManejosAtrasados()
                + " | Urgentes (0-3d): " + r.totalManejosUrgentes()
                + " | Iminentes (4-7d): " + r.totalManejosIminentes());

        avisosLista.setAll(r.avisosAtencao());

        if (r.avisoSemDados() != null && !r.avisoSemDados().isEmpty()) {
            lblAvisoDados.setText(r.avisoSemDados());
            lblAvisoDados.setVisible(true);
            lblAvisoDados.setManaged(true);
        } else {
            lblAvisoDados.setVisible(false);
            lblAvisoDados.setManaged(false);
        }
    }

    private void inicializarComponentes() {
        this.setSpacing(16);
        this.setPadding(new Insets(4));

        VBox cabecalho = new VBox(4);
        cabecalho.getChildren().addAll(
                EstiloAgroGestao.criarTitulo("Dashboard Gerencial"),
                EstiloAgroGestao.criarSubtitulo("Visão consolidada de áreas, plantios ativos, balanço financeiro das safras encerradas e prazos de manejo.")
        );

        // Card de Filtros (RF8.4)
        VBox cardFiltros = EstiloAgroGestao.criarCard();
        Label lblTituloFiltro = new Label("Filtros de Período");
        lblTituloFiltro.setStyle("-fx-text-fill: #183D2B; -fx-font-size: 14.5px; -fx-font-weight: bold;");

        cmbFiltro = new ComboBox<>(FXCollections.observableArrayList(TipoFiltroDashboard.values()));
        cmbFiltro.setValue(TipoFiltroDashboard.TODOS);
        cmbFiltro.setPrefHeight(38);
        cmbFiltro.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D0D7DE; "
                + "-fx-border-radius: 8; -fx-background-radius: 8; -fx-font-size: 13px;");

        txtAnoCivil = EstiloAgroGestao.criarCampoTexto("Ex: " + LocalDate.now().getYear());
        txtAnoCivil.setPrefWidth(110);

        txtDataInicial = EstiloAgroGestao.criarCampoTexto("DD/MM/AAAA");
        txtDataInicial.setPrefWidth(135);

        txtDataFinal = EstiloAgroGestao.criarCampoTexto("DD/MM/AAAA");
        txtDataFinal.setPrefWidth(135);

        cmbFiltro.setOnAction(e -> atualizarEstadoCamposFiltro());
        atualizarEstadoCamposFiltro();

        Button btnAplicar = EstiloAgroGestao.criarBotaoPrimario("Aplicar Filtro");
        btnAplicar.setOnAction(e -> carregarDashboard());

        Button btnLimpar = EstiloAgroGestao.criarBotaoSecundario("Limpar Filtro");
        btnLimpar.setOnAction(e -> {
            cmbFiltro.setValue(TipoFiltroDashboard.TODOS);
            txtAnoCivil.clear();
            txtDataInicial.clear();
            txtDataFinal.clear();
            atualizarEstadoCamposFiltro();
            carregarDashboard();
        });

        HBox linhaFiltros = new HBox(12,
                new VBox(4, EstiloAgroGestao.criarRotuloCampo("Tipo de Filtro"), cmbFiltro),
                new VBox(4, EstiloAgroGestao.criarRotuloCampo("Ano Civil"), txtAnoCivil),
                new VBox(4, EstiloAgroGestao.criarRotuloCampo("Data Inicial"), txtDataInicial),
                new VBox(4, EstiloAgroGestao.criarRotuloCampo("Data Final"), txtDataFinal),
                new VBox(4, new Label(" "), new HBox(8, btnAplicar, btnLimpar))
        );
        linhaFiltros.setAlignment(Pos.BOTTOM_LEFT);

        lblMensagemFeedback = EstiloAgroGestao.criarRotuloFeedback();
        cardFiltros.getChildren().addAll(lblTituloFiltro, linhaFiltros, lblMensagemFeedback);

        lblAvisoDados = new Label();
        lblAvisoDados.setStyle("-fx-text-fill: #8A4B08; -fx-background-color: #FEF6E7; "
                + "-fx-padding: 8 12 8 12; -fx-background-radius: 6; -fx-font-size: 12.5px; -fx-font-weight: bold;");
        lblAvisoDados.setMaxWidth(Double.MAX_VALUE);
        lblAvisoDados.setWrapText(true);
        lblAvisoDados.setVisible(false);
        lblAvisoDados.setManaged(false);

        // Grade 2x2 de Cartões KPI
        GridPane gridKpis = new GridPane();
        gridKpis.setHgap(14);
        gridKpis.setVgap(14);

        lblAreaValor = new Label("0,00 ha");
        lblAreaDetalhe = new Label("Em cultivo: 0,00 ha");
        VBox kpiArea = criarKpiComDetalhe("Área Total vs. Área em Cultivo", lblAreaValor, lblAreaDetalhe);

        lblPlantiosAtivosValor = new Label("0");
        lblPlantiosAtivosDetalhe = new Label("Custo acumulado: R$ 0,00");
        VBox kpiAtivos = criarKpiComDetalhe("Plantios Ativos", lblPlantiosAtivosValor, lblPlantiosAtivosDetalhe);

        lblBalancoValor = new Label("R$ 0,00");
        lblBalancoDetalhe = new Label("Safras colhidas: 0");
        VBox kpiBalanco = criarKpiComDetalhe("Balanço Financeiro (Safras Encerradas)", lblBalancoValor, lblBalancoDetalhe);

        lblManejosValor = new Label("0");
        lblManejosDetalhe = new Label("Atrasados: 0 | Urgentes: 0 | Iminentes: 0");
        VBox kpiManejos = criarKpiComDetalhe("Manejos Iminentes / Atrasados (≤ 7 dias)", lblManejosValor, lblManejosDetalhe);

        GridPane.setHgrow(kpiArea, Priority.ALWAYS);
        GridPane.setHgrow(kpiAtivos, Priority.ALWAYS);
        GridPane.setHgrow(kpiBalanco, Priority.ALWAYS);
        GridPane.setHgrow(kpiManejos, Priority.ALWAYS);
        kpiArea.setMaxWidth(Double.MAX_VALUE);
        kpiAtivos.setMaxWidth(Double.MAX_VALUE);
        kpiBalanco.setMaxWidth(Double.MAX_VALUE);
        kpiManejos.setMaxWidth(Double.MAX_VALUE);

        gridKpis.add(kpiArea, 0, 0);
        gridKpis.add(kpiAtivos, 1, 0);
        gridKpis.add(kpiBalanco, 0, 1);
        gridKpis.add(kpiManejos, 1, 1);

        // Tabela rápida de atividades que requerem atenção
        VBox cardAvisos = EstiloAgroGestao.criarCard();
        Label lblTituloAvisos = new Label("Atividades que Requerem Atenção (Atrasadas, Urgentes e Iminentes)");
        lblTituloAvisos.setStyle("-fx-text-fill: #183D2B; -fx-font-size: 15px; -fx-font-weight: bold;");

        TableView<AvisoPrazo> tabela = criarTabelaAvisos();
        tabela.setItems(avisosLista);
        tabela.setPrefHeight(220);

        cardAvisos.getChildren().addAll(lblTituloAvisos, tabela);

        this.getChildren().addAll(cabecalho, cardFiltros, lblAvisoDados, gridKpis, cardAvisos);
    }

    private void atualizarEstadoCamposFiltro() {
        TipoFiltroDashboard filtro = cmbFiltro.getValue();
        boolean porAno = filtro == TipoFiltroDashboard.ANO_CIVIL;
        boolean porPeriodo = filtro == TipoFiltroDashboard.PERIODO_PERSONALIZADO;

        txtAnoCivil.setDisable(!porAno);
        txtDataInicial.setDisable(!porPeriodo);
        txtDataFinal.setDisable(!porPeriodo);
    }

    private VBox criarKpiComDetalhe(String titulo, Label lblValor, Label lblDetalhe) {
        VBox card = EstiloAgroGestao.criarCartaoIndicador(titulo, lblValor);
        lblDetalhe.setStyle("-fx-text-fill: #4A5D52; -fx-font-size: 12px;");
        lblDetalhe.setWrapText(true);
        card.getChildren().add(lblDetalhe);
        return card;
    }

    @SuppressWarnings("unchecked")
    private TableView<AvisoPrazo> criarTabelaAvisos() {
        TableView<AvisoPrazo> tabela = new TableView<>();
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setPlaceholder(new Label("Não há manejos atrasados, urgentes ou iminentes."));

        TableColumn<AvisoPrazo, String> colUrgencia = new TableColumn<>("Urgência");
        colUrgencia.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().nivelUrgencia().getRotulo()));
        colUrgencia.setMaxWidth(110);
        colUrgencia.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText(item);
                AvisoPrazo aviso = getTableRow() != null ? getTableRow().getItem() : null;
                if (aviso == null) {
                    setStyle("-fx-font-weight: bold;");
                    return;
                }
                switch (aviso.nivelUrgencia()) {
                    case ATRASADO -> setStyle("-fx-text-fill: #B42318; -fx-font-weight: bold;");
                    case URGENTE -> setStyle("-fx-text-fill: #C2410C; -fx-font-weight: bold;");
                    case IMINENTE -> setStyle("-fx-text-fill: #B54708; -fx-font-weight: bold;");
                    case NO_PRAZO -> setStyle("-fx-text-fill: #067647; -fx-font-weight: bold;");
                }
            }
        });

        TableColumn<AvisoPrazo, String> colDias = new TableColumn<>("Dias Rest.");
        colDias.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().diasRestantes())));
        colDias.setMaxWidth(90);

        TableColumn<AvisoPrazo, String> colAtividade = new TableColumn<>("Atividade");
        colAtividade.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().atividade()));

        TableColumn<AvisoPrazo, String> colPlantio = new TableColumn<>("Plantio");
        colPlantio.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().codigoPlantio()));
        colPlantio.setMaxWidth(95);

        TableColumn<AvisoPrazo, String> colTalhao = new TableColumn<>("Talhão");
        colTalhao.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().codigoTalhao()));
        colTalhao.setMaxWidth(95);

        TableColumn<AvisoPrazo, String> colData = new TableColumn<>("Data Prevista");
        colData.setCellValueFactory(d -> new SimpleStringProperty(ConversorData.formatar(d.getValue().dataPrevista())));
        colData.setMaxWidth(120);

        TableColumn<AvisoPrazo, String> colObs = new TableColumn<>("Observação");
        colObs.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().observacao()));

        tabela.getColumns().addAll(colUrgencia, colDias, colAtividade, colPlantio, colTalhao, colData, colObs);
        return tabela;
    }
}
