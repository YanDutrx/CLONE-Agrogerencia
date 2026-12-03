package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 * Utilitário visual centralizado para manter consistência da identidade gráfica do AGROGESTÃO
 * em todas as telas (RNF4.1, RNF4.2 e RNF4.3).
 *
 * Padrões GRASP aplicados:
 * - Pure Fabrication (Invenção Pura): Centraliza estilos e componentes JavaFX reutilizáveis.
 */
public final class EstiloAgroGestao {

    public static final String COR_HEADER = "#1D4430";
    public static final String COR_PRIMARIA = "#23533B";
    public static final String COR_PRIMARIA_HOVER = "#193E2B";
    public static final String COR_TITULO = "#183D2B";
    public static final String COR_FUNDO_CLARO = "#EEF3ED";
    public static final String COR_FUNDO_AREA = "#F4F7F3";
    public static final String COR_TEXTO_SECUNDARIO = "#5F7066";
    public static final String COR_BORDA_CAMPO = "#D0D7DE";

    private EstiloAgroGestao() {
    }

    public static Label criarTitulo(String texto) {
        Label lbl = new Label(texto);
        lbl.setStyle("-fx-text-fill: " + COR_TITULO + "; -fx-font-size: 22px; -fx-font-weight: bold;");
        return lbl;
    }

    public static Label criarSubtitulo(String texto) {
        Label lbl = new Label(texto);
        lbl.setStyle("-fx-text-fill: " + COR_TEXTO_SECUNDARIO + "; -fx-font-size: 13px;");
        lbl.setWrapText(true);
        return lbl;
    }

    public static Label criarRotuloCampo(String texto) {
        Label lbl = new Label(texto);
        lbl.setStyle("-fx-text-fill: #2B4235; -fx-font-size: 12px; -fx-font-weight: bold;");
        return lbl;
    }

    public static TextField criarCampoTexto(String prompt) {
        TextField campo = new TextField();
        campo.setPromptText(prompt);
        campo.setPrefHeight(38);
        String estiloNormal = "-fx-background-color: #FFFFFF; -fx-border-color: " + COR_BORDA_CAMPO + "; "
                + "-fx-border-width: 1.2; -fx-border-radius: 8; -fx-background-radius: 8; "
                + "-fx-padding: 0 12 0 12; -fx-font-size: 13px; -fx-text-fill: #1E2E24; "
                + "-fx-prompt-text-fill: #8C9B92;";
        String estiloFoco = "-fx-background-color: #FFFFFF; -fx-border-color: " + COR_PRIMARIA + "; "
                + "-fx-border-width: 1.6; -fx-border-radius: 8; -fx-background-radius: 8; "
                + "-fx-padding: 0 12 0 12; -fx-font-size: 13px; -fx-text-fill: #1E2E24; "
                + "-fx-prompt-text-fill: #8C9B92;";
        campo.setStyle(estiloNormal);
        campo.focusedProperty().addListener((obs, oldVal, newVal) ->
                campo.setStyle(newVal ? estiloFoco : estiloNormal));
        return campo;
    }

    public static Button criarBotaoPrimario(String texto) {
        Button btn = new Button(texto);
        btn.setPrefHeight(40);
        String estiloNormal = "-fx-background-color: " + COR_PRIMARIA + "; -fx-text-fill: #FFFFFF; "
                + "-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-background-radius: 8; "
                + "-fx-padding: 0 18 0 18; -fx-cursor: hand;";
        String estiloHover = "-fx-background-color: " + COR_PRIMARIA_HOVER + "; -fx-text-fill: #FFFFFF; "
                + "-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-background-radius: 8; "
                + "-fx-padding: 0 18 0 18; -fx-cursor: hand;";
        btn.setStyle(estiloNormal);
        btn.setOnMouseEntered(e -> btn.setStyle(estiloHover));
        btn.setOnMouseExited(e -> btn.setStyle(estiloNormal));
        return btn;
    }

