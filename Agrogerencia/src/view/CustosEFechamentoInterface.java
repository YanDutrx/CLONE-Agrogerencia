package view;

import controller.ControladorDeCustosEFechamento;
import controller.ControladorDeCustosEFechamento.ResultadoVerificacaoCarencia;
import controller.ResultadoOperacao;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import model.CategoriaDespesa;
import model.ConversorData;
import model.ConversorDecimal;
import model.DespesaPlantio;
import model.Plantio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Classe de fronteira (View / Boundary) responsável pelos Casos de Uso:
 * - CU12: Registrar Despesa de Plantio (RF7.1, RF7.2, F-07, RN-08)
 * - CU13: Realizar Fechamento de Safra (RF7.3 a RF7.7, RN-07, RN-08, RN-09)
 */
public class CustosEFechamentoInterface extends VBox {

    private final ControladorDeCustosEFechamento controlador;
    private final ObservableList<DespesaPlantio> despesasLista = FXCollections.observableArrayList();

    private ComboBox<Plantio> cmbPlantio;
    private Label lblCustoAcumulado;

    // CU12
    private TextField txtDataDespesa;
    private ComboBox<CategoriaDespesa> cmbCategoria;
    private TextField txtDescricaoDespesa;
    private TextField txtValorDespesa;
    private Label lblFeedbackDespesa;

    // CU13
    private TextField txtDataColheita;
    private Label lblUnidadeVolume;
    private TextField txtVolumeColhido;
    private TextField txtReceitaBruta;
    private Label lblFeedbackFechamento;

    public CustosEFechamentoInterface(ControladorDeCustosEFechamento controlador) {
        this.controlador = controlador;
        inicializarComponentes();
    }

    public void atualizar() {
        List<Plantio> ativos = controlador.listarPlantiosAtivosDoProdutor();
        Plantio atual = cmbPlantio.getValue();
        cmbPlantio.getItems().setAll(ativos);

        if (!ativos.isEmpty()) {
            Plantio sel = ativos.get(0);
            if (atual != null) {
                for (Plantio p : ativos) {
                    if (p.getCodigo().equalsIgnoreCase(atual.getCodigo())) {
                        sel = p;
                        break;
                    }
                }
            }
            cmbPlantio.setValue(sel);
            atualizarDadosPlantioSelecionado(sel);
        } else {
            cmbPlantio.setValue(null);
            despesasLista.clear();
            lblCustoAcumulado.setText("R$ 0,00");
            lblUnidadeVolume.setText("Volume Físico Produzido *");
        }
    }

    private void atualizarDadosPlantioSelecionado(Plantio plantio) {
        if (plantio == null) {
            despesasLista.clear();
            lblCustoAcumulado.setText("R$ 0,00");
            lblUnidadeVolume.setText("Volume Físico Produzido *");
            return;
        }
        despesasLista.setAll(controlador.listarDespesasPlantio(plantio.getCodigo()));
        BigDecimal total = controlador.calcularCustoAcumulado(plantio.getCodigo());
        lblCustoAcumulado.setText("R$ " + ConversorDecimal.formatar(total));
        lblUnidadeVolume.setText("Volume Produzido (" + plantio.getUnidadeMedidaCultura() + ") *");
    }

