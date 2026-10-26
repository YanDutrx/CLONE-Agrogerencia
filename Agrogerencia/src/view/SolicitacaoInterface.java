package view;

import controller.ControladorDeAutenticarProdutorRural;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import model.ProdutorRural;

/**
 * Classe de fronteira (View / Boundary) responsável pela interface de Login / Solicitação de Acesso
 * do Produtor Rural, reproduzindo fielmente o layout visual de {@code images/Tela_Login.png}.
 *
 * Segue estritamente o Diagrama de Classes e o Diagrama de Comunicação 02 (DSS02 - Autenticar Produtor Rural):
 * - 1: solicitarAcesso(email, senha)
 * - 1.1: msgErro = autenticarProdutor(email, senha)
 * - Nota do Diagrama de Comunicação 02:
 *   "A interface apresenta msgErro ao produtor quando houver falha na autenticação, sendo
 *    'E-mail não cadastrado' ou 'Senha Inválida'. Se as credenciais forem válidas, estabelecer
 *    a autenticação do produtor e liberar seu acesso ao sistema."
 */
public class SolicitacaoInterface extends VBox {

    private final ControladorDeAutenticarProdutorRural controladorDeAutenticarProdutorRural;
    private final Runnable acaoIrParaCadastro;
    private final CallbackAutenticacaoSucesso callbackAutenticacaoSucesso;

    private TextField txtEmail;
    private PasswordField pwdSenha;
    private TextField txtSenhaVisivel;
    private boolean senhaVisivel = false;
    private Label lblMensagemFeedback;

    @FunctionalInterface
    public interface CallbackAutenticacaoSucesso {
        void onAutenticacaoSucesso(ProdutorRural produtorAutenticado);
    }

    public SolicitacaoInterface(
            ControladorDeAutenticarProdutorRural controladorDeAutenticarProdutorRural,
            Runnable acaoIrParaCadastro,
            CallbackAutenticacaoSucesso callbackAutenticacaoSucesso) {
        this.controladorDeAutenticarProdutorRural = controladorDeAutenticarProdutorRural;
        this.acaoIrParaCadastro = acaoIrParaCadastro;
        this.callbackAutenticacaoSucesso = callbackAutenticacaoSucesso;
        inicializarComponentes();
    }

    /**
     * Método especificado no Diagrama de Classes e Diagrama de Comunicação 02 (mensagem 1).
     *
     * @param email E-mail informado pelo produtor rural
     * @param senha Senha informada pelo produtor rural
     */
    public void solicitarAcesso(String email, String senha) {
        // 1.1: msgErro = autenticarProdutor(email, senha)
        String msgErro = controladorDeAutenticarProdutorRural.autenticarProdutor(email, senha);

        if (msgErro == null) {
            ProdutorRural produtor = controladorDeAutenticarProdutorRural.getProdutorAutenticado();
            exibirMensagem("Autenticação realizada com sucesso! Verificando consentimento LGPD...", false);
            pwdSenha.clear();
            txtSenhaVisivel.clear();
            if (callbackAutenticacaoSucesso != null && produtor != null) {
                callbackAutenticacaoSucesso.onAutenticacaoSucesso(produtor);
            }
        } else {
            exibirMensagem(msgErro, true);
        }
    }

