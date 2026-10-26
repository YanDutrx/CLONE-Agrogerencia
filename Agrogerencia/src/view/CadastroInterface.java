package view;

import controller.ControladorDeCadastrarProdutorRural;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;

/**
 * Classe de fronteira (View / Boundary) responsável pela interface de Cadastro do Produtor Rural
 * e coleta do Aceite do Termo de Consentimento LGPD.
 *
 *Segue fielmente o Diagrama de Classes e o Diagrama de Comunicação 01 (DSS01 - Cadastrar Produtor Rural):
 * - 1: solicitarCadastro(nomeCompleto, cpfOuCnpj, telefone, email, senha, termoAceito)
 * - 1.1: formularioValido = validarFormatoDados(nomeCompleto, cpfOuCnpj, telefone, email, senha, termoAceito)
 * - 1.2: [formularioValido == true] msgErro = cadastrarProdutorRural(nomeCompleto, cpfOuCnpj, telefone, email, senha, termoAceito)
 */
public class CadastroInterface extends VBox {

    private final ControladorDeCadastrarProdutorRural controladorDeCadastrarProdutorRural;
    private final Runnable acaoVoltarParaLogin;
    private final CallbackCadastroSucesso callbackCadastroSucesso;

    private TextField txtNomeCompleto;
    private TextField txtCpfOuCnpj;
    private TextField txtTelefone;
    private TextField txtEmail;
    private PasswordField pwdSenha;
    private TextField txtSenhaVisivel;
    private boolean senhaVisivel = false;
    private CheckBox chkTermoAceito;
    private Label lblMensagemFeedback;

    @FunctionalInterface
    public interface CallbackCadastroSucesso {
        void onCadastroConcluido(String emailCadastrado, String mensagemSucesso);
    }

    public CadastroInterface(
            ControladorDeCadastrarProdutorRural controladorDeCadastrarProdutorRural,
            Runnable acaoVoltarParaLogin,
            CallbackCadastroSucesso callbackCadastroSucesso) {
        this.controladorDeCadastrarProdutorRural = controladorDeCadastrarProdutorRural;
        this.acaoVoltarParaLogin = acaoVoltarParaLogin;
        this.callbackCadastroSucesso = callbackCadastroSucesso;
        inicializarComponentes();
    }

    /**
     * Método especificado no Diagrama de Classes e Diagrama de Comunicação 01 (mensagem 1).
     *
     * @param nomeCompleto Nome completo informado pelo produtor rural
     * @param cpfOuCnpj    CPF ou CNPJ informado
     * @param telefone     Telefone/WhatsApp informado
     * @param email        E-mail informado
     * @param senha        Senha informada
     * @param termoAceito  Status do aceite formal do Termo de Consentimento LGPD
     */
    public void solicitarCadastro(
            String nomeCompleto,
            String cpfOuCnpj,
            String telefone,
            String email,
            String senha,
            boolean termoAceito) {

        // 1.1: formularioValido = validarFormatoDados(nomeCompleto, cpfOuCnpj, telefone, email, senha, termoAceito)
        boolean formularioValido = validarFormatoDados(
                nomeCompleto, cpfOuCnpj, telefone, email, senha, termoAceito);

        // 1.2: [formularioValido == true] msgErro = cadastrarProdutorRural(...)
        if (formularioValido) {
            String msgErro = controladorDeCadastrarProdutorRural.cadastrarProdutorRural(
                    nomeCompleto, cpfOuCnpj, telefone, email, senha, termoAceito);

            if (msgErro == null) {
                String dataAceiteExibicao = controladorDeCadastrarProdutorRural.getUltimoAceiteRegistrado() != null
                        ? controladorDeCadastrarProdutorRural.getUltimoAceiteRegistrado().getDataHoraFormatoExibicao()
                        : "";
                String msgSucesso = "Produtor Rural cadastrado com sucesso! Aceite LGPD registrado em " + dataAceiteExibicao + ".";
                exibirMensagem(msgSucesso, false);
                limparFormulario();
                if (callbackCadastroSucesso != null) {
                    callbackCadastroSucesso.onCadastroConcluido(email != null ? email.trim() : "", msgSucesso);
                }
            } else {
                exibirMensagem(msgErro, true);
            }
        }
    }

