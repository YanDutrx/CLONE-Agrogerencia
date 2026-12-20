package view;

import controller.ControladorDeManejosEPrazos;
import controller.ControladorDeManejosEPrazos.ResultadoPrecipitacao;
import controller.ResultadoOperacao;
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
import javafx.util.StringConverter;
import model.ConversorData;
import model.ConversorDecimal;
import model.ManejoAgricola;
import model.Plantio;
import model.PrecipitacaoPluviometrica;
import model.PropriedadeRural;
import model.TipoManejo;
import model.UnidadeInsumo;

import java.time.LocalDate;
import java.util.List;

/**
 * Classe de fronteira (View / Boundary) responsável pelos Casos de Uso:
 * - CU09: Registrar Manejo Agrícola (RF6.1 completo com Unidade de Medida e Insumo obrigatório)
 * - CU10: Registrar Precipitação Pluviométrica (RF6.5 / RF5.4 / RF5.5 / RN-05)
 */
public class ManejosEChuvasInterface extends VBox {

    private final ControladorDeManejosEPrazos controlador;
    private final ObservableList<ManejoAgricola> historicoManejos = FXCollections.observableArrayList();
    private final ObservableList<PrecipitacaoPluviometrica> historicoChuvas = FXCollections.observableArrayList();

    // Componentes CU09
    private ComboBox<Plantio> cmbPlantio;
    private ComboBox<TipoManejo> cmbTipoManejo;
    private TextField txtDataManejo;
    private TextField txtInsumo;
    private ComboBox<UnidadeInsumo> cmbUnidadeInsumo;
    private TextField txtQuantidade;
    private Label lblFeedbackManejo;

    // Componentes CU10
    private ComboBox<PropriedadeRural> cmbPropriedade;
    private TextField txtDataChuva;
    private TextField txtVolumeChuva;
    private Label lblFeedbackChuva;

    public ManejosEChuvasInterface(ControladorDeManejosEPrazos controlador) {
        this.controlador = controlador;
        inicializarComponentes();
    }

    public void atualizar() {
        List<Plantio> ativos = controlador.listarPlantiosAtivosDoProdutor();
        Plantio plantioAtual = cmbPlantio.getValue();
        cmbPlantio.getItems().setAll(ativos);
        if (!ativos.isEmpty()) {
            Plantio sel = ativos.get(0);
            if (plantioAtual != null) {
                for (Plantio p : ativos) {
                    if (p.getCodigo().equalsIgnoreCase(plantioAtual.getCodigo())) {
                        sel = p;
                        break;
                    }
                }
            }
            cmbPlantio.setValue(sel);
            historicoManejos.setAll(controlador.listarHistoricoManejos(sel.getCodigo()));
        } else {
            historicoManejos.clear();
        }

        List<PropriedadeRural> props = controlador.listarPropriedadesDoProdutor();
        PropriedadeRural propAtual = cmbPropriedade.getValue();
        cmbPropriedade.getItems().setAll(props);
        if (!props.isEmpty()) {
            PropriedadeRural sel = props.get(0);
            if (propAtual != null) {
                for (PropriedadeRural p : props) {
                    if (p.getIdentificador().equalsIgnoreCase(propAtual.getIdentificador())) {
                        sel = p;
                        break;
                    }
                }
            }
            cmbPropriedade.setValue(sel);
            historicoChuvas.setAll(controlador.listarPrecipitacoes(sel.getIdentificador()));
        } else {
            historicoChuvas.clear();
        }
    }

