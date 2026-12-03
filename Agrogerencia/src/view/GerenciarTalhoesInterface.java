package view;

import controller.ControladorDeGerenciarTalhoes;
import controller.DadosTalhoes;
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
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import model.ConversorDecimal;
import model.EstadoTalhao;
import model.PropriedadeRural;
import model.Talhao;
import model.UnidadeMedidaArea;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Classe de fronteira (View / Boundary) responsável pelo Caso de Uso 04 - Gerenciar Talhões.
 *
 * Implementa todos os eventos de sistema definidos nos Diagramas de Colaboração DSS04,
 * DSS04.1, DSS04.2, DSS04.3 e DSS04.4:
 * - {@link #acessarTalhoes()}
 * - {@link #cadastrarTalhoes(String, String, String)}
 * - {@link #editarTalhao(String, String, String, String)}
 * - {@link #desativarTalhao(String)}
 * - {@link #excluirTalhao(String)}
 * - {@link #alterarEstadoTalhao(String, EstadoTalhao)}
 */
public class GerenciarTalhoesInterface extends VBox {

    private final ControladorDeGerenciarTalhoes controlador;
    private final ObservableList<Talhao> talhoesLista = FXCollections.observableArrayList();

    private ComboBox<PropriedadeRural> cmbPropriedades;
    private Label lblAvisoSemPropriedade;
    private VBox containerConteudoOperacional;

    private Label lblAreaTotalValor;
    private Label lblAreaOcupadaValor;
    private Label lblAreaRemanescenteValor;

    private TableView<Talhao> tabelaTalhoes;
    private TextField txtDescricao;
    private TextField txtArea;
    private ComboBox<UnidadeMedidaArea> cmbUnidade;
    private Label lblTalhaoEmEdicao;
    private Label lblMensagemFeedback;

    private Button btnCadastrar;
    private Button btnSalvarEdicao;
    private Button btnDesativar;
    private Button btnExcluir;
    private Button btnAlternarEstado;

    public GerenciarTalhoesInterface(ControladorDeGerenciarTalhoes controlador) {
        this.controlador = controlador;
        inicializarComponentes();
    }

    /**
     * Consulta e exibe os talhões, estados operacionais e área remanescente (DSS04 - acessarTalhoes).
     */
    public void acessarTalhoes() {
        ResultadoOperacao<DadosTalhoes> resultado = controlador.consultarTalhoes();
        if (!resultado.sucesso()) {
            talhoesLista.clear();
            lblAreaTotalValor.setText("0,00 ha");
            lblAreaOcupadaValor.setText("0,00 ha");
            lblAreaRemanescenteValor.setText("0,00 ha");
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, resultado.msgErro(), true);
            return;
        }

        DadosTalhoes dados = resultado.valor();
        PropriedadeRural prop = dados.propriedade();
        lblAreaTotalValor.setText(ConversorDecimal.formatar(prop.getAreaTotalHectares()) + " ha");
        lblAreaOcupadaValor.setText(ConversorDecimal.formatar(dados.areaOcupada()) + " ha");
        lblAreaRemanescenteValor.setText(ConversorDecimal.formatar(dados.areaRemanescente()) + " ha");

        talhoesLista.setAll(dados.talhoes());
        atualizarBotoesSelecao();
    }

    /**
     * Cadastra um novo talhão na propriedade selecionada (DSS04 - cadastrarTalhoes).
     */
    public void cadastrarTalhoes(String descricao, String area, String unidadeDeMedida) {
        boolean formatoValido = validarFormatoDadosTalhao(descricao, area, unidadeDeMedida);
        if (!formatoValido) {
            return;
        }
        ResultadoOperacao<BigDecimal> resultado = controlador.cadastrarTalhao(descricao, area, unidadeDeMedida);
        if (resultado.sucesso()) {
            EstiloAgroGestao.exibirMensagem(
                    lblMensagemFeedback,
                    "Talhão cadastrado com sucesso! Área territorial remanescente: "
                            + ConversorDecimal.formatar(resultado.valor()) + " ha.",
                    false
            );
            limparFormulario();
            acessarTalhoes();
        } else {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, resultado.msgErro(), true);
        }
    }

    /**
     * Edita os dados de um talhão existente preservando código e histórico (DSS04.1 - editarTalhao).
     */
    public void editarTalhao(String identificador, String descricao, String area, String unidadeDeMedida) {
        if (identificador == null || identificador.trim().isEmpty()) {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, "Selecione um talhão na tabela para editar.", true);
            return;
        }
        boolean formatoValido = validarFormatoDadosTalhao(descricao, area, unidadeDeMedida);
        if (!formatoValido) {
            return;
        }
        ResultadoOperacao<BigDecimal> resultado = controlador.editarTalhao(
                identificador, descricao, area, unidadeDeMedida);
        if (resultado.sucesso()) {
            EstiloAgroGestao.exibirMensagem(
                    lblMensagemFeedback,
                    "Talhão " + identificador + " atualizado com sucesso! Área remanescente: "
                            + ConversorDecimal.formatar(resultado.valor()) + " ha.",
                    false
            );
            limparFormulario();
            acessarTalhoes();
        } else {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, resultado.msgErro(), true);
        }
    }

    /**
     * Realiza a desativação lógica do talhão (DSS04.2 - desativarTalhao).
     */
    public void desativarTalhao(String identificador) {
        ResultadoOperacao<BigDecimal> resultado = controlador.desativarTalhao(identificador);
        if (resultado.sucesso()) {
            EstiloAgroGestao.exibirMensagem(
                    lblMensagemFeedback,
                    "Talhão " + identificador + " desativado logicamente (INATIVO). Área remanescente: "
                            + ConversorDecimal.formatar(resultado.valor()) + " ha.",
                    false
            );
            limparFormulario();
            acessarTalhoes();
        } else {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, resultado.msgErro(), true);
        }
    }

    /**
     * Tenta excluir fisicamente o talhão ou oferece desativação lógica se houver histórico (DSS04.3 - excluirTalhao).
     */
    public void excluirTalhao(String identificador) {
        String msgErro = controlador.excluirTalhao(identificador);
        if (msgErro == null) {
            EstiloAgroGestao.exibirMensagem(
                    lblMensagemFeedback,
                    "Talhão " + identificador + " excluído com sucesso.",
                    false
            );
            limparFormulario();
            acessarTalhoes();
        } else if (ControladorDeGerenciarTalhoes.MSG_EXCLUSAO_BLOQUEADA_HISTORICO.equals(msgErro)) {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, msgErro, true);
            exibirAlertaOpcaoDesativacaoLogica(identificador, msgErro);
        } else {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, msgErro, true);
        }
    }

    /**
     * Altera o estado operacional do talhão entre DISPONÍVEL e EM DESCANSO (DSS04.4 - alterarEstadoTalhao).
     */
    public void alterarEstadoTalhao(String identificador, EstadoTalhao novoEstado) {
        String msgErro = controlador.alterarEstadoTalhao(identificador, novoEstado);
        if (msgErro == null) {
            EstiloAgroGestao.exibirMensagem(
                    lblMensagemFeedback,
                    "Estado operacional do talhão " + identificador + " alterado para " + novoEstado.getRotulo() + ".",
                    false
            );
            acessarTalhoes();
        } else {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, msgErro, true);
        }
    }

    /**
     * Valida os dados de entrada na interface conforme DSS04 (mensagem 1.1).
     */
    private boolean validarFormatoDadosTalhao(String descricao, String area, String unidadeDeMedida) {
        if (descricao == null || descricao.trim().isEmpty()) {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, "Informe a Descrição do talhão.", true);
            return false;
        }
        BigDecimal areaNum = ConversorDecimal.converter(area);
        if (areaNum == null) {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, "Informe uma Área numérica válida para o talhão.", true);
            return false;
        }
        if (areaNum.compareTo(BigDecimal.ZERO) <= 0) {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, "A área do talhão deve ser maior que zero.", true);
            return false;
        }
        if (UnidadeMedidaArea.deSigla(unidadeDeMedida) == null) {
            EstiloAgroGestao.exibirMensagem(lblMensagemFeedback, "Selecione uma unidade de área válida (ha ou alq).", true);
            return false;
        }
        return true;
    }

    /**
     * Atualiza o ComboBox de propriedades preservando a seleção atual e recarrega os talhões.
     */
    public void atualizar() {
        List<PropriedadeRural> propriedades = controlador.listarPropriedadesDoProdutor();
        String idAtual = controlador.getIdentificadorPropriedade();

        cmbPropriedades.getItems().setAll(propriedades);

        if (propriedades.isEmpty()) {
            lblAvisoSemPropriedade.setVisible(true);
            lblAvisoSemPropriedade.setManaged(true);
            containerConteudoOperacional.setDisable(true);
            talhoesLista.clear();
            lblAreaTotalValor.setText("0,00 ha");
            lblAreaOcupadaValor.setText("0,00 ha");
            lblAreaRemanescenteValor.setText("0,00 ha");
            EstiloAgroGestao.ocultarMensagem(lblMensagemFeedback);
            return;
        }

        lblAvisoSemPropriedade.setVisible(false);
        lblAvisoSemPropriedade.setManaged(false);
        containerConteudoOperacional.setDisable(false);

        PropriedadeRural selecionada = propriedades.get(0);
        if (idAtual != null) {
            for (PropriedadeRural p : propriedades) {
                if (p.getIdentificador().equalsIgnoreCase(idAtual)) {
                    selecionada = p;
                    break;
                }
            }
        }
        cmbPropriedades.setValue(selecionada);
        controlador.selecionarPropriedade(selecionada.getIdentificador());
        acessarTalhoes();
    }

    private void inicializarComponentes() {
        this.setSpacing(16);
        this.setPadding(new Insets(4));

        VBox cabecalho = new VBox(4);
        cabecalho.getChildren().addAll(
                EstiloAgroGestao.criarTitulo("Gerenciar Talhões"),
                EstiloAgroGestao.criarSubtitulo("Subdivida a propriedade em talhões (TAL-XX), controle estados operacionais e acompanhe o saldo de área.")
        );

        // Seletor de Propriedade
        VBox cardSelecaoProp = EstiloAgroGestao.criarCard();
        HBox linhaProp = new HBox(12);
        linhaProp.setAlignment(Pos.CENTER_LEFT);
        Label lblProp = EstiloAgroGestao.criarRotuloCampo("Propriedade Rural:");
        cmbPropriedades = new ComboBox<>();
        cmbPropriedades.setPrefHeight(38);
        cmbPropriedades.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(cmbPropriedades, Priority.ALWAYS);
        cmbPropriedades.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D0D7DE; "
                + "-fx-border-radius: 8; -fx-background-radius: 8; -fx-font-size: 13px;");
        cmbPropriedades.setConverter(new StringConverter<>() {
            @Override
            public String toString(PropriedadeRural p) {
                if (p == null) {
                    return "";
                }
                return p.getIdentificador() + " — " + p.getNome()
                        + " (" + ConversorDecimal.formatar(p.getAreaTotalHectares()) + " ha)";
            }

            @Override
            public PropriedadeRural fromString(String s) {
                return null;
            }
        });
        cmbPropriedades.setOnAction(e -> {
            PropriedadeRural p = cmbPropriedades.getValue();
            if (p != null) {
                controlador.selecionarPropriedade(p.getIdentificador());
                EstiloAgroGestao.ocultarMensagem(lblMensagemFeedback);
                limparFormulario();
                acessarTalhoes();
            }
        });
        linhaProp.getChildren().addAll(lblProp, cmbPropriedades);

        lblAvisoSemPropriedade = new Label(
                "Cadastre uma propriedade rural antes de gerenciar talhões.");
        lblAvisoSemPropriedade.setStyle("-fx-text-fill: #8A4B08; -fx-background-color: #FEF6E7; "
                + "-fx-padding: 8 12 8 12; -fx-background-radius: 6; -fx-font-size: 12.5px; -fx-font-weight: bold;");
        lblAvisoSemPropriedade.setMaxWidth(Double.MAX_VALUE);
        lblAvisoSemPropriedade.setVisible(false);
        lblAvisoSemPropriedade.setManaged(false);

        cardSelecaoProp.getChildren().addAll(linhaProp, lblAvisoSemPropriedade);

        containerConteudoOperacional = new VBox(16);

        // Cartões de Indicadores Territoriais (Área Total / Ocupada / Remanescente)
        lblAreaTotalValor = new Label("0,00 ha");
        lblAreaOcupadaValor = new Label("0,00 ha");
        lblAreaRemanescenteValor = new Label("0,00 ha");

        VBox cardTotal = EstiloAgroGestao.criarCartaoIndicador("Área Total da Fazenda", lblAreaTotalValor);
        VBox cardOcupada = EstiloAgroGestao.criarCartaoIndicador("Área Ocupada (Talhões Ativos)", lblAreaOcupadaValor);
        VBox cardRemanescente = EstiloAgroGestao.criarCartaoIndicador("Área Remanescente Disponível", lblAreaRemanescenteValor);

        HBox.setHgrow(cardTotal, Priority.ALWAYS);
        HBox.setHgrow(cardOcupada, Priority.ALWAYS);
        HBox.setHgrow(cardRemanescente, Priority.ALWAYS);
        HBox linhaIndicadores = new HBox(14, cardTotal, cardOcupada, cardRemanescente);

        // Formulário de Cadastro / Edição de Talhão
        VBox cardForm = EstiloAgroGestao.criarCard();
        lblTalhaoEmEdicao = new Label("Novo Talhão (Código TAL-XX gerado automaticamente)");
        lblTalhaoEmEdicao.setStyle("-fx-text-fill: #183D2B; -fx-font-size: 14.5px; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);

        txtDescricao = EstiloAgroGestao.criarCampoTexto("Ex: Gleba Norte - Lavoura Principal");
        txtArea = EstiloAgroGestao.criarCampoTexto("Ex: 10,50");
        cmbUnidade = new ComboBox<>(FXCollections.observableArrayList(UnidadeMedidaArea.values()));
        cmbUnidade.setValue(UnidadeMedidaArea.HECTARE);
        cmbUnidade.setPrefHeight(38);
        cmbUnidade.setMaxWidth(Double.MAX_VALUE);
        cmbUnidade.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D0D7DE; "
                + "-fx-border-radius: 8; -fx-background-radius: 8; -fx-font-size: 13px;");

        VBox boxDesc = new VBox(5, EstiloAgroGestao.criarRotuloCampo("Descrição *"), txtDescricao);
        VBox boxArea = new VBox(5, EstiloAgroGestao.criarRotuloCampo("Dimensão da Área *"), txtArea);
        VBox boxUnid = new VBox(5, EstiloAgroGestao.criarRotuloCampo("Unidade *"), cmbUnidade);

        GridPane.setHgrow(boxDesc, Priority.ALWAYS);
        GridPane.setHgrow(boxArea, Priority.ALWAYS);
        grid.add(boxDesc, 0, 0, 2, 1);
        grid.add(boxArea, 0, 1);
        grid.add(boxUnid, 1, 1);

        lblMensagemFeedback = EstiloAgroGestao.criarRotuloFeedback();

        HBox boxBotoesForm = new HBox(10);
        boxBotoesForm.setAlignment(Pos.CENTER_LEFT);
        btnCadastrar = EstiloAgroGestao.criarBotaoPrimario("Cadastrar Talhão");
        btnCadastrar.setOnAction(e -> {
            String sigla = cmbUnidade.getValue() != null ? cmbUnidade.getValue().getSigla() : "";
            cadastrarTalhoes(txtDescricao.getText(), txtArea.getText(), sigla);
        });

        btnSalvarEdicao = EstiloAgroGestao.criarBotaoPrimario("Salvar Edição");
        btnSalvarEdicao.setDisable(true);
        btnSalvarEdicao.setOnAction(e -> {
            Talhao sel = tabelaTalhoes.getSelectionModel().getSelectedItem();
            if (sel != null) {
                String sigla = cmbUnidade.getValue() != null ? cmbUnidade.getValue().getSigla() : "";
                editarTalhao(sel.getCodigo(), txtDescricao.getText(), txtArea.getText(), sigla);
            }
        });

        Button btnLimpar = EstiloAgroGestao.criarBotaoSecundario("Limpar");
        btnLimpar.setOnAction(e -> {
            limparFormulario();
            EstiloAgroGestao.ocultarMensagem(lblMensagemFeedback);
        });

        boxBotoesForm.getChildren().addAll(btnCadastrar, btnSalvarEdicao, btnLimpar);
        cardForm.getChildren().addAll(lblTalhaoEmEdicao, grid, lblMensagemFeedback, boxBotoesForm);

        // Tabela de Talhões + Ações da linha selecionada
        VBox cardTabela = EstiloAgroGestao.criarCard();
        Label lblTabela = new Label("Talhões Registrados");
        lblTabela.setStyle("-fx-text-fill: #183D2B; -fx-font-size: 15px; -fx-font-weight: bold;");

        tabelaTalhoes = criarTabelaTalhoes();
        tabelaTalhoes.setItems(talhoesLista);
        tabelaTalhoes.setPrefHeight(240);
        tabelaTalhoes.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            preencherFormularioParaEdicao(newSel);
            atualizarBotoesSelecao();
        });

        btnAlternarEstado = EstiloAgroGestao.criarBotaoSecundario("Alternar Disponível ⇄ Em Descanso");
        btnAlternarEstado.setDisable(true);
        btnAlternarEstado.setOnAction(e -> {
            Talhao sel = tabelaTalhoes.getSelectionModel().getSelectedItem();
            if (sel != null) {
                EstadoTalhao destino = (sel.getEstado() == EstadoTalhao.DISPONIVEL)
                        ? EstadoTalhao.EM_DESCANSO
                        : EstadoTalhao.DISPONIVEL;
                alterarEstadoTalhao(sel.getCodigo(), destino);
            }
        });

        btnDesativar = EstiloAgroGestao.criarBotaoSecundario("Desativar (Inativar)");
        btnDesativar.setDisable(true);
        btnDesativar.setOnAction(e -> {
            Talhao sel = tabelaTalhoes.getSelectionModel().getSelectedItem();
            if (sel != null && confirmarAcao(
                    "Confirmar Desativação Lógica",
                    "Deseja desativar logicamente o talhão " + sel.getCodigo() + "?\n"
                    + "O estado passará para INATIVO, o histórico será preservado e sua área será liberada.")) {
                desativarTalhao(sel.getCodigo());
            }
        });

        btnExcluir = EstiloAgroGestao.criarBotaoPerigo("Excluir");
        btnExcluir.setDisable(true);
        btnExcluir.setOnAction(e -> {
            Talhao sel = tabelaTalhoes.getSelectionModel().getSelectedItem();
            if (sel != null && confirmarAcao(
                    "Confirmar Exclusão",
                    "Deseja solicitar a exclusão do talhão " + sel.getCodigo() + "?")) {
                excluirTalhao(sel.getCodigo());
            }
        });

        HBox barraAcoesTabela = new HBox(10, btnAlternarEstado, btnDesativar, btnExcluir);
        barraAcoesTabela.setAlignment(Pos.CENTER_LEFT);

        cardTabela.getChildren().addAll(lblTabela, tabelaTalhoes, barraAcoesTabela);

        containerConteudoOperacional.getChildren().addAll(linhaIndicadores, cardForm, cardTabela);

        this.getChildren().addAll(cabecalho, cardSelecaoProp, containerConteudoOperacional);
        atualizar();
    }

    @SuppressWarnings("unchecked")
    private TableView<Talhao> criarTabelaTalhoes() {
        TableView<Talhao> tabela = new TableView<>();
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setPlaceholder(new Label("Não há talhões registrados."));

        TableColumn<Talhao, String> colCodigo = new TableColumn<>("Código");
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colCodigo.setMaxWidth(110);

        TableColumn<Talhao, String> colDescricao = new TableColumn<>("Descrição");
        colDescricao.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDescricao()));

        TableColumn<Talhao, String> colArea = new TableColumn<>("Área (ha)");
        colArea.setCellValueFactory(d -> new SimpleStringProperty(
                ConversorDecimal.formatar(d.getValue().getAreaHectares()) + " ha"));
        colArea.setMaxWidth(140);

        TableColumn<Talhao, String> colEstado = new TableColumn<>("Estado Operacional");
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado().getRotulo()));
        colEstado.setMaxWidth(170);
        colEstado.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText(item);
                Talhao t = getTableRow() != null ? getTableRow().getItem() : null;
                if (t == null) {
                    setStyle("-fx-font-weight: bold;");
                    return;
                }
                switch (t.getEstado()) {
                    case DISPONIVEL -> setStyle("-fx-text-fill: #067647; -fx-font-weight: bold;");
                    case PLANTIO_ATIVO -> setStyle("-fx-text-fill: #1D4ED8; -fx-font-weight: bold;");
                    case EM_DESCANSO -> setStyle("-fx-text-fill: #B54708; -fx-font-weight: bold;");
                    case INATIVO -> setStyle("-fx-text-fill: #667085; -fx-font-weight: bold;");
                }
            }
        });

        tabela.getColumns().addAll(colCodigo, colDescricao, colArea, colEstado);
        return tabela;
    }

    private void preencherFormularioParaEdicao(Talhao talhao) {
        if (talhao == null) {
            lblTalhaoEmEdicao.setText("Novo Talhão (Código TAL-XX gerado automaticamente)");
            return;
        }
        lblTalhaoEmEdicao.setText("Editando Talhão " + talhao.getCodigo() + " (Estado: " + talhao.getEstado().getRotulo() + ")");
        txtDescricao.setText(talhao.getDescricao());
        txtArea.setText(ConversorDecimal.formatar(talhao.getAreaHectares()));
        cmbUnidade.setValue(UnidadeMedidaArea.HECTARE);
    }

    private void atualizarBotoesSelecao() {
        Talhao sel = tabelaTalhoes.getSelectionModel().getSelectedItem();
        boolean temSelecao = sel != null;
        boolean inativo = temSelecao && sel.getEstado() == EstadoTalhao.INATIVO;

        btnSalvarEdicao.setDisable(!temSelecao || inativo);
        btnDesativar.setDisable(!temSelecao || inativo);
        btnExcluir.setDisable(!temSelecao);
        btnAlternarEstado.setDisable(!temSelecao || inativo);
    }

    private void limparFormulario() {
        tabelaTalhoes.getSelectionModel().clearSelection();
        lblTalhaoEmEdicao.setText("Novo Talhão (Código TAL-XX gerado automaticamente)");
        txtDescricao.clear();
        txtArea.clear();
        cmbUnidade.setValue(UnidadeMedidaArea.HECTARE);
        atualizarBotoesSelecao();
    }

    private boolean confirmarAcao(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        Optional<ButtonType> resposta = alert.showAndWait();
        return resposta.isPresent() && resposta.get() == ButtonType.OK;
    }

    private void exibirAlertaOpcaoDesativacaoLogica(String identificador, String mensagemImpedimento) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Exclusão Física Bloqueada (RF2.8 / RN-09)");
        alert.setHeaderText("Talhão " + identificador + " possui histórico de plantios");
        alert.setContentText(mensagemImpedimento + "\n\nDeseja realizar a desativação lógica (INATIVO) deste talhão?");

        ButtonType btnDesativarLogica = new ButtonType("Desativar logicamente");
        ButtonType btnCancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(btnDesativarLogica, btnCancelar);

        Optional<ButtonType> escolha = alert.showAndWait();
        if (escolha.isPresent() && escolha.get() == btnDesativarLogica) {
            desativarTalhao(identificador);
        }
    }
}