    /**
     * Valida o formato dos dados na camada de interface conforme Diagrama de Classes
     * e Diagrama de Comunicação 01 (mensagem 1.1) e requisitos RF1.1, RF1.7 e RF1.9.
     *
     * @return {@code true} se o formato de todos os campos e o aceite do termo forem válidos;
     *         {@code false} caso contrário.
     */
    private boolean validarFormatoDados(
            String nomeCompleto,
            String cpfOuCnpj,
            String telefone,
            String email,
            String senha,
            boolean termoAceito) {

        if (nomeCompleto == null || nomeCompleto.trim().isEmpty()) {
            exibirMensagem("Informe o Nome Completo do produtor rural.", true);
            return false;
        }
        if (nomeCompleto.trim().split("\\s+").length < 2) {
            exibirMensagem("Informe o Nome Completo (nome e sobrenome).", true);
            return false;
        }

        if (cpfOuCnpj == null || cpfOuCnpj.trim().isEmpty()) {
            exibirMensagem("Informe o CPF (XXXXXXXXX-XX) ou CNPJ (XXXXXXXX/XXXX-XX).", true);
            return false;
        }
        String docLimpo = cpfOuCnpj.replaceAll("[.\\-/\\s]", "");
        if (docLimpo.length() != 11 && docLimpo.length() != 14) {
            exibirMensagem("Formato de CPF/CNPJ inválido: informe 11 dígitos (CPF) ou 14 posições (CNPJ).", true);
            return false;
        }

        if (telefone == null || telefone.trim().isEmpty()) {
            exibirMensagem("Informe o Telefone/WhatsApp no formato XX XXXXXXXXX.", true);
            return false;
        }
        String foneDigitos = telefone.replaceAll("\\D", "");
        if (foneDigitos.length() < 10 || foneDigitos.length() > 11) {
            exibirMensagem("Formato de Telefone/WhatsApp inválido: informe DDD + número (10 ou 11 dígitos).", true);
            return false;
        }

        if (email == null || email.trim().isEmpty()
                || !email.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            exibirMensagem("Formato de e-mail inválido (ex: produtor@agrogestao.com.br).", true);
            return false;
        }

        if (senha == null || senha.length() < 8
                || !senha.matches(".*[A-Z].*")
                || !senha.matches(".*\\d.*")) {
            exibirMensagem("A senha deve ter no mínimo 8 caracteres, ao menos 1 letra maiúscula e 1 número inteiro.", true);
            return false;
        }

        if (!termoAceito) {
            exibirMensagem("Acesso bloqueado (RN-10 / RF1.7): É obrigatório aceitar o Termo de Consentimento LGPD.", true);
            return false;
        }

        return true;
    }

