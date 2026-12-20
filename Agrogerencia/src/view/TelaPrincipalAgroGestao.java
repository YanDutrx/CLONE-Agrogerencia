package view;

import controller.ControladorDeCadastrarPropriedadeRural;
import controller.ControladorDeCustosEFechamento;
import controller.ControladorDeGerenciarCulturas;
import controller.ControladorDeGerenciarTalhoes;
import controller.ControladorDeIndicadoresEDashboard;
import controller.ControladorDeManejosEPrazos;
import controller.ControladorDePlantios;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import model.ProdutorRural;

/**
 * Painel principal do sistema AGROGESTÃO exibido após autenticação e aceite formal do Termo LGPD.
 * Integra a navegação entre todos os Casos de Uso operacionais (CU03 a CU15):
 * - Dashboard Gerencial (CU15)
 * - Propriedade Rural (CU03)
 * - Talhões (CU04)
 * - Culturas Agrícolas (CU05)
 * - Plantios (CU06, CU07, CU11)
 * - Quadro de Avisos e Prazos (CU08)
 * - Manejos e Chuvas (CU09, CU10)
 * - Custos e Fechamento de Safra (CU12, CU13)
 * - Indicadores da Safra (CU14)
 */
public class TelaPrincipalAgroGestao extends BorderPane {

    private final ProdutorRural produtor;
    private final Runnable acaoSair;

    private final DashboardGerencialInterface viewDashboard;
    private final CadastroPropriedadeInterface viewPropriedade;
    private final GerenciarTalhoesInterface viewTalhoes;
    private final GerenciarCulturasInterface viewCulturas;
    private final PlantiosInterface viewPlantios;
    private final QuadroAvisosInterface viewQuadroAvisos;
    private final ManejosEChuvasInterface viewManejosEChuvas;
    private final CustosEFechamentoInterface viewCustosEFechamento;
    private final IndicadoresSafraInterface viewIndicadores;

    private ScrollPane scrollConteudo;
    private Button btnNavDashboard;
    private Button btnNavPropriedade;
    private Button btnNavTalhoes;
    private Button btnNavCulturas;
    private Button btnNavPlantios;
    private Button btnNavQuadroAvisos;
    private Button btnNavManejosEChuvas;
    private Button btnNavCustosEFechamento;
    private Button btnNavIndicadores;

    public TelaPrincipalAgroGestao(
            ProdutorRural produtor,
            ControladorDeCadastrarPropriedadeRural controladorPropriedade,
            ControladorDeGerenciarTalhoes controladorTalhoes,
            ControladorDeGerenciarCulturas controladorCulturas,
            ControladorDePlantios controladorPlantios,
            ControladorDeManejosEPrazos controladorManejosEPrazos,
            ControladorDeCustosEFechamento controladorCustosEFechamento,
            ControladorDeIndicadoresEDashboard controladorIndicadoresEDashboard,
            Runnable acaoSair) {

        this.produtor = produtor;
        this.acaoSair = acaoSair;

        controladorPropriedade.definirProdutorLogado(produtor);
        controladorTalhoes.definirProdutorLogado(produtor);
        controladorPlantios.definirProdutorLogado(produtor);
        controladorManejosEPrazos.definirProdutorLogado(produtor);
        controladorCustosEFechamento.definirProdutorLogado(produtor);
        controladorIndicadoresEDashboard.definirProdutorLogado(produtor);

        this.viewDashboard = new DashboardGerencialInterface(controladorIndicadoresEDashboard);
        this.viewPropriedade = new CadastroPropriedadeInterface(controladorPropriedade);
        this.viewTalhoes = new GerenciarTalhoesInterface(controladorTalhoes);
        this.viewCulturas = new GerenciarCulturasInterface(controladorCulturas);
        this.viewPlantios = new PlantiosInterface(controladorPlantios);
        this.viewQuadroAvisos = new QuadroAvisosInterface(controladorManejosEPrazos);
        this.viewManejosEChuvas = new ManejosEChuvasInterface(controladorManejosEPrazos);
        this.viewCustosEFechamento = new CustosEFechamentoInterface(controladorCustosEFechamento);
        this.viewIndicadores = new IndicadoresSafraInterface(controladorIndicadoresEDashboard);

        inicializarLayout();
    }