    public static Button criarBotaoSecundario(String texto) {
        Button btn = new Button(texto);
        btn.setPrefHeight(40);
        String estiloNormal = "-fx-background-color: #EEF4EF; -fx-text-fill: #1D4A34; "
                + "-fx-border-color: #B7CEBC; -fx-border-radius: 8; -fx-background-radius: 8; "
                + "-fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 0 16 0 16; -fx-cursor: hand;";
        String estiloHover = "-fx-background-color: #DFECE1; -fx-text-fill: #1D4A34; "
                + "-fx-border-color: #9BBFA3; -fx-border-radius: 8; -fx-background-radius: 8; "
                + "-fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 0 16 0 16; -fx-cursor: hand;";
        btn.setStyle(estiloNormal);
        btn.setOnMouseEntered(e -> btn.setStyle(estiloHover));
        btn.setOnMouseExited(e -> btn.setStyle(estiloNormal));
        return btn;
    }

    public static Button criarBotaoPerigo(String texto) {
        Button btn = new Button(texto);
        btn.setPrefHeight(36);
        String estiloNormal = "-fx-background-color: #FFFFFF; -fx-text-fill: #B42318; "
                + "-fx-border-color: #F04438; -fx-border-width: 1.2; -fx-border-radius: 8; "
                + "-fx-background-radius: 8; -fx-font-size: 12.5px; -fx-font-weight: bold; "
                + "-fx-padding: 0 14 0 14; -fx-cursor: hand;";
        String estiloHover = "-fx-background-color: #FEF3F2; -fx-text-fill: #B42318; "
                + "-fx-border-color: #D92D20; -fx-border-width: 1.2; -fx-border-radius: 8; "
                + "-fx-background-radius: 8; -fx-font-size: 12.5px; -fx-font-weight: bold; "
                + "-fx-padding: 0 14 0 14; -fx-cursor: hand;";
        btn.setStyle(estiloNormal);
        btn.setOnMouseEntered(e -> btn.setStyle(estiloHover));
        btn.setOnMouseExited(e -> btn.setStyle(estiloNormal));
        return btn;
    }

    public static Label criarRotuloFeedback() {
        Label lbl = new Label();
        lbl.setWrapText(true);
        lbl.setVisible(false);
        lbl.setManaged(false);
        lbl.setMaxWidth(Double.MAX_VALUE);
        return lbl;
    }

    public static void exibirMensagem(Label lbl, String mensagem, boolean erro) {
        lbl.setText(mensagem);
        lbl.setVisible(true);
        lbl.setManaged(true);
        if (erro) {
            lbl.setStyle("-fx-text-fill: #B42318; -fx-background-color: #FEF3F2; "
                    + "-fx-border-color: #FECDCA; -fx-border-radius: 6; -fx-background-radius: 6; "
                    + "-fx-padding: 8 12 8 12; -fx-font-size: 12.5px; -fx-font-weight: bold;");
        } else {
            lbl.setStyle("-fx-text-fill: #067647; -fx-background-color: #ECFDF3; "
                    + "-fx-border-color: #ABEFC6; -fx-border-radius: 6; -fx-background-radius: 6; "
                    + "-fx-padding: 8 12 8 12; -fx-font-size: 12.5px; -fx-font-weight: bold;");
        }
    }

    public static void ocultarMensagem(Label lbl) {
        lbl.setVisible(false);
        lbl.setManaged(false);
    }

    public static VBox criarCard() {
        VBox card = new VBox(14);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 12; "
                + "-fx-border-color: #DCE5DD; -fx-border-radius: 12;");
        DropShadow sombra = new DropShadow();
        sombra.setRadius(10);
        sombra.setOffsetY(2);
        sombra.setColor(Color.rgb(0, 0, 0, 0.06));
        card.setEffect(sombra);
        return card;
    }

    public static VBox criarCartaoIndicador(String titulo, Label lblValor) {
        VBox card = new VBox(4);
        card.setPadding(new Insets(14, 18, 14, 18));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 10; "
                + "-fx-border-color: #D4E0D6; -fx-border-radius: 10;");

        Label lblTitulo = new Label(titulo);
        lblTitulo.setStyle("-fx-text-fill: " + COR_TEXTO_SECUNDARIO + "; -fx-font-size: 12px; -fx-font-weight: bold;");

        lblValor.setStyle("-fx-text-fill: " + COR_TITULO + "; -fx-font-size: 20px; -fx-font-weight: bold;");

        card.getChildren().addAll(lblTitulo, lblValor);
        return card;
    }
}
