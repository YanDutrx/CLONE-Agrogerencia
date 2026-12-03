package view;

import controller.ControladorDeGerenciarCulturas;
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
import model.CulturaAgricola;

import java.util.List;

/**
 * Classe de fronteira (View / Boundary) responsável pelo Caso de Uso 05 - Gerenciar Culturas Agrícolas.
 *
 * Segue estritamente os Diagramas de Colaboração do CU05:
 * - {@link #acessarCulturas()} (DSS05/05.1/05.2 - acessarCulturas)
 * - {@link #cadastrarCulturas(String, String, String, String, String, String, String, String)} (CU05 - cadastrarCulturas)
 * - {@link #editarCultura(String, String, String, String, String, String, String, String)} (CU05 - editarCultura)
 */
public class GerenciarCulturasInterface extends VBox {

    private final ControladorDeGerenciarCulturas controlador;
    private final ObservableList<CulturaAgricola> culturasLista = FXCollections.observableArrayList();

    private TableView<CulturaAgricola> tabelaCulturas;
    private TextField txtNome;
    private TextField txtVariedade;
    private TextField txtCicloMedio;
    private TextField txtIntervaloRega;
    private TextField txtIntervaloAdubacao;
    private TextField txtIntervaloDefensivo;
    private TextField txtPeriodoCarencia;
    private ComboBox<String> cmbUnidadeMedida;

    private Label lblModoFormulario;
    private Label lblMensagemFeedback;
    private Button btnCadastrar;
    private Button btnSalvarEdicao;

    public GerenciarCulturasInterface(ControladorDeGerenciarCulturas controlador) {
        this.controlador = controlador;
        inicializarComponentes();
    }

