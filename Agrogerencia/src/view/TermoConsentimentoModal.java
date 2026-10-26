package view;

import controller.ControladorDeCadastrarProdutorRural;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import model.AceiteTermo;

import java.time.LocalDateTime;

/**
 * Janela modal para exibição e coleta formal do Termo de Consentimento e Privacidade (LGPD).
 *
 * Requisitos atendidos:
 * - RF1.7 [RN-10]: Exibir obrigatoriamente o Termo de Consentimento e Privacidade conforme a LGPD,
 *   condicionando a continuidade ao aceite formal.
 * - RF1.8 [RN-10]: Exibir versão vigente e data/hora no formato local DD/MM/AAAA HH:mm:ss.
 * - RF1.9 [RN-10]: Permitir recusar o termo, acionando o bloqueio imediato do acesso e logout.
 */
public class TermoConsentimentoModal {

    private static final String TEXTO_TERMO_LGPD =
            "TERMO DE CONSENTIMENTO E POLÍTICA DE PRIVACIDADE DE DADOS PESSOAIS\n"
            + "SISTEMA AGROGESTÃO — EM CONFORMIDADE COM A LGPD (LEI FEDERAL Nº 13.709/2018)\n\n"
            + "1. OBJETO E FINALIDADE DO TRATAMENTO DE DADOS\n"
            + "Este Termo regula a coleta, o armazenamento e o tratamento dos dados pessoais fornecidos pelo "
            + "Produtor Rural / Gerente da Propriedade no âmbito do sistema AGROGESTÃO. Os dados coletados "
            + "(Nome Completo, CPF ou CNPJ, Telefone/WhatsApp e Endereço de E-mail) destinam-se exclusivamente "
            + "à identificação do titular, autenticação segura, gestão territorial de talhões, planejamento "
            + "de safras, monitoramento de manejos agrícolas e apuração de resultados financeiros da propriedade.\n\n"
            + "2. SEGURANÇA E ARMAZENAMENTO CRIPTOGRÁFICO (RNF1.2 / RF1.6)\n"
            + "O sistema AGROGESTÃO adota medidas técnicas aptas a proteger os dados pessoais de acessos não "
            + "autorizados. As senhas de acesso nunca são armazenadas em texto puro, sendo processadas mediante "
            + "derivação criptográfica segura (PBKDF2WithHmacSHA256 com Salt aleatório).\n\n"
            + "3. REGISTRO IMUTÁVEL E AUDITORIA DO CONSENTIMENTO (RF1.8 / RN-10)\n"
            + "Em estrita observância ao Art. 8º da Lei nº 13.709/2018 (LGPD), o aceite a este Termo será "
            + "registrado de forma imutável e auditável, vinculando o titular à versão vigente do documento e "
            + "ao carimbo de tempo (timestamp) oficial do servidor no formato ISO (AAAA-MM-DDTHH:mm:ss).\n\n"
            + "4. DIREITOS DO TITULAR E CONSEQUÊNCIA DA RECUSA (RF1.9 / RN-10)\n"
            + "O consentimento livre, informado e inequívoco é condição indispensável para a operação do sistema. "
            + "Caso o Produtor Rural opte por NÃO ACEITAR ou RECUSAR este Termo de Consentimento, o sistema "
            + "realizará o encerramento imediato da sessão (logout) e bloqueará o acesso a quaisquer telas "
            + "operacionais da plataforma AGROGESTÃO.\n\n"
            + "Ao clicar em 'Aceitar Termo (LGPD)', você declara ter lido, compreendido e concordado integralmente "
            + "com as disposições deste Termo de Consentimento e Privacidade.";