    private void inicializarComponentes() {
        this.setSpacing(16);
        this.setPadding(new Insets(42, 44, 36, 44));
        this.setAlignment(Pos.CENTER_LEFT);
        this.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 0 16 16 0;");

        // Título "Bem-vindo(a)!" idêntico à referência visual Tela_Login.png
        VBox boxCabecalho = new VBox(8);
        Label lblBemVindo = new Label("Bem-vindo(a)!");
        lblBemVindo.setStyle("-fx-text-fill: #183D2B; -fx-font-size: 30px; -fx-font-weight: bold;");

        Label lblSubtitulo = new Label("Faça seu login para acessar o sistema\nAGROGESTÃO e gerenciar sua produção.");
        lblSubtitulo.setStyle("-fx-text-fill: #5F7066; -fx-font-size: 14px; -fx-line-spacing: 2px;");
        boxCabecalho.getChildren().addAll(lblBemVindo, lblSubtitulo);

        // Espaçamento extra antes dos campos como na imagem de referência
        VBox boxCampos = new VBox(14);
        VBox.setMargin(boxCampos, new Insets(8, 0, 4, 0));

        // Campo Usuário / E-mail
        txtEmail = new TextField();
        txtEmail.setPromptText("Usuário (E-mail)");
        HBox campoUsuario = criarCampoUsuario(txtEmail);

        // Campo Senha com ícone de cadeado e ícone de olho
        pwdSenha = new PasswordField();
        pwdSenha.setPromptText("Senha");
        txtSenhaVisivel = new TextField();
        txtSenhaVisivel.setPromptText("Senha");
        txtSenhaVisivel.setVisible(false);
        txtSenhaVisivel.setManaged(false);
        txtSenhaVisivel.textProperty().bindBidirectional(pwdSenha.textProperty());

        HBox campoSenha = criarCampoSenha(pwdSenha, txtSenhaVisivel);

        // Permitir pressionar Enter para autenticar
        pwdSenha.setOnAction(e -> acionarSolicitarAcesso());
        txtSenhaVisivel.setOnAction(e -> acionarSolicitarAcesso());
        txtEmail.setOnAction(e -> pwdSenha.requestFocus());

        boxCampos.getChildren().addAll(campoUsuario, campoSenha);

        // Label de feedback de erro/sucesso (RNF4.3)
        lblMensagemFeedback = new Label();
        lblMensagemFeedback.setWrapText(true);
        lblMensagemFeedback.setVisible(false);
        lblMensagemFeedback.setManaged(false);
        lblMensagemFeedback.setMaxWidth(Double.MAX_VALUE);

        // Botão "Entrar  →" idêntico à imagem de referência
        Button btnEntrar = new Button("Entrar   →");
        btnEntrar.setMaxWidth(Double.MAX_VALUE);
        btnEntrar.setPrefHeight(48);
        String estiloBtnNormal = "-fx-background-color: #23533B; -fx-text-fill: #FFFFFF; "
                + "-fx-font-size: 16px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-cursor: hand;";
        String estiloBtnHover = "-fx-background-color: #193E2B; -fx-text-fill: #FFFFFF; "
                + "-fx-font-size: 16px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-cursor: hand;";
        btnEntrar.setStyle(estiloBtnNormal);
        btnEntrar.setOnMouseEntered(e -> btnEntrar.setStyle(estiloBtnHover));
        btnEntrar.setOnMouseExited(e -> btnEntrar.setStyle(estiloBtnNormal));
        btnEntrar.setOnAction(e -> acionarSolicitarAcesso());

        // Link "Esqueceu sua senha?"
        HBox boxEsqueceuSenha = new HBox();
        boxEsqueceuSenha.setAlignment(Pos.CENTER);
        Hyperlink linkEsqueceuSenha = new Hyperlink("Esqueceu sua senha?");
        linkEsqueceuSenha.setStyle("-fx-text-fill: #23533B; -fx-font-size: 13px; -fx-font-weight: bold; -fx-border-color: transparent;");
        linkEsqueceuSenha.setOnAction(e -> exibirMensagem(
                "Para redefinir sua senha ou criar um novo acesso, utilize a opção de Cadastro de Produtor Rural abaixo.", false));
        boxEsqueceuSenha.getChildren().add(linkEsqueceuSenha);

        Separator separador = new Separator();
        VBox.setMargin(separador, new Insets(4, 0, 0, 0));

        // Seção para alternar para o Cadastro de Produtor Rural e Aceite de Termo (CU01)
        VBox boxRodapeCadastro = new VBox(6);
        boxRodapeCadastro.setAlignment(Pos.CENTER);

        Label lblNovoProdutor = new Label("Ainda não possui cadastro no AGROGESTÃO?");
        lblNovoProdutor.setStyle("-fx-text-fill: #5F7066; -fx-font-size: 12.5px;");

        Button btnIrCadastro = new Button("Cadastrar Produtor Rural e Aceitar Termo LGPD");
        btnIrCadastro.setMaxWidth(Double.MAX_VALUE);
        btnIrCadastro.setPrefHeight(38);
        btnIrCadastro.setStyle("-fx-background-color: #EEF4EF; -fx-text-fill: #1D4A34; "
                + "-fx-border-color: #B7CEBC; -fx-border-radius: 8; -fx-background-radius: 8; "
                + "-fx-font-size: 13px; -fx-font-weight: bold; -fx-cursor: hand;");
        btnIrCadastro.setOnAction(e -> {
            ocultarMensagem();
            if (acaoIrParaCadastro != null) {
                acaoIrParaCadastro.run();
            }
        });

        boxRodapeCadastro.getChildren().addAll(lblNovoProdutor, btnIrCadastro);

        this.getChildren().addAll(
                boxCabecalho,
                boxCampos,
                lblMensagemFeedback,
                btnEntrar,
                boxEsqueceuSenha,
                separador,
                boxRodapeCadastro
        );
    }

    private void acionarSolicitarAcesso() {
        String senhaAtual = senhaVisivel ? txtSenhaVisivel.getText() : pwdSenha.getText();
        solicitarAcesso(txtEmail.getText(), senhaAtual);
    }

    private HBox criarCampoUsuario(TextField textField) {
        HBox container = new HBox(12);
        container.setAlignment(Pos.CENTER_LEFT);
        container.setPadding(new Insets(0, 14, 0, 14));
        container.setPrefHeight(46);
        container.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D0D7DE; "
                + "-fx-border-width: 1.2; -fx-border-radius: 8; -fx-background-radius: 8;");

