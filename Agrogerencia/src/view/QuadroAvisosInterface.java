package view;

import controller.ControladorDeManejosEPrazos;
import controller.ResultadoOperacao;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.AvisoPrazo;
import model.ConversorData;
import model.NivelUrgenciaAviso;

import java.util.List;

/**
 * Classe de fronteira (View / Boundary) responsável pelo Caso de Uso 08 - Consultar Quadro de Avisos e Prazos.
 *
 * Exibe todas as atividades dos plantios ativos ordenadas crescentemente pelos dias restantes,
 * destacando Atrasadas (< 0d), Urgentes (0–3d), Iminentes (4–7d) e adiamentos por chuva >= 10 mm.
 */
public class QuadroAvisosInterface extends VBox {

    private final ControladorDeManejosEPrazos controlador;
    private final ObservableList<AvisoPrazo> avisosLista = FXCollections.observableArrayList();

    private Label lblQtdAtrasados;
    private Label lblQtdUrgentes;
    private Label lblQtdIminentes;
    private Label lblQtdTotalAtencao;
    private Label lblFeedback;

    public QuadroAvisosInterface(ControladorDeManejosEPrazos controlador) {
        this.controlador = controlador;
        inicializarComponentes();
    }

    public void atualizar() {
        ResultadoOperacao<List<AvisoPrazo>> resultado = controlador.consultarQuadroAvisos();
        if (!resultado.sucesso()) {
            avisosLista.clear();
            EstiloAgroGestao.exibirMensagem(lblFeedback, resultado.msgErro(), true);
            return;
        }
        List<AvisoPrazo> avisos = resultado.valor();
        avisosLista.setAll(avisos);

        int atrasados = 0;
        int urgentes = 0;
        int iminentes = 0;
        for (AvisoPrazo aviso : avisos) {
            if (aviso.nivelUrgencia() == NivelUrgenciaAviso.ATRASADO) {
                atrasados++;
            } else if (aviso.nivelUrgencia() == NivelUrgenciaAviso.URGENTE) {
                urgentes++;
            } else if (aviso.nivelUrgencia() == NivelUrgenciaAviso.IMINENTE) {
                iminentes++;
            }
        }

        lblQtdAtrasados.setText(String.valueOf(atrasados));
        lblQtdUrgentes.setText(String.valueOf(urgentes));
        lblQtdIminentes.setText(String.valueOf(iminentes));
        lblQtdTotalAtencao.setText(String.valueOf(atrasados + urgentes + iminentes));

        if (avisos.isEmpty()) {
            EstiloAgroGestao.exibirMensagem(lblFeedback, "Não há plantios ativos no momento.", false);
        } else {
            EstiloAgroGestao.ocultarMensagem(lblFeedback);
        }
    }

    private void inicializarComponentes() {
        this.setSpacing(16);
        this.setPadding(new Insets(4));

        VBox cabecalho = new VBox(4);
        cabecalho.getChildren().addAll(
                EstiloAgroGestao.criarTitulo("Quadro de Avisos e Prazos"),
                EstiloAgroGestao.criarSubtitulo("Atividades ordenadas por urgência (atrasadas no topo): Atrasado (< 0d) • Urgente (0–3d) • Iminente (4–7d) • No Prazo (> 7d).")
        );

        lblQtdAtrasados = new Label("0");
        lblQtdUrgentes = new Label("0");
        lblQtdIminentes = new Label("0");
        lblQtdTotalAtencao = new Label("0");

        VBox cardAtr = EstiloAgroGestao.criarCartaoIndicador("Atrasados (< 0d)", lblQtdAtrasados);
        VBox cardUrg = EstiloAgroGestao.criarCartaoIndicador("Urgentes (0–3d)", lblQtdUrgentes);
        VBox cardImin = EstiloAgroGestao.criarCartaoIndicador("Iminentes (4–7d)", lblQtdIminentes);
        VBox cardTotal = EstiloAgroGestao.criarCartaoIndicador("Total em Atenção", lblQtdTotalAtencao);

        lblQtdAtrasados.setStyle("-fx-text-fill: #B42318; -fx-font-size: 22px; -fx-font-weight: bold;");
        lblQtdUrgentes.setStyle("-fx-text-fill: #C2410C; -fx-font-size: 22px; -fx-font-weight: bold;");
        lblQtdIminentes.setStyle("-fx-text-fill: #B54708; -fx-font-size: 22px; -fx-font-weight: bold;");

        HBox.setHgrow(cardAtr, Priority.ALWAYS);
        HBox.setHgrow(cardUrg, Priority.ALWAYS);
        HBox.setHgrow(cardImin, Priority.ALWAYS);
        HBox.setHgrow(cardTotal, Priority.ALWAYS);
        HBox linhaResumo = new HBox(12, cardAtr, cardUrg, cardImin, cardTotal);

        VBox cardTabela = EstiloAgroGestao.criarCard();
        HBox topoTabela = new HBox(12);
        topoTabela.setAlignment(Pos.CENTER_LEFT);
        Label lblTitulo = new Label("Calendário Operacional Consolidado");
        lblTitulo.setStyle("-fx-text-fill: #183D2B; -fx-font-size: 15px; -fx-font-weight: bold;");
        HBox esp = new HBox();
        HBox.setHgrow(esp, Priority.ALWAYS);
        Button btnRecalcular = EstiloAgroGestao.criarBotaoSecundario("Recalcular / Atualizar Quadro");
        btnRecalcular.setOnAction(e -> atualizar());
        topoTabela.getChildren().addAll(lblTitulo, esp, btnRecalcular);

        lblFeedback = EstiloAgroGestao.criarRotuloFeedback();

        TableView<AvisoPrazo> tabela = criarTabelaAvisos();
        tabela.setItems(avisosLista);
        tabela.setPrefHeight(360);

        cardTabela.getChildren().addAll(topoTabela, lblFeedback, tabela);
        this.getChildren().addAll(cabecalho, linhaResumo, cardTabela);
        atualizar();
    }

    @SuppressWarnings("unchecked")
    private TableView<AvisoPrazo> criarTabelaAvisos() {
        TableView<AvisoPrazo> tabela = new TableView<>();
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setPlaceholder(new Label("Não há plantios ativos com atividades pendentes."));

        TableColumn<AvisoPrazo, String> colUrgencia = new TableColumn<>("Urgência");
        colUrgencia.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().nivelUrgencia().getRotulo()));
        colUrgencia.setMaxWidth(105);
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
        colPlantio.setMaxWidth(90);

        TableColumn<AvisoPrazo, String> colTalhao = new TableColumn<>("Talhão");
        colTalhao.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().codigoTalhao()));
        colTalhao.setMaxWidth(90);

        TableColumn<AvisoPrazo, String> colCultura = new TableColumn<>("Cultura / Variedade");
        colCultura.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().culturaVariedade()));

        TableColumn<AvisoPrazo, String> colData = new TableColumn<>("Data Prevista");
        colData.setCellValueFactory(d -> new SimpleStringProperty(ConversorData.formatar(d.getValue().dataPrevista())));
        colData.setMaxWidth(115);

        TableColumn<AvisoPrazo, String> colObs = new TableColumn<>("Observação");
        colObs.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().observacao()));

        tabela.getColumns().addAll(
                colUrgencia, colDias, colAtividade, colPlantio, colTalhao, colCultura, colData, colObs);
        return tabela;
    }
}