    private void inicializarComponentes() {
        this.setSpacing(18);
        this.setPadding(new Insets(4));

        VBox cabecalho = new VBox(4);
        cabecalho.getChildren().addAll(
                EstiloAgroGestao.criarTitulo("Manejos Agrícolas e Precipitações"),
                EstiloAgroGestao.criarSubtitulo("Registre intervenções de campo e chuvas diárias com amortecimento automático da irrigação ≥ 10 mm.")
        );

        // Card 1: Manejo Agrícola (CU09)
        VBox cardManejo = EstiloAgroGestao.criarCard();
        Label lblTituloMan = new Label("Apontamento de Manejo Agrícola");
        lblTituloMan.setStyle("-fx-text-fill: #183D2B; -fx-font-size: 15px; -fx-font-weight: bold;");

        GridPane gridMan = new GridPane();
        gridMan.setHgap(12);
        gridMan.setVgap(10);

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
        cmbPlantio.setOnAction(e -> {
            Plantio sel = cmbPlantio.getValue();
            if (sel != null) {
                historicoManejos.setAll(controlador.listarHistoricoManejos(sel.getCodigo()));
            }
        });

        cmbTipoManejo = new ComboBox<>(FXCollections.observableArrayList(TipoManejo.values()));
        cmbTipoManejo.setValue(TipoManejo.IRRIGACAO);
        cmbTipoManejo.setPrefHeight(38);
        cmbTipoManejo.setMaxWidth(Double.MAX_VALUE);
        cmbTipoManejo.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D0D7DE; -fx-border-radius: 8; -fx-background-radius: 8;");

        txtDataManejo = EstiloAgroGestao.criarCampoTexto("DD/MM/AAAA");
        txtDataManejo.setText(ConversorData.formatar(LocalDate.now()));
        txtInsumo = EstiloAgroGestao.criarCampoTexto("Ex: Água, Ureia NPK, Fungicida");

        cmbUnidadeInsumo = new ComboBox<>(FXCollections.observableArrayList(UnidadeInsumo.values()));
        cmbUnidadeInsumo.setValue(UnidadeInsumo.LITROS);
        cmbUnidadeInsumo.setPrefHeight(38);
        cmbUnidadeInsumo.setMaxWidth(Double.MAX_VALUE);
        cmbUnidadeInsumo.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D0D7DE; -fx-border-radius: 8; -fx-background-radius: 8;");

        txtQuantidade = EstiloAgroGestao.criarCampoTexto("Ex: 150,00");

        VBox gPl = new VBox(4, EstiloAgroGestao.criarRotuloCampo("Plantio Ativo *"), cmbPlantio);
        VBox gTipo = new VBox(4, EstiloAgroGestao.criarRotuloCampo("Tipo de Ação *"), cmbTipoManejo);
        VBox gDt = new VBox(4, EstiloAgroGestao.criarRotuloCampo("Data de Execução *"), txtDataManejo);
        VBox gIns = new VBox(4, EstiloAgroGestao.criarRotuloCampo("Insumo Utilizado *"), txtInsumo);
        VBox gUni = new VBox(4, EstiloAgroGestao.criarRotuloCampo("Unidade *"), cmbUnidadeInsumo);
        VBox gQtd = new VBox(4, EstiloAgroGestao.criarRotuloCampo("Quantidade Aplicada *"), txtQuantidade);

        GridPane.setHgrow(gPl, Priority.ALWAYS);
        GridPane.setHgrow(gTipo, Priority.ALWAYS);
        GridPane.setHgrow(gDt, Priority.ALWAYS);
        GridPane.setHgrow(gIns, Priority.ALWAYS);
        GridPane.setHgrow(gUni, Priority.ALWAYS);
        GridPane.setHgrow(gQtd, Priority.ALWAYS);

        gridMan.add(gPl, 0, 0, 2, 1);
        gridMan.add(gTipo, 2, 0);
        gridMan.add(gDt, 0, 1);
        gridMan.add(gIns, 1, 1);
        gridMan.add(gUni, 2, 1);
        gridMan.add(gQtd, 3, 1);

        lblFeedbackManejo = EstiloAgroGestao.criarRotuloFeedback();

        Button btnRegistrarManejo = EstiloAgroGestao.criarBotaoPrimario("Registrar Manejo");
        btnRegistrarManejo.setOnAction(e -> acionarRegistroManejo());

        TableView<ManejoAgricola> tabelaManejos = criarTabelaManejos();
        tabelaManejos.setItems(historicoManejos);
        tabelaManejos.setPrefHeight(180);

        cardManejo.getChildren().addAll(
                lblTituloMan, gridMan, lblFeedbackManejo, btnRegistrarManejo,
                EstiloAgroGestao.criarRotuloCampo("Histórico Rastreável de Manejos do Plantio Selecionado"),
                tabelaManejos
        );

        // Card 2: Precipitação Pluviométrica (CU10)
        VBox cardChuva = EstiloAgroGestao.criarCard();
        Label lblTituloChuva = new Label("Registro de Precipitação Pluviométrica");
        lblTituloChuva.setStyle("-fx-text-fill: #183D2B; -fx-font-size: 15px; -fx-font-weight: bold;");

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
                historicoChuvas.setAll(controlador.listarPrecipitacoes(sel.getIdentificador()));
            }
        });

        txtDataChuva = EstiloAgroGestao.criarCampoTexto("DD/MM/AAAA");
        txtDataChuva.setText(ConversorData.formatar(LocalDate.now()));
        txtVolumeChuva = EstiloAgroGestao.criarCampoTexto("Ex: 15,50");

        Button btnRegistrarChuva = EstiloAgroGestao.criarBotaoPrimario("Registrar Precipitação");
        btnRegistrarChuva.setOnAction(e -> acionarRegistroChuva());

        HBox linhaChuva = new HBox(12,
                new VBox(4, EstiloAgroGestao.criarRotuloCampo("Propriedade Rural *"), cmbPropriedade),
                new VBox(4, EstiloAgroGestao.criarRotuloCampo("Data da Chuva *"), txtDataChuva),
                new VBox(4, EstiloAgroGestao.criarRotuloCampo("Volume (mm) *"), txtVolumeChuva),
                new VBox(4, new Label(" "), btnRegistrarChuva)
        );
        linhaChuva.setAlignment(Pos.BOTTOM_LEFT);
        HBox.setHgrow(linhaChuva.getChildren().get(0), Priority.ALWAYS);

        lblFeedbackChuva = EstiloAgroGestao.criarRotuloFeedback();

        TableView<PrecipitacaoPluviometrica> tabelaChuvas = criarTabelaChuvas();
        tabelaChuvas.setItems(historicoChuvas);
        tabelaChuvas.setPrefHeight(170);

        cardChuva.getChildren().addAll(
                lblTituloChuva, linhaChuva, lblFeedbackChuva,
                EstiloAgroGestao.criarRotuloCampo("Histórico Pluviométrico da Propriedade"),
                tabelaChuvas
        );

        this.getChildren().addAll(cabecalho, cardManejo, cardChuva);
        atualizar();
    }

    private void acionarRegistroManejo() {
        Plantio plantio = cmbPlantio.getValue();
        ResultadoOperacao<ManejoAgricola> res = controlador.registrarManejo(
                plantio != null ? plantio.getCodigo() : null,
                cmbTipoManejo.getValue(),
                txtDataManejo.getText(),
                txtInsumo.getText(),
                cmbUnidadeInsumo.getValue(),
                txtQuantidade.getText()
        );
        if (res.sucesso()) {
            ManejoAgricola m = res.valor();
            EstiloAgroGestao.exibirMensagem(
                    lblFeedbackManejo,
                    "Manejo " + m.getCodigo() + " (" + m.getTipoAcao().getRotulo()
                            + ") registrado! Próximo vencimento recalculado no Quadro de Avisos.",
                    false
            );
            txtInsumo.clear();
            txtQuantidade.clear();
            if (plantio != null) {
                historicoManejos.setAll(controlador.listarHistoricoManejos(plantio.getCodigo()));
            }
        } else {
            EstiloAgroGestao.exibirMensagem(lblFeedbackManejo, res.msgErro(), true);
        }
    }

    private void acionarRegistroChuva() {
        PropriedadeRural prop = cmbPropriedade.getValue();
        ResultadoOperacao<ResultadoPrecipitacao> res = controlador.registrarPrecipitacao(
                prop != null ? prop.getIdentificador() : null,
                txtDataChuva.getText(),
                txtVolumeChuva.getText()
        );
        if (res.sucesso()) {
            ResultadoPrecipitacao rp = res.valor();
            StringBuilder msg = new StringBuilder("Precipitação " + rp.precipitacao().getCodigo()
                    + " (" + ConversorDecimal.formatar(rp.precipitacao().getVolumeMm()) + " mm em "
                    + ConversorData.formatar(rp.precipitacao().getDataPrecipitacao()) + ") registrada.");
            if (!rp.precipitacao().isSignificativa()) {
                msg.append(" Volume abaixo de 10 mm: datas de irrigação mantidas.");
            } else if (!rp.afetouAlgumPlantio()) {
                msg.append(" Nenhum plantio ativo teve prazo de irrigação alterado por esta chuva.");
            } else {
                msg.append(" Adiamento(s) de irrigação efetuado(s):\n");
                for (String linha : rp.adiamentosEfetuados()) {
                    msg.append("• ").append(linha).append("\n");
                }
            }
            EstiloAgroGestao.exibirMensagem(lblFeedbackChuva, msg.toString().trim(), false);
            txtVolumeChuva.clear();
            if (prop != null) {
                historicoChuvas.setAll(controlador.listarPrecipitacoes(prop.getIdentificador()));
            }
        } else {
            EstiloAgroGestao.exibirMensagem(lblFeedbackChuva, res.msgErro(), true);
        }
    }

    @SuppressWarnings("unchecked")
    private TableView<ManejoAgricola> criarTabelaManejos() {
        TableView<ManejoAgricola> tabela = new TableView<>();
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setPlaceholder(new Label("Nenhum manejo registrado para este plantio."));

        TableColumn<ManejoAgricola, String> colCod = new TableColumn<>("Código");
        colCod.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colCod.setMaxWidth(95);

        TableColumn<ManejoAgricola, String> colData = new TableColumn<>("Data");
        colData.setCellValueFactory(d -> new SimpleStringProperty(ConversorData.formatar(d.getValue().getDataExecucao())));
        colData.setMaxWidth(115);

        TableColumn<ManejoAgricola, String> colTipo = new TableColumn<>("Tipo de Ação");
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipoAcao().getRotulo()));

        TableColumn<ManejoAgricola, String> colInsumo = new TableColumn<>("Insumo Utilizado");
        colInsumo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getInsumoUtilizado()));

        TableColumn<ManejoAgricola, String> colQtd = new TableColumn<>("Quantidade");
        colQtd.setCellValueFactory(d -> new SimpleStringProperty(
                ConversorDecimal.formatar(d.getValue().getQuantidadeAplicada())
                        + " " + d.getValue().getUnidadeMedida().getRotulo()));

        tabela.getColumns().addAll(colCod, colData, colTipo, colInsumo, colQtd);
        return tabela;
    }

    @SuppressWarnings("unchecked")
    private TableView<PrecipitacaoPluviometrica> criarTabelaChuvas() {
        TableView<PrecipitacaoPluviometrica> tabela = new TableView<>();
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setPlaceholder(new Label("Nenhuma precipitação registrada para esta propriedade."));

        TableColumn<PrecipitacaoPluviometrica, String> colCod = new TableColumn<>("Código");
        colCod.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colCod.setMaxWidth(95);

        TableColumn<PrecipitacaoPluviometrica, String> colData = new TableColumn<>("Data");
        colData.setCellValueFactory(d -> new SimpleStringProperty(ConversorData.formatar(d.getValue().getDataPrecipitacao())));
        colData.setMaxWidth(120);

        TableColumn<PrecipitacaoPluviometrica, String> colVol = new TableColumn<>("Volume (mm)");
        colVol.setCellValueFactory(d -> new SimpleStringProperty(
                ConversorDecimal.formatar(d.getValue().getVolumeMm()) + " mm"));
        colVol.setMaxWidth(120);

        TableColumn<PrecipitacaoPluviometrica, String> colClass = new TableColumn<>("Efeito no Motor de Prazos");
        colClass.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().isSignificativa()
                        ? "Significativa (≥ 10 mm) — Amortece irrigação"
                        : "Abaixo de 10 mm — Sem amortecimento"));

        tabela.getColumns().addAll(colCod, colData, colVol, colClass);
        return tabela;
    }
}