        SVGPath iconeUsuario = new SVGPath();
        iconeUsuario.setContent("M12 6c1.1 0 2 .9 2 2s-.9 2-2 2-2-.9-2-2 .9-2 2-2m0 10c2.7 0 5.8 1.29 6 2H6c.23-.72 3.31-2 6-2m0-12C9.79 4 8 5.79 8 8s1.79 4 4 4 4-1.79 4-4-1.79-4-4-4zm0 10c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z");
        iconeUsuario.setStyle("-fx-fill: #5A6B60;");
        iconeUsuario.setScaleX(0.9);
        iconeUsuario.setScaleY(0.9);

        textField.setStyle("-fx-background-color: transparent; -fx-text-fill: #1E2E24; "
                + "-fx-prompt-text-fill: #8C9B92; -fx-font-size: 14px; -fx-padding: 0;");
        HBox.setHgrow(textField, Priority.ALWAYS);

        textField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                container.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #23533B; "
                        + "-fx-border-width: 1.6; -fx-border-radius: 8; -fx-background-radius: 8;");
            } else {
                container.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D0D7DE; "
                        + "-fx-border-width: 1.2; -fx-border-radius: 8; -fx-background-radius: 8;");
            }
        });

        container.getChildren().addAll(iconeUsuario, textField);
        return container;
    }

    private HBox criarCampoSenha(PasswordField passwordField, TextField textFieldVisivel) {
        HBox container = new HBox(12);
        container.setAlignment(Pos.CENTER_LEFT);
        container.setPadding(new Insets(0, 12, 0, 14));
        container.setPrefHeight(46);
        container.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D0D7DE; "
                + "-fx-border-width: 1.2; -fx-border-radius: 8; -fx-background-radius: 8;");

        SVGPath iconeCadeado = new SVGPath();
        iconeCadeado.setContent("M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zm3.1-9H8.9V6c0-1.71 1.39-3.1 3.1-3.1 1.71 0 3.1 1.39 3.1 3.1v2z");
        iconeCadeado.setStyle("-fx-fill: #5A6B60;");
        iconeCadeado.setScaleX(0.9);
        iconeCadeado.setScaleY(0.9);

        String estiloInput = "-fx-background-color: transparent; -fx-text-fill: #1E2E24; "
                + "-fx-prompt-text-fill: #8C9B92; -fx-font-size: 14px; -fx-padding: 0;";
        passwordField.setStyle(estiloInput);
        textFieldVisivel.setStyle(estiloInput);

        StackPane stackInput = new StackPane(passwordField, textFieldVisivel);
        HBox.setHgrow(stackInput, Priority.ALWAYS);

        Button btnOlho = new Button();
        btnOlho.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-padding: 4;");
        SVGPath iconeOlho = new SVGPath();
        iconeOlho.setContent("M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z");
        iconeOlho.setStyle("-fx-fill: #5A6B60;");
        iconeOlho.setScaleX(0.85);
        iconeOlho.setScaleY(0.85);
        btnOlho.setGraphic(iconeOlho);

        btnOlho.setOnAction(e -> {
            senhaVisivel = !senhaVisivel;
            textFieldVisivel.setVisible(senhaVisivel);
            textFieldVisivel.setManaged(senhaVisivel);
            passwordField.setVisible(!senhaVisivel);
            passwordField.setManaged(!senhaVisivel);
        });

        container.getChildren().addAll(iconeCadeado, stackInput, btnOlho);
        return container;
    }

    public void preencherEmailComMensagem(String email, String mensagemSucesso) {
        if (email != null) {
            txtEmail.setText(email);
        }
        if (mensagemSucesso != null && !mensagemSucesso.isEmpty()) {
            exibirMensagem(mensagemSucesso, false);
        }
        pwdSenha.requestFocus();
    }

    public void exibirMensagem(String mensagem, boolean erro) {
        lblMensagemFeedback.setText(mensagem);
        lblMensagemFeedback.setVisible(true);
        lblMensagemFeedback.setManaged(true);
        if (erro) {
            lblMensagemFeedback.setStyle("-fx-text-fill: #B42318; -fx-background-color: #FEF3F2; "
                    + "-fx-border-color: #FECDCA; -fx-border-radius: 6; -fx-background-radius: 6; "
                    + "-fx-padding: 8 12 8 12; -fx-font-size: 12.5px; -fx-font-weight: bold;");
        } else {
            lblMensagemFeedback.setStyle("-fx-text-fill: #067647; -fx-background-color: #ECFDF3; "
                    + "-fx-border-color: #ABEFC6; -fx-border-radius: 6; -fx-background-radius: 6; "
                    + "-fx-padding: 8 12 8 12; -fx-font-size: 12.5px; -fx-font-weight: bold;");
        }
    }

    public void ocultarMensagem() {
        lblMensagemFeedback.setVisible(false);
        lblMensagemFeedback.setManaged(false);
    }
}