    private void inicializarComponentes() {
        this.setSpacing(10);
        this.setPadding(new Insets(24, 38, 24, 38));
        this.setAlignment(Pos.CENTER_LEFT);
        this.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 0 16 16 0;");

        // Cabeçalho
        Label lblTitulo = new Label("Cadastro de Produtor");
        lblTitulo.setStyle("-fx-text-fill: #183D2B; -fx-font-size: 24px; -fx-font-weight: bold;");

        Label lblSubtitulo = new Label("Preencha seus dados obrigatórios e registre seu aceite LGPD.");
        lblSubtitulo.setStyle("-fx-text-fill: #5F7066; -fx-font-size: 12.5px;");
        lblSubtitulo.setWrapText(true);

        // Campos de entrada com ícones no padrão da referência visual
        txtNomeCompleto = new TextField();
        txtNomeCompleto.setPromptText("Nome Completo");
        HBox boxNome = criarCampoComIcone(
                "M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z",
                txtNomeCompleto);

        txtCpfOuCnpj = new TextField();
        txtCpfOuCnpj.setPromptText("CPF (000.000.000-00) ou CNPJ (00.000.000/0001-00)");
        HBox boxCpfCnpj = criarCampoComIcone(
                "M20 4H4c-1.11 0-1.99.89-1.99 2L2 18c0 1.11.89 2 2 2h16c1.11 0 2-.89 2-2V6c0-1.11-.89-2-2-2zm0 14H4V6h16v12zM6 10h2v2H6zm0 4h8v2H6zm10 0h2v2h-2zm-6-4h8v2h-8z",
                txtCpfOuCnpj);

        txtTelefone = new TextField();
        txtTelefone.setPromptText("Telefone / WhatsApp (XX XXXXXXXXX)");
        HBox boxTelefone = criarCampoComIcone(
                "M6.62 10.79c1.44 2.83 3.76 5.14 6.59 6.59l2.2-2.2c.27-.27.67-.36 1.02-.24 1.12.37 2.33.57 3.57.57.55 0 1 .45 1 1V20c0 .55-.45 1-1 1-9.39 0-17-7.61-17-17 0-.55.45-1 1-1h3.5c.55 0 1 .45 1 1 0 1.25.2 2.45.57 3.57.11.35.03.74-.25 1.02l-2.2 2.2z",
                txtTelefone);

        txtEmail = new TextField();
        txtEmail.setPromptText("E-mail (produtor@agrogestao.com.br)");
        HBox boxEmail = criarCampoComIcone(
                "M20 4H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 4l-8 5-8-5V6l8 5 8-5v2z",
                txtEmail);

        // Campo de Senha com botão de olho para mostrar/ocultar
        pwdSenha = new PasswordField();
        pwdSenha.setPromptText("Senha (mín. 8 dígitos, 1 maiúscula e 1 inteiro)");
        txtSenhaVisivel = new TextField();
        txtSenhaVisivel.setPromptText("Senha (mín. 8 dígitos, 1 maiúscula e 1 inteiro)");
        txtSenhaVisivel.setVisible(false);
        txtSenhaVisivel.setManaged(false);
        txtSenhaVisivel.textProperty().bindBidirectional(pwdSenha.textProperty());

        HBox boxSenha = criarCampoSenha(pwdSenha, txtSenhaVisivel);

        // Bloco de Consentimento LGPD (RF1.7, RF1.8, RF1.9, RN-10)
        VBox boxLgpd = new VBox(5);
        boxLgpd.setPadding(new Insets(8, 10, 8, 10));
        boxLgpd.setStyle("-fx-background-color: #F2F7F2; -fx-border-color: #C7DEC7; "
                + "-fx-border-radius: 8; -fx-background-radius: 8;");

        chkTermoAceito = new CheckBox("Li e aceito o Termo de Consentimento e Privacidade (LGPD)");
        chkTermoAceito.setStyle("-fx-text-fill: #1E3F2C; -fx-font-size: 12px; -fx-font-weight: bold; -fx-cursor: hand;");
        chkTermoAceito.setWrapText(true);

        Hyperlink linkLerTermo = new Hyperlink("📄 Ler o Termo de Consentimento LGPD na íntegra (Versão "
                + ControladorDeCadastrarProdutorRural.VERSAO_VIGENTE_TERMO + ")");
        linkLerTermo.setStyle("-fx-text-fill: #23533B; -fx-font-size: 11.5px; -fx-underline: true; -fx-padding: 0 0 0 22;");
        linkLerTermo.setOnAction(e -> abrirModalTermoConsentimento());

        boxLgpd.getChildren().addAll(chkTermoAceito, linkLerTermo);

        // Feedback de validação (RNF4.3)
        lblMensagemFeedback = new Label();
        lblMensagemFeedback.setWrapText(true);
        lblMensagemFeedback.setVisible(false);
        lblMensagemFeedback.setManaged(false);
        lblMensagemFeedback.setMaxWidth(Double.MAX_VALUE);

        // Botão principal Cadastrar
        Button btnCadastrar = new Button("Cadastrar Produtor   →");
        btnCadastrar.setMaxWidth(Double.MAX_VALUE);
        btnCadastrar.setPrefHeight(42);
        String estiloBtnNormal = "-fx-background-color: #23533B; -fx-text-fill: #FFFFFF; "
                + "-fx-font-size: 14.5px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-cursor: hand;";
        String estiloBtnHover = "-fx-background-color: #193E2B; -fx-text-fill: #FFFFFF; "
                + "-fx-font-size: 14.5px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-cursor: hand;";
        btnCadastrar.setStyle(estiloBtnNormal);
        btnCadastrar.setOnMouseEntered(e -> btnCadastrar.setStyle(estiloBtnHover));
        btnCadastrar.setOnMouseExited(e -> btnCadastrar.setStyle(estiloBtnNormal));
        btnCadastrar.setOnAction(e -> acionarSolicitarCadastro());

        // Link para voltar para a tela de Login (SolicitacaoInterface)
        HBox boxRodape = new HBox();
        boxRodape.setAlignment(Pos.CENTER);
        Hyperlink linkVoltarLogin = new Hyperlink("← Já possui uma conta? Voltar para o Login");
        linkVoltarLogin.setStyle("-fx-text-fill: #23533B; -fx-font-size: 12.5px; -fx-font-weight: bold;");
        linkVoltarLogin.setOnAction(e -> {
            ocultarMensagem();
            if (acaoVoltarParaLogin != null) {
                acaoVoltarParaLogin.run();
            }
        });
        boxRodape.getChildren().add(linkVoltarLogin);

        this.getChildren().addAll(
                lblTitulo,
                lblSubtitulo,
                boxNome,
                boxCpfCnpj,
                boxTelefone,
                boxEmail,
                boxSenha,
                boxLgpd,
                lblMensagemFeedback,
                btnCadastrar,
                boxRodape
        );
    }

    private void acionarSolicitarCadastro() {
        String senhaAtual = senhaVisivel ? txtSenhaVisivel.getText() : pwdSenha.getText();
        solicitarCadastro(
                txtNomeCompleto.getText(),
                txtCpfOuCnpj.getText(),
                txtTelefone.getText(),
                txtEmail.getText(),
                senhaAtual,
                chkTermoAceito.isSelected()
        );
    }