    /**
     * Exibe o modal do Termo de Consentimento LGPD e retorna {@code true} se o produtor aceitou,
     * ou {@code false} caso tenha recusado.
     *
     * @param owner          Janela pai
     * @param tituloContexto Título contextual (ex: "Leitura e Aceite no Cadastro" ou "Primeiro Acesso - Confirmação LGPD")
     * @param aceiteExistente Registro de aceite já vinculado ao produtor (opcional, para exibição no primeiro acesso)
     * @return {@code true} se o termo foi formalmente aceito; {@code false} se foi recusado.
     */
    public static boolean exibirModalConsentimento(Stage owner, String tituloContexto, AceiteTermo aceiteExistente) {
        final boolean[] resultadoAceite = {false};

        Stage dialog = new Stage();
        if (owner != null) {
            dialog.initOwner(owner);
        }
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initStyle(StageStyle.DECORATED);
        dialog.setTitle("Termo de Consentimento e Privacidade - LGPD");
        dialog.setMinWidth(640);
        dialog.setMinHeight(520);

        VBox root = new VBox(14);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: #FFFFFF;");

        // Cabeçalho do modal
        VBox headerBox = new VBox(4);
        Label lblBadge = new Label("CONFORMIDADE LGPD • LEI FEDERAL Nº 13.709/2018");
        lblBadge.setStyle("-fx-text-fill: #23533B; -fx-font-size: 11px; -fx-font-weight: bold; "
                + "-fx-background-color: #E8F1EC; -fx-padding: 4 10 4 10; -fx-background-radius: 12;");

        Label lblTitulo = new Label(tituloContexto != null ? tituloContexto : "Termo de Consentimento e Privacidade");
        lblTitulo.setStyle("-fx-text-fill: #173F2C; -fx-font-size: 20px; -fx-font-weight: bold;");

        String dataExibicao = (aceiteExistente != null)
                ? aceiteExistente.getDataHoraFormatoExibicao()
                : LocalDateTime.now().format(AceiteTermo.FORMATO_EXIBICAO_INTERFACE);
        String versaoExibicao = (aceiteExistente != null)
                ? aceiteExistente.getVersaoTermo()
                : ControladorDeCadastrarProdutorRural.VERSAO_VIGENTE_TERMO;

        Label lblMetadados = new Label("Versão vigente: " + versaoExibicao + "   |   Data/Hora (RN-10): " + dataExibicao);
        lblMetadados.setStyle("-fx-text-fill: #5A6B60; -fx-font-size: 12px;");

        headerBox.getChildren().addAll(lblBadge, lblTitulo, lblMetadados);

        // Área de texto do Termo
        TextArea txtTermo = new TextArea(TEXTO_TERMO_LGPD);
        txtTermo.setEditable(false);
        txtTermo.setWrapText(true);
        txtTermo.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 13px; "
                + "-fx-control-inner-background: #F8FAF7; -fx-text-fill: #26382E; "
                + "-fx-border-color: #CED7D0; -fx-border-radius: 8; -fx-background-radius: 8;");
        VBox.setVgrow(txtTermo, Priority.ALWAYS);

        // Aviso legal RN-10 / RF1.9
        Label lblAvisoRecusa = new Label(
                "Atenção (RF1.9 / RN-10): A recusa deste termo bloqueia imediatamente o acesso ao sistema.");
        lblAvisoRecusa.setStyle("-fx-text-fill: #8A4B08; -fx-font-size: 12px; -fx-font-weight: bold; "
                + "-fx-background-color: #FEF6E7; -fx-padding: 8 12 8 12; -fx-background-radius: 6;");
        lblAvisoRecusa.setMaxWidth(Double.MAX_VALUE);

        // Botões de ação (RNF4.2: alto contraste e área de toque visível)
        HBox botoesBox = new HBox(12);
        botoesBox.setAlignment(Pos.CENTER_RIGHT);

        Button btnRecusar = new Button("Recusar Termo e Bloquear Acesso");
        btnRecusar.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #B42318; "
                + "-fx-border-color: #F04438; -fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8; "
                + "-fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 10 18 10 18; -fx-cursor: hand;");
        btnRecusar.setOnAction(e -> {
            resultadoAceite[0] = false;
            dialog.close();
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnAceitar = new Button("Li e Aceito o Termo (LGPD)  →");
        btnAceitar.setStyle("-fx-background-color: #23533B; -fx-text-fill: #FFFFFF; "
                + "-fx-background-radius: 8; -fx-font-size: 13px; -fx-font-weight: bold; "
                + "-fx-padding: 10 22 10 22; -fx-cursor: hand;");
        btnAceitar.setOnAction(e -> {
            resultadoAceite[0] = true;
            dialog.close();
        });

        botoesBox.getChildren().addAll(btnRecusar, spacer, btnAceitar);

        root.getChildren().addAll(headerBox, txtTermo, lblAvisoRecusa, botoesBox);

        Scene scene = new Scene(root, 660, 540, Color.WHITE);
        dialog.setScene(scene);
        dialog.showAndWait();

        return resultadoAceite[0];
    }
}