    /**
     * Consulta e apresenta o catálogo de culturas agrícolas (DSS05 - acessarCulturas).
     */
    public void acessarCulturas() {
        ResultadoOperacao<List<CulturaAgricola>> resultado = controlador.consultarCulturas();
        if (!resultado.sucesso()) {
            culturasLista.clear();
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, resultado.msgErro(), true);
            return;
        }
        culturasLista.setAll(resultado.valor());
        if (resultado.valor().isEmpty()) {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, "Não há culturas agrícolas cadastradas.", false);
        }
    }

    /**
     * Cadastra uma nova cultura ou variedade no catálogo (CU05 - cadastrarCulturas).
     */
    public void cadastrarCulturas(
            String nome,
            String variedade,
            String cicloMedio,
            String intervaloPadrao,
            String intervaloAdubacao,
            String intervaloDefensivo,
            String periodoCarenciaDefensivo,
            String unidadeMedida) {

        boolean formatoValido = validarFormatoDadosCultura(
                nome, variedade, cicloMedio, intervaloPadrao,
                intervaloAdubacao, intervaloDefensivo, periodoCarenciaDefensivo, unidadeMedida);

        if (formatoValido) {
            ResultadoOperacao<List<CulturaAgricola>> resultado = controlador.cadastrarCultura(
                    nome, variedade, cicloMedio, intervaloPadrao,
                    intervaloAdubacao, intervaloDefensivo, periodoCarenciaDefensivo, unidadeMedida);

            if (resultado.sucesso()) {
                culturasLista.setAll(resultado.valor());
                EstiloAgroGestao.exibirMensagem(
                        lblMensagemFeedback,
                        "Cultura '" + nome.trim() + " - " + variedade.trim() + "' cadastrada com sucesso no catálogo!",
                        false
                );
                limparFormulario();
            } else {
                EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, resultado.msgErro(), true);
            }
        }
    }

    /**
     * Edita os parâmetros agronômicos de uma cultura existente, afetando apenas plantios futuros (RF3.3).
     */
    public void editarCultura(
            String nome,
            String variedade,
            String cicloMedio,
            String intervaloPadrao,
            String intervaloAdubacao,
            String intervaloDefensivo,
            String periodoCarenciaDefensivo,
            String unidadeMedida) {

        boolean formatoValido = validarFormatoDadosCultura(
                nome, variedade, cicloMedio, intervaloPadrao,
                intervaloAdubacao, intervaloDefensivo, periodoCarenciaDefensivo, unidadeMedida);

        if (formatoValido) {
            ResultadoOperacao<List<CulturaAgricola>> resultado = controlador.editarCultura(
                    nome, variedade, cicloMedio, intervaloPadrao,
                    intervaloAdubacao, intervaloDefensivo, periodoCarenciaDefensivo, unidadeMedida);

            if (resultado.sucesso()) {
                culturasLista.setAll(resultado.valor());
                EstiloAgroGestao.exibirMensagem(
                        lblMensagemFeedback,
                        "Parâmetros da cultura '" + nome.trim() + " - " + variedade.trim()
                                + "' atualizados! As alterações serão aplicadas apenas aos novos plantios futuros (RF3.3).",
                        false
                );
                limparFormulario();
            } else {
                EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, resultado.msgErro(), true);
            }
        }
    }

    /**
     * Valida os campos na camada de interface conforme CU05 (mensagem 1.1) e RF3.4.
     */
    private boolean validarFormatoDadosCultura(
            String nome,
            String variedade,
            String cicloMedio,
            String intervaloPadrao,
            String intervaloAdubacao,
            String intervaloDefensivo,
            String periodoCarenciaDefensivo,
            String unidadeMedida) {

        if (nome == null || nome.trim().isEmpty()) {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, "Informe o Nome da Cultura.", true);
            return false;
        }
        if (variedade == null || variedade.trim().isEmpty()) {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, "Informe a Variedade da cultura.", true);
            return false;
        }
        if (CulturaAgricola.converterDias(cicloMedio) == null) {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, "Ciclo Médio deve ser um número inteiro de 1 a 9999 dias.", true);
            return false;
        }
        if (CulturaAgricola.converterDias(intervaloPadrao) == null) {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, "Intervalo de Rega deve ser um número inteiro de 1 a 9999 dias.", true);
            return false;
        }
        if (CulturaAgricola.converterDias(intervaloAdubacao) == null) {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, "Intervalo de Adubação deve ser um número inteiro de 1 a 9999 dias.", true);
            return false;
        }
        if (CulturaAgricola.converterDias(intervaloDefensivo) == null) {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, "Intervalo de Defensivo deve ser um número inteiro de 1 a 9999 dias.", true);
            return false;
        }
        if (CulturaAgricola.converterDias(periodoCarenciaDefensivo) == null) {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, "Período de Carência deve ser um número inteiro de 1 a 9999 dias.", true);
            return false;
        }
        if (unidadeMedida == null || unidadeMedida.trim().isEmpty()) {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, "Informe a Unidade de Medida Padrão.", true);
            return false;
        }
        return true;
    }

    private void inicializarComponentes() {
        this.setSpacing(16);
        this.setPadding(new Insets(4));

        VBox cabecalho = new VBox(4);
        cabecalho.getChildren().addAll(
                EstiloAgroGestao.criarTitulo("Catálogo de Culturas Agrícolas"),
                EstiloAgroGestao.criarSubtitulo("Consulte as culturas de referência pré-carregadas, cadastre novas variedades e ajuste parâmetros agronômicos.")
        );

        // Card do Catálogo (Tabela)
        VBox cardTabela = EstiloAgroGestao.criarCard();
        Label lblCatalogo = new Label("Culturas e Variedades Cadastradas");
        lblCatalogo.setStyle("-fx-text-fill: #183D2B; -fx-font-size: 15px; -fx-font-weight: bold;");

        tabelaCulturas = criarTabelaCulturas();
        tabelaCulturas.setItems(culturasLista);
        tabelaCulturas.setPrefHeight(240);
        tabelaCulturas.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                carregarParaEdicao(newSel);
            }
        });

        cardTabela.getChildren().addAll(lblCatalogo, tabelaCulturas);

        // Card do Formulário de Cadastro / Edição
        VBox cardForm = EstiloAgroGestao.criarCard();
        lblModoFormulario = new Label("Cadastrar Nova Cultura / Variedade");
        lblModoFormulario.setStyle("-fx-text-fill: #183D2B; -fx-font-size: 15px; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);

        txtNome = EstiloAgroGestao.criarCampoTexto("Ex: Milho");
        txtVariedade = EstiloAgroGestao.criarCampoTexto("Ex: Crioulo");
        txtCicloMedio = EstiloAgroGestao.criarCampoTexto("1 a 9999");
        txtIntervaloRega = EstiloAgroGestao.criarCampoTexto("1 a 9999");
        txtIntervaloAdubacao = EstiloAgroGestao.criarCampoTexto("1 a 9999");
        txtIntervaloDefensivo = EstiloAgroGestao.criarCampoTexto("1 a 9999");
        txtPeriodoCarencia = EstiloAgroGestao.criarCampoTexto("1 a 9999");

        cmbUnidadeMedida = new ComboBox<>(FXCollections.observableArrayList(
                "Sacas (60 kg)",
                "Caixas (20 kg)",
                "Caixas / Dúzias",
                "Toneladas",
                "Quilogramas (kg)"
        ));
        cmbUnidadeMedida.setEditable(true);
        cmbUnidadeMedida.setPromptText("Selecione ou digite a unidade");
        cmbUnidadeMedida.setPrefHeight(38);
        cmbUnidadeMedida.setMaxWidth(Double.MAX_VALUE);
        cmbUnidadeMedida.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D0D7DE; "
                + "-fx-border-radius: 8; -fx-background-radius: 8; -fx-font-size: 13px;");

        VBox gNome = criarGrupo("Nome da Cultura *", txtNome);
        VBox gVar = criarGrupo("Variedade *", txtVariedade);
        VBox gCiclo = criarGrupo("Ciclo Médio (dias) *", txtCicloMedio);
        VBox gRega = criarGrupo("Intervalo de Rega (dias) *", txtIntervaloRega);
        VBox gAdub = criarGrupo("Intervalo de Adubação (dias) *", txtIntervaloAdubacao);
        VBox gDef = criarGrupo("Intervalo de Defensivo (dias) *", txtIntervaloDefensivo);
        VBox gCar = criarGrupo("Período de Carência (dias) *", txtPeriodoCarencia);
        VBox gUnid = criarGrupo("Unidade de Medida Padrão *", cmbUnidadeMedida);

        GridPane.setHgrow(gNome, Priority.ALWAYS);
        GridPane.setHgrow(gVar, Priority.ALWAYS);
        GridPane.setHgrow(gCiclo, Priority.ALWAYS);
        GridPane.setHgrow(gRega, Priority.ALWAYS);
        GridPane.setHgrow(gAdub, Priority.ALWAYS);
        GridPane.setHgrow(gDef, Priority.ALWAYS);
        GridPane.setHgrow(gCar, Priority.ALWAYS);
        GridPane.setHgrow(gUnid, Priority.ALWAYS);

        grid.add(gNome, 0, 0, 2, 1);
        grid.add(gVar, 2, 0, 2, 1);
        grid.add(gCiclo, 0, 1);
        grid.add(gRega, 1, 1);
        grid.add(gAdub, 2, 1);
        grid.add(gDef, 3, 1);
        grid.add(gCar, 0, 2, 2, 1);
        grid.add(gUnid, 2, 2, 2, 1);

        lblMensagemFeedback = EstiloAgroGestao.criarRotuloFeedback();

        HBox boxBotoes = new HBox(10);
        boxBotoes.setAlignment(Pos.CENTER_LEFT);

        btnCadastrar = EstiloAgroGestao.criarBotaoPrimario("Cadastrar Cultura");
        btnCadastrar.setOnAction(e -> cadastrarCulturas(
                txtNome.getText(),
                txtVariedade.getText(),
                txtCicloMedio.getText(),
                txtIntervaloRega.getText(),
                txtIntervaloAdubacao.getText(),
                txtIntervaloDefensivo.getText(),
                txtPeriodoCarencia.getText(),
                obterUnidadeInformada()
        ));

        btnSalvarEdicao = EstiloAgroGestao.criarBotaoPrimario("Salvar Edição");
        btnSalvarEdicao.setDisable(true);
        btnSalvarEdicao.setOnAction(e -> editarCultura(
                txtNome.getText(),
                txtVariedade.getText(),
                txtCicloMedio.getText(),
                txtIntervaloRega.getText(),
                txtIntervaloAdubacao.getText(),
                txtIntervaloDefensivo.getText(),
                txtPeriodoCarencia.getText(),
                obterUnidadeInformada()
        ));

        Button btnLimpar = EstiloAgroGestao.criarBotaoSecundario("Nova Cultura / Limpar");
        btnLimpar.setOnAction(e -> {
            limparFormulario();
            EstiloAgroGestao.ocultarMensagem(lblMensagemFeedback);
        });

        boxBotoes.getChildren().addAll(btnCadastrar, btnSalvarEdicao, btnLimpar);
        cardForm.getChildren().addAll(lblModoFormulario, grid, lblMensagemFeedback, boxBotoes);

        this.getChildren().addAll(cabecalho, cardTabela, cardForm);
        acessarCulturas();
    }

    @SuppressWarnings("unchecked")
    private TableView<CulturaAgricola> criarTabelaCulturas() {
        TableView<CulturaAgricola> tabela = new TableView<>();
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setPlaceholder(new Label("Não há culturas agrícolas cadastradas."));

        TableColumn<CulturaAgricola, String> colCodigo = new TableColumn<>("Código");
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colCodigo.setMaxWidth(85);

        TableColumn<CulturaAgricola, String> colNome = new TableColumn<>("Cultura");
        colNome.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNome()));

        TableColumn<CulturaAgricola, String> colVariedade = new TableColumn<>("Variedade");
        colVariedade.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getVariedade()));

        TableColumn<CulturaAgricola, String> colCiclo = new TableColumn<>("Ciclo");
        colCiclo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCicloMedio() + " d"));
        colCiclo.setMaxWidth(75);

        TableColumn<CulturaAgricola, String> colRega = new TableColumn<>("Rega");
        colRega.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getIntervaloPadrao() + " d"));
        colRega.setMaxWidth(75);

        TableColumn<CulturaAgricola, String> colAdubacao = new TableColumn<>("Adubação");
        colAdubacao.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getIntervaloAdubacao() + " d"));
        colAdubacao.setMaxWidth(85);

        TableColumn<CulturaAgricola, String> colDefensivo = new TableColumn<>("Defensivo");
        colDefensivo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getIntervaloDefensivo() + " d"));
        colDefensivo.setMaxWidth(85);

        TableColumn<CulturaAgricola, String> colCarencia = new TableColumn<>("Carência");
        colCarencia.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPeriodoCarenciaDefensivo() + " d"));
        colCarencia.setMaxWidth(85);

        TableColumn<CulturaAgricola, String> colUnidade = new TableColumn<>("Unidade");
        colUnidade.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUnidadeMedida()));

        TableColumn<CulturaAgricola, String> colOrigem = new TableColumn<>("Origem");
        colOrigem.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().isReferencia() ? "Referência" : "Produtor"));
        colOrigem.setMaxWidth(95);

        tabela.getColumns().addAll(
                colCodigo, colNome, colVariedade, colCiclo,
                colRega, colAdubacao, colDefensivo, colCarencia, colUnidade, colOrigem
        );
        return tabela;
    }

    private VBox criarGrupo(String rotulo, javafx.scene.Node campo) {
        VBox box = new VBox(5);
        box.getChildren().addAll(EstiloAgroGestao.criarRotuloCampo(rotulo), campo);
        return box;
    }

    private String obterUnidadeInformada() {
        String textoEditor = cmbUnidadeMedida.getEditor() != null ? cmbUnidadeMedida.getEditor().getText() : null;
        if (textoEditor != null && !textoEditor.trim().isEmpty()) {
            return textoEditor.trim();
        }
        return cmbUnidadeMedida.getValue();
    }

    private void carregarParaEdicao(CulturaAgricola cultura) {
        lblModoFormulario.setText("Editando Cultura " + cultura.getCodigo()
                + " — " + cultura.getNome() + " (" + cultura.getVariedade() + ")");
        txtNome.setText(cultura.getNome());
        txtVariedade.setText(cultura.getVariedade());
        txtNome.setDisable(true);
        txtVariedade.setDisable(true);

        txtCicloMedio.setText(String.valueOf(cultura.getCicloMedio()));
        txtIntervaloRega.setText(String.valueOf(cultura.getIntervaloPadrao()));
        txtIntervaloAdubacao.setText(String.valueOf(cultura.getIntervaloAdubacao()));
        txtIntervaloDefensivo.setText(String.valueOf(cultura.getIntervaloDefensivo()));
        txtPeriodoCarencia.setText(String.valueOf(cultura.getPeriodoCarenciaDefensivo()));

        cmbUnidadeMedida.setValue(cultura.getUnidadeMedida());
        if (cmbUnidadeMedida.getEditor() != null) {
            cmbUnidadeMedida.getEditor().setText(cultura.getUnidadeMedida());
        }

        btnCadastrar.setDisable(true);
        btnSalvarEdicao.setDisable(false);
    }

    private void limparFormulario() {
        tabelaCulturas.getSelectionModel().clearSelection();
        lblModoFormulario.setText("Cadastrar Nova Cultura / Variedade");
        txtNome.setDisable(false);
        txtVariedade.setDisable(false);
        txtNome.clear();
        txtVariedade.clear();
        txtCicloMedio.clear();
        txtIntervaloRega.clear();
        txtIntervaloAdubacao.clear();
        txtIntervaloDefensivo.clear();
        txtPeriodoCarencia.clear();
        cmbUnidadeMedida.setValue(null);
        if (cmbUnidadeMedida.getEditor() != null) {
            cmbUnidadeMedida.getEditor().clear();
        }
        btnCadastrar.setDisable(false);
        btnSalvarEdicao.setDisable(true);
    }
}