    private void inicializarComponentes() {
        this.setSpacing(16);
        this.setPadding(new Insets(4));

        VBox cabecalho = new VBox(4);
        cabecalho.getChildren().addAll(
                EstiloAgroGestao.criarTitulo("Custos e Fechamento de Safra"),
                EstiloAgroGestao.criarSubtitulo("Aproprie despesas operacionais e realize o fechamento da safra com conferência de carência fitossanitária.")
        );

        // Topo: Seleção de Plantio Ativo + Custo Acumulado
        lblCustoAcumulado = new Label("R$ 0,00");
        VBox cardCusto = EstiloAgroGestao.criarCartaoIndicador("Custo Acumulado do Plantio", lblCustoAcumulado);
        cardCusto.setMinWidth(260);

        VBox cardSel = EstiloAgroGestao.criarCard();
        cmbPlantio = new ComboBox<>();
        cmbPlantio.setPrefHeight(38);
        cmbPlantio.setMaxWidth(Double.MAX_VALUE);
        cmbPlantio.setPromptText("Nenhum plantio ativo");
        cmbPlantio.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D0D7DE; -fx-border-radius: 8; -fx-background-radius: 8;");
        cmbPlantio.setConverter(new StringConverter<>() {
            @Override
            public String toString(Plantio p) {
                return p == null ? "" : p.getCodigo() + " — " + p.getCodigoTalhao()
                        + " (" + p.getCulturaVariedadeFormatada() + ")";
            }

            @Override
            public Plantio fromString(String s) {
                return null;
            }
        });
        cmbPlantio.setOnAction(e -> atualizarDadosPlantioSelecionado(cmbPlantio.getValue()));
        cardSel.getChildren().addAll(EstiloAgroGestao.criarRotuloCampo("Selecione o Plantio Ativo"), cmbPlantio);
        HBox.setHgrow(cardSel, Priority.ALWAYS);

        HBox linhaTopo = new HBox(14, cardSel, cardCusto);
        linhaTopo.setAlignment(Pos.CENTER_LEFT);

        // Card 1: Despesa de Plantio (CU12)
        VBox cardDespesa = EstiloAgroGestao.criarCard();
        Label lblTituloDesp = new Label("Lançar Despesa de Plantio");
        lblTituloDesp.setStyle("-fx-text-fill: #183D2B; -fx-font-size: 15px; -fx-font-weight: bold;");

        GridPane gridDesp = new GridPane();
        gridDesp.setHgap(12);
        gridDesp.setVgap(10);

        txtDataDespesa = EstiloAgroGestao.criarCampoTexto("DD/MM/AAAA");
        txtDataDespesa.setText(ConversorData.formatar(LocalDate.now()));
        cmbCategoria = new ComboBox<>(FXCollections.observableArrayList(CategoriaDespesa.values()));
        cmbCategoria.setValue(CategoriaDespesa.INSUMOS);
        cmbCategoria.setPrefHeight(38);
        cmbCategoria.setMaxWidth(Double.MAX_VALUE);
        cmbCategoria.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D0D7DE; -fx-border-radius: 8; -fx-background-radius: 8;");
        txtDescricaoDespesa = EstiloAgroGestao.criarCampoTexto("Ex: Compra de sementes certificadas");
        txtValorDespesa = EstiloAgroGestao.criarCampoTexto("Ex: 450,00");

        VBox gData = new VBox(4, EstiloAgroGestao.criarRotuloCampo("Data da Despesa *"), txtDataDespesa);
        VBox gCat = new VBox(4, EstiloAgroGestao.criarRotuloCampo("Categoria *"), cmbCategoria);
        VBox gDesc = new VBox(4, EstiloAgroGestao.criarRotuloCampo("Descrição *"), txtDescricaoDespesa);
        VBox gVal = new VBox(4, EstiloAgroGestao.criarRotuloCampo("Valor (R$) *"), txtValorDespesa);

        GridPane.setHgrow(gData, Priority.ALWAYS);
        GridPane.setHgrow(gCat, Priority.ALWAYS);
        GridPane.setHgrow(gDesc, Priority.ALWAYS);
        GridPane.setHgrow(gVal, Priority.ALWAYS);

        gridDesp.add(gData, 0, 0);
        gridDesp.add(gCat, 1, 0);
        gridDesp.add(gDesc, 0, 1);
        gridDesp.add(gVal, 1, 1);

        lblFeedbackDespesa = EstiloAgroGestao.criarRotuloFeedback();

        Button btnRegistrarDespesa = EstiloAgroGestao.criarBotaoPrimario("Registrar Despesa");
        btnRegistrarDespesa.setOnAction(e -> acionarRegistroDespesa());

        TableView<DespesaPlantio> tabelaDespesas = criarTabelaDespesas();
        tabelaDespesas.setItems(despesasLista);
        tabelaDespesas.setPrefHeight(175);

        cardDespesa.getChildren().addAll(
                lblTituloDesp, gridDesp, lblFeedbackDespesa, btnRegistrarDespesa, tabelaDespesas);

        // Card 2: Fechamento de Safra (CU13)
        VBox cardFech = EstiloAgroGestao.criarCard();
        Label lblTituloFech = new Label("Realizar Fechamento de Safra");
        lblTituloFech.setStyle("-fx-text-fill: #183D2B; -fx-font-size: 15px; -fx-font-weight: bold;");

        txtDataColheita = EstiloAgroGestao.criarCampoTexto("DD/MM/AAAA");
        txtDataColheita.setText(ConversorData.formatar(LocalDate.now()));
        lblUnidadeVolume = EstiloAgroGestao.criarRotuloCampo("Volume Físico Produzido *");
        txtVolumeColhido = EstiloAgroGestao.criarCampoTexto("Ex: 120,00");
        txtReceitaBruta = EstiloAgroGestao.criarCampoTexto("Ex: 8500,00");

        HBox linhaFech = new HBox(12,
                new VBox(4, EstiloAgroGestao.criarRotuloCampo("Data Efetiva da Colheita *"), txtDataColheita),
                new VBox(4, lblUnidadeVolume, txtVolumeColhido),
                new VBox(4, EstiloAgroGestao.criarRotuloCampo("Receita Bruta (R$) *"), txtReceitaBruta)
        );
        for (javafx.scene.Node n : linhaFech.getChildren()) {
            HBox.setHgrow(n, Priority.ALWAYS);
        }

        lblFeedbackFechamento = EstiloAgroGestao.criarRotuloFeedback();

        Button btnFecharSafra = EstiloAgroGestao.criarBotaoPrimario("Realizar Fechamento de Safra");
        btnFecharSafra.setOnAction(e -> acionarFechamentoSafra());

        cardFech.getChildren().addAll(lblTituloFech, linhaFech, lblFeedbackFechamento, btnFecharSafra);

        this.getChildren().addAll(cabecalho, linhaTopo, cardDespesa, cardFech);
        atualizar();
    }