    private void abrirModalTermoConsentimento() {
        Stage stage = (Stage) (this.getScene() != null ? this.getScene().getWindow() : null);
        boolean aceitou = TermoConsentimentoModal.exibirModalConsentimento(
                stage,
                "Termo de Consentimento e Privacidade (LGPD)",
                null
        );
        chkTermoAceito.setSelected(aceitou);
        if (aceitou) {
            exibirMensagem("Termo de Consentimento LGPD aceito. Preencha os dados e conclua seu cadastro.", false);
        } else {
            // RF1.9 / RN-10: Bloqueio imediato caso o termo seja recusado
            exibirMensagem("Termo de Consentimento recusado (RF1.9): O cadastro e o acesso ao sistema estão bloqueados até o aceite formal.", true);
        }
    }

    private HBox criarCampoComIcone(String svgData, TextField textField) {
        HBox container = new HBox(10);
        container.setAlignment(Pos.CENTER_LEFT);
        container.setPadding(new Insets(0, 12, 0, 12));
        container.setPrefHeight(38);
        container.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D0D7DE; "
                + "-fx-border-width: 1.2; -fx-border-radius: 8; -fx-background-radius: 8;");

        SVGPath icone = new SVGPath();
        icone.setContent(svgData);
        icone.setStyle("-fx-fill: #63736A;");
        icone.setScaleX(0.8);
        icone.setScaleY(0.8);

        textField.setStyle("-fx-background-color: transparent; -fx-text-fill: #1E2E24; "
                + "-fx-prompt-text-fill: #8C9B92; -fx-font-size: 13px; -fx-padding: 0;");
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

        container.getChildren().addAll(icone, textField);
        return container;
    }

    private HBox criarCampoSenha(PasswordField passwordField, TextField textFieldVisivel) {
        HBox container = new HBox(10);
        container.setAlignment(Pos.CENTER_LEFT);
        container.setPadding(new Insets(0, 10, 0, 12));
        container.setPrefHeight(38);
        container.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D0D7DE; "
                + "-fx-border-width: 1.2; -fx-border-radius: 8; -fx-background-radius: 8;");

        SVGPath iconeCadeado = new SVGPath();
        iconeCadeado.setContent("M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zm3.1-9H8.9V6c0-1.71 1.39-3.1 3.1-3.1 1.71 0 3.1 1.39 3.1 3.1v2z");
        iconeCadeado.setStyle("-fx-fill: #63736A;");
        iconeCadeado.setScaleX(0.8);
        iconeCadeado.setScaleY(0.8);

        String estiloInput = "-fx-background-color: transparent; -fx-text-fill: #1E2E24; "
                + "-fx-prompt-text-fill: #8C9B92; -fx-font-size: 13px; -fx-padding: 0;";
        passwordField.setStyle(estiloInput);
        textFieldVisivel.setStyle(estiloInput);

        StackPane stackInput = new StackPane(passwordField, textFieldVisivel);
        HBox.setHgrow(stackInput, Priority.ALWAYS);

        Button btnOlho = new Button();
        btnOlho.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-padding: 2;");
        SVGPath iconeOlho = new SVGPath();
        iconeOlho.setContent("M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z");
        iconeOlho.setStyle("-fx-fill: #63736A;");
        iconeOlho.setScaleX(0.8);
        iconeOlho.setScaleY(0.8);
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

    public void exibirMensagem(String mensagem, boolean erro) {
        lblMensagemFeedback.setText(mensagem);
        lblMensagemFeedback.setVisible(true);
        lblMensagemFeedback.setManaged(true);
        if (erro) {
            lblMensagemFeedback.setStyle("-fx-text-fill: #B42318; -fx-background-color: #FEF3F2; "
                    + "-fx-border-color: #FECDCA; -fx-border-radius: 6; -fx-background-radius: 6; "
                    + "-fx-padding: 6 10 6 10; -fx-font-size: 12px; -fx-font-weight: bold;");
        } else {
            lblMensagemFeedback.setStyle("-fx-text-fill: #067647; -fx-background-color: #ECFDF3; "
                    + "-fx-border-color: #ABEFC6; -fx-border-radius: 6; -fx-background-radius: 6; "
                    + "-fx-padding: 6 10 6 10; -fx-font-size: 12px; -fx-font-weight: bold;");
        }
    }

    public void ocultarMensagem() {
        lblMensagemFeedback.setVisible(false);
        lblMensagemFeedback.setManaged(false);
    }

    public void limparFormulario() {
        txtNomeCompleto.clear();
        txtCpfOuCnpj.clear();
        txtTelefone.clear();
        txtEmail.clear();
        pwdSenha.clear();
        txtSenhaVisivel.clear();
        chkTermoAceito.setSelected(false);
    }
}