    private void inicializarLayout() {
        this.setTop(criarBarraSuperior());
        this.setLeft(criarBarraLateral());

        scrollConteudo = new ScrollPane();
        scrollConteudo.setFitToWidth(true);
        scrollConteudo.setStyle("-fx-background: " + EstiloAgroGestao.COR_FUNDO_AREA
                + "; -fx-background-color: " + EstiloAgroGestao.COR_FUNDO_AREA + ";");

        this.setCenter(scrollConteudo);

        // Tela inicial: Dashboard Gerencial (CU15)
        exibirDashboard();
    }

    private HBox criarBarraSuperior() {
        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12, 28, 12, 28));
        header.setPrefHeight(58);
        header.setStyle("-fx-background-color: " + EstiloAgroGestao.COR_HEADER + ";");

        SVGPath folhaHeader = new SVGPath();
        folhaHeader.setContent("M17,8C8,10 5.9,16.17 3.82,21.34L5.71,22L6.66,19.7C7.14,19.87 7.64,20 8,20C19,20 22,3 22,3C21,5 14,5.25 9,6.25C4,7.25 2,11.5 2,13.5C2,15.5 3.75,17.25 3.75,17.25C7,8 17,8 17,8Z");
        folhaHeader.setFill(Color.web("#C5DEC0"));
        folhaHeader.setScaleX(1.1);
        folhaHeader.setScaleY(1.1);

        Label lblLogo = new Label("AGROGESTÃO");
        lblLogo.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 20px; -fx-font-weight: bold;");

        Region espacador = new Region();
        HBox.setHgrow(espacador, Priority.ALWAYS);

        Label lblUsuario = new Label("Olá, " + (produtor != null ? produtor.getNomeCompleto() : "Produtor"));
        lblUsuario.setStyle("-fx-text-fill: #DCE8DC; -fx-font-size: 13.5px; -fx-font-weight: bold;");

        Button btnSair = new Button("Sair");
        btnSair.setPrefHeight(34);
        btnSair.setStyle("-fx-background-color: #2B5E42; -fx-text-fill: #FFFFFF; "
                + "-fx-background-radius: 6; -fx-font-size: 12.5px; -fx-font-weight: bold; "
                + "-fx-padding: 0 16 0 16; -fx-cursor: hand;");
        btnSair.setOnAction(e -> {
            if (acaoSair != null) {
                acaoSair.run();
            }
        });

        header.getChildren().addAll(folhaHeader, lblLogo, espacador, lblUsuario, btnSair);
        return header;
    }

    private VBox criarBarraLateral() {
        VBox sidebar = new VBox(6);
        sidebar.setPrefWidth(235);
        sidebar.setMinWidth(235);
        sidebar.setPadding(new Insets(18, 12, 18, 12));
        sidebar.setStyle("-fx-background-color: " + EstiloAgroGestao.COR_FUNDO_CLARO
                + "; -fx-border-color: #D6E1D7; -fx-border-width: 0 1 0 0;");

        Label lblMenu = new Label("MÓDULOS DA PROPRIEDADE");
        lblMenu.setStyle("-fx-text-fill: " + EstiloAgroGestao.COR_TEXTO_SECUNDARIO
                + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 0 0 6 8;");

        btnNavDashboard = criarBotaoNavegacao("Dashboard Gerencial");
        btnNavPropriedade = criarBotaoNavegacao("Propriedade Rural");
        btnNavTalhoes = criarBotaoNavegacao("Talhões");
        btnNavCulturas = criarBotaoNavegacao("Culturas Agrícolas");
        btnNavPlantios = criarBotaoNavegacao("Plantios");
        btnNavQuadroAvisos = criarBotaoNavegacao("Quadro de Avisos");
        btnNavManejosEChuvas = criarBotaoNavegacao("Manejos e Chuvas");
        btnNavCustosEFechamento = criarBotaoNavegacao("Custos e Fechamento");
        btnNavIndicadores = criarBotaoNavegacao("Indicadores da Safra");

        btnNavDashboard.setOnAction(e -> exibirDashboard());
        btnNavPropriedade.setOnAction(e -> exibirPropriedadeRural());
        btnNavTalhoes.setOnAction(e -> exibirTalhoes());
        btnNavCulturas.setOnAction(e -> exibirCulturas());
        btnNavPlantios.setOnAction(e -> exibirPlantios());
        btnNavQuadroAvisos.setOnAction(e -> exibirQuadroAvisos());
        btnNavManejosEChuvas.setOnAction(e -> exibirManejosEChuvas());
        btnNavCustosEFechamento.setOnAction(e -> exibirCustosEFechamento());
        btnNavIndicadores.setOnAction(e -> exibirIndicadores());

        sidebar.getChildren().addAll(
                lblMenu,
                btnNavDashboard,
                btnNavPropriedade,
                btnNavTalhoes,
                btnNavCulturas,
                btnNavPlantios,
                btnNavQuadroAvisos,
                btnNavManejosEChuvas,
                btnNavCustosEFechamento,
                btnNavIndicadores
        );
        return sidebar;
    }

    private Button criarBotaoNavegacao(String texto) {
        Button btn = new Button(texto);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPrefHeight(40);
        btn.setAlignment(Pos.CENTER_LEFT);
        return btn;
    }

    private void exibirDashboard() {
        viewDashboard.atualizar();
        definirConteudoCentral(viewDashboard);
        atualizarEstiloBotoes(btnNavDashboard);
    }

    private void exibirPropriedadeRural() {
        viewPropriedade.atualizar();
        definirConteudoCentral(viewPropriedade);
        atualizarEstiloBotoes(btnNavPropriedade);
    }

    private void exibirTalhoes() {
        viewTalhoes.atualizar();
        definirConteudoCentral(viewTalhoes);
        atualizarEstiloBotoes(btnNavTalhoes);
    }

    private void exibirCulturas() {
        viewCulturas.acessarCulturas();
        definirConteudoCentral(viewCulturas);
        atualizarEstiloBotoes(btnNavCulturas);
    }

    private void exibirPlantios() {
        viewPlantios.atualizar();
        definirConteudoCentral(viewPlantios);
        atualizarEstiloBotoes(btnNavPlantios);
    }

    private void exibirQuadroAvisos() {
        viewQuadroAvisos.atualizar();
        definirConteudoCentral(viewQuadroAvisos);
        atualizarEstiloBotoes(btnNavQuadroAvisos);
    }

    private void exibirManejosEChuvas() {
        viewManejosEChuvas.atualizar();
        definirConteudoCentral(viewManejosEChuvas);
        atualizarEstiloBotoes(btnNavManejosEChuvas);
    }

    private void exibirCustosEFechamento() {
        viewCustosEFechamento.atualizar();
        definirConteudoCentral(viewCustosEFechamento);
        atualizarEstiloBotoes(btnNavCustosEFechamento);
    }

    private void exibirIndicadores() {
        viewIndicadores.atualizar();
        definirConteudoCentral(viewIndicadores);
        atualizarEstiloBotoes(btnNavIndicadores);
    }

    private void definirConteudoCentral(Node conteudo) {
        VBox wrapper = new VBox(conteudo);
        wrapper.setPadding(new Insets(24));
        wrapper.setStyle("-fx-background-color: " + EstiloAgroGestao.COR_FUNDO_AREA + ";");
        scrollConteudo.setContent(wrapper);
    }

    private void atualizarEstiloBotoes(Button ativo) {
        String estiloAtivo = "-fx-background-color: " + EstiloAgroGestao.COR_PRIMARIA + "; -fx-text-fill: #FFFFFF; "
                + "-fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; "
                + "-fx-padding: 0 14 0 14; -fx-cursor: hand;";
        String estiloInativo = "-fx-background-color: transparent; -fx-text-fill: " + EstiloAgroGestao.COR_TITULO + "; "
                + "-fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; "
                + "-fx-padding: 0 14 0 14; -fx-cursor: hand;";

        Button[] botoes = {
                btnNavDashboard, btnNavPropriedade, btnNavTalhoes, btnNavCulturas,
                btnNavPlantios, btnNavQuadroAvisos, btnNavManejosEChuvas,
                btnNavCustosEFechamento, btnNavIndicadores
        };
        for (Button btn : botoes) {
            btn.setStyle(btn == ativo ? estiloAtivo : estiloInativo);
        }
    }
}