    private void acionarRegistroDespesa() {
        Plantio plantio = cmbPlantio.getValue();
        ResultadoOperacao<BigDecimal> res = controlador.registrarDespesa(
                plantio != null ? plantio.getCodigo() : null,
                txtDataDespesa.getText(),
                cmbCategoria.getValue(),
                txtDescricaoDespesa.getText(),
                txtValorDespesa.getText()
        );
        if (res.sucesso()) {
            EstiloAgroGestao.exibirMensagem(
                    lblFeedbackDespesa,
                    "Despesa registrada com sucesso! Custo acumulado atualizado: R$ "
                            + ConversorDecimal.formatar(res.valor()) + ".",
                    false
            );
            txtDescricaoDespesa.clear();
            txtValorDespesa.clear();
            atualizarDadosPlantioSelecionado(plantio);
        } else {
            EstiloAgroGestao.exibirMensagem(lblFeedbackDespesa, res.msgErro(), true);
        }
    }

    private void acionarFechamentoSafra() {
        Plantio plantio = cmbPlantio.getValue();
        String codigo = plantio != null ? plantio.getCodigo() : null;

        ResultadoOperacao<ResultadoVerificacaoCarencia> check =
                controlador.verificarCarenciaParaColheita(codigo, txtDataColheita.getText());
        if (!check.sucesso()) {
            EstiloAgroGestao.exibirMensagem(lblFeedbackFechamento, check.msgErro(), true);
            return;
        }

        boolean confirmouCarencia = false;
        if (check.valor().emCarencia()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Alerta Crítico de Carência Fitossanitária (RN-07 / RF7.5)");
            alert.setHeaderText("Período de carência do defensivo ainda não expirou!");
            alert.setContentText(check.valor().mensagemAlerta()
                    + "\n\nDeseja confirmar expressamente o fechamento da safra mesmo assim?");
            ButtonType btnConfirmar = new ButtonType("Confirmar Fechamento Mesmo Assim");
            ButtonType btnCancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
            alert.getButtonTypes().setAll(btnConfirmar, btnCancelar);

            Optional<ButtonType> escolha = alert.showAndWait();
            if (escolha.isEmpty() || escolha.get() != btnConfirmar) {
                EstiloAgroGestao.exibirMensagem(
                        lblFeedbackFechamento,
                        "Fechamento cancelado pelo produtor diante do alerta de carência fitossanitária.",
                        true
                );
                return;
            }
            confirmouCarencia = true;
        }

        ResultadoOperacao<Plantio> res = controlador.realizarFechamentoSafra(
                codigo,
                txtDataColheita.getText(),
                txtVolumeColhido.getText(),
                txtReceitaBruta.getText(),
                confirmouCarencia
        );

        if (res.sucesso()) {
            Plantio fechado = res.valor();
            EstiloAgroGestao.exibirMensagem(
                    lblFeedbackFechamento,
                    "Safra " + fechado.getCodigo() + " encerrada como COLHIDO! Ciclo real: "
                            + fechado.getTempoRealCicloDias() + " dia(s). Talhão "
                            + fechado.getCodigoTalhao() + " liberado para DISPONÍVEL.",
                    false
            );
            txtVolumeColhido.clear();
            txtReceitaBruta.clear();
            atualizar();
        } else {
            EstiloAgroGestao.exibirMensagem(lblFeedbackFechamento, res.msgErro(), true);
        }
    }

    @SuppressWarnings("unchecked")
    private TableView<DespesaPlantio> criarTabelaDespesas() {
        TableView<DespesaPlantio> tabela = new TableView<>();
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setPlaceholder(new Label("Nenhuma despesa registrada para este plantio."));

        TableColumn<DespesaPlantio, String> colCod = new TableColumn<>("Código");
        colCod.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colCod.setMaxWidth(95);

        TableColumn<DespesaPlantio, String> colData = new TableColumn<>("Data");
        colData.setCellValueFactory(d -> new SimpleStringProperty(ConversorData.formatar(d.getValue().getDataDespesa())));
        colData.setMaxWidth(115);

        TableColumn<DespesaPlantio, String> colCat = new TableColumn<>("Categoria");
        colCat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCategoria().getRotulo()));
        colCat.setMaxWidth(130);

        TableColumn<DespesaPlantio, String> colDesc = new TableColumn<>("Descrição");
        colDesc.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDescricao()));

        TableColumn<DespesaPlantio, String> colValor = new TableColumn<>("Valor (R$)");
        colValor.setCellValueFactory(d -> new SimpleStringProperty(
                "R$ " + ConversorDecimal.formatar(d.getValue().getValorReais())));
        colValor.setMaxWidth(130);

        tabela.getColumns().addAll(colCod, colData, colCat, colDesc, colValor);
        return tabela;
    }
}
