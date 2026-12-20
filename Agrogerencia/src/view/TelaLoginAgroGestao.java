package view;

import controller.ControladorDeAutenticarProdutorRural;
import controller.ControladorDeCadastrarProdutorRural;
import controller.ControladorDeCadastrarPropriedadeRural;
import controller.ControladorDeCustosEFechamento;
import controller.ControladorDeGerenciarCulturas;
import controller.ControladorDeGerenciarTalhoes;
import controller.ControladorDeIndicadoresEDashboard;
import controller.ControladorDeManejosEPrazos;
import controller.ControladorDePlantios;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;
import model.AceiteTermo;
import model.CodificadorSenha;
import model.MotorDePrazos;
import model.ProdutorRural;
import repository.RepositorioAceiteTermo;
import repository.RepositorioCulturaAgricola;
import repository.RepositorioDespesaPlantio;
import repository.RepositorioManejoAgricola;
import repository.RepositorioPlantio;
import repository.RepositorioPrecipitacao;
import repository.RepositorioProdutorRural;
import repository.RepositorioPropriedadeRural;
import repository.RepositorioTalhao;

import java.io.File;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Aplicação JavaFX principal da Sprint 1 do sistema AGROGESTÃO.
 *
 * Integra a arquitetura MVC e os padrões GRASP definidos nos diagramas da Sprint 1:
 * - View: {@link SolicitacaoInterface}, {@link CadastroInterface} e {@link TermoConsentimentoModal}
 * - Controller: {@link ControladorDeAutenticarProdutorRural} e {@link ControladorDeCadastrarProdutorRural}
 * - Model: {@link ProdutorRural}, {@link AceiteTermo} e {@link CodificadorSenha}
 * - Repository: {@link RepositorioProdutorRural} e {@link RepositorioAceiteTermo}
 *
 * Referência visual: {@code images/Tela_Login.png} e {@code images/Logotipo_AgroGestao.pdf}.
 */
public class TelaLoginAgroGestao extends Application {

    private RepositorioProdutorRural repositorioProdutorRural;
    private RepositorioAceiteTermo repositorioAceiteTermo;
    private RepositorioPropriedadeRural repositorioPropriedadeRural;
    private RepositorioTalhao repositorioTalhao;
    private RepositorioCulturaAgricola repositorioCulturaAgricola;
    private RepositorioPlantio repositorioPlantio;
    private RepositorioManejoAgricola repositorioManejoAgricola;
    private RepositorioPrecipitacao repositorioPrecipitacao;
    private RepositorioDespesaPlantio repositorioDespesaPlantio;
    private CodificadorSenha codificadorSenha;
    private MotorDePrazos motorDePrazos;

    private ControladorDeCadastrarProdutorRural controladorCadastro;
    private ControladorDeAutenticarProdutorRural controladorAutenticacao;
    private ControladorDeCadastrarPropriedadeRural controladorCadastroPropriedade;
    private ControladorDeGerenciarTalhoes controladorGerenciarTalhoes;
    private ControladorDeGerenciarCulturas controladorGerenciarCulturas;
    private ControladorDePlantios controladorPlantios;
    private ControladorDeManejosEPrazos controladorManejosEPrazos;
    private ControladorDeCustosEFechamento controladorCustosEFechamento;
    private ControladorDeIndicadoresEDashboard controladorIndicadoresEDashboard;

    private SolicitacaoInterface solicitacaoInterface;
    private CadastroInterface cadastroInterface;
    private StackPane containerDireitoCard;
    private Stage primaryStage;
    private Scene cenaLogin;

    // Controla se o produtor já confirmou o Termo no primeiro acesso após login (RF1.7)
    private final Set<String> primeiroAcessoConfirmadoNaSessao = new HashSet<>();

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        // Inicialização das camadas Model, Repository e Controller (MVC + GRASP)
        this.codificadorSenha = new CodificadorSenha();
        this.repositorioProdutorRural = new RepositorioProdutorRural();
        this.repositorioAceiteTermo = new RepositorioAceiteTermo(repositorioProdutorRural);
        this.repositorioPropriedadeRural = new RepositorioPropriedadeRural();
        this.repositorioTalhao = new RepositorioTalhao(repositorioPropriedadeRural);
        this.repositorioCulturaAgricola = new RepositorioCulturaAgricola();
        this.repositorioPlantio = new RepositorioPlantio();
        this.repositorioManejoAgricola = new RepositorioManejoAgricola();
        this.repositorioPrecipitacao = new RepositorioPrecipitacao();
        this.repositorioDespesaPlantio = new RepositorioDespesaPlantio();
        this.motorDePrazos = new MotorDePrazos();

        this.controladorCadastro = new ControladorDeCadastrarProdutorRural(
                repositorioProdutorRural,
                repositorioAceiteTermo,
                codificadorSenha
        );
        this.controladorAutenticacao = new ControladorDeAutenticarProdutorRural(
                repositorioProdutorRural,
                codificadorSenha
        );
        this.controladorCadastroPropriedade = new ControladorDeCadastrarPropriedadeRural(
                repositorioPropriedadeRural
        );
        this.controladorGerenciarTalhoes = new ControladorDeGerenciarTalhoes(
                repositorioPropriedadeRural,
                repositorioTalhao
        );
        this.controladorGerenciarCulturas = new ControladorDeGerenciarCulturas(
                repositorioCulturaAgricola
        );
        this.controladorPlantios = new ControladorDePlantios(
                repositorioPropriedadeRural,
                repositorioTalhao,
                repositorioCulturaAgricola,
                repositorioPlantio
        );
        this.controladorManejosEPrazos = new ControladorDeManejosEPrazos(
                repositorioPropriedadeRural,
                repositorioPlantio,
                repositorioManejoAgricola,
                repositorioPrecipitacao,
                motorDePrazos
        );
        this.controladorCustosEFechamento = new ControladorDeCustosEFechamento(
                repositorioPropriedadeRural,
                repositorioTalhao,
                repositorioPlantio,
                repositorioManejoAgricola,
                repositorioDespesaPlantio
        );
        this.controladorIndicadoresEDashboard = new ControladorDeIndicadoresEDashboard(
                repositorioPropriedadeRural,
                repositorioPlantio,
                repositorioDespesaPlantio,
                repositorioPrecipitacao,
                motorDePrazos
        );

        // Inicialização das Views do Diagrama de Classes (SolicitacaoInterface e CadastroInterface)
        this.solicitacaoInterface = new SolicitacaoInterface(
                controladorAutenticacao,
                this::mostrarVisaoCadastro,
                this::tratarSucessoAutenticacao
        );

        this.cadastroInterface = new CadastroInterface(
                controladorCadastro,
                this::mostrarVisaoLogin,
                (emailCadastrado, msgSucesso) -> {
                    mostrarVisaoLogin();
                    solicitacaoInterface.preencherEmailComMensagem(emailCadastrado, msgSucesso);
                }
        );

        BorderPane layoutPrincipal = new BorderPane();

        // 1. Barra Superior (Header) idêntica à imagem Tela_Login.png
        HBox barraSuperior = criarBarraSuperior();
        layoutPrincipal.setTop(barraSuperior);

        // 2. Área Central com fundo de campo agrícola ao pôr do sol + Card Central dividido
        StackPane areaCentral = criarAreaCentralComCard();
        layoutPrincipal.setCenter(areaCentral);

        Scene scene = new Scene(layoutPrincipal, 1180, 740);
        this.cenaLogin = scene;
        stage.setTitle("AGROGESTÃO - Planejamento • Controle • Resultados");
        stage.setMinWidth(940);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Cria a barra superior verde escura com o logotipo "AGROGESTÃO" à esquerda
     * e o slogan "Mais controle para o seu campo." à direita.
     */
    private HBox criarBarraSuperior() {
        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(14, 42, 14, 42));
        header.setPrefHeight(58);
        header.setStyle("-fx-background-color: #1D4430;");

        // Ícone de folha estilizada da barra superior
        SVGPath folhaHeader = new SVGPath();
        folhaHeader.setContent("M17,8C8,10 5.9,16.17 3.82,21.34L5.71,22L6.66,19.7C7.14,19.87 7.64,20 8,20C19,20 22,3 22,3C21,5 14,5.25 9,6.25C4,7.25 2,11.5 2,13.5C2,15.5 3.75,17.25 3.75,17.25C7,8 17,8 17,8Z");
        folhaHeader.setFill(Color.web("#C5DEC0"));
        folhaHeader.setScaleX(1.15);
        folhaHeader.setScaleY(1.15);

        Label lblLogoHeader = new Label("AGROGESTÃO");
        lblLogoHeader.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 21px; -fx-font-weight: bold; -fx-letter-spacing: 0.8px;");

        Region espacador = new Region();
        HBox.setHgrow(espacador, Priority.ALWAYS);

        Label lblSloganDireita = new Label("Mais controle para o seu campo.");
        lblSloganDireita.setStyle("-fx-text-fill: #DCE8DC; -fx-font-size: 14px;");

        header.getChildren().addAll(folhaHeader, lblLogoHeader, espacador, lblSloganDireita);
        return header;
    }

    /**
     * Cria o StackPane central contendo a imagem de fundo da lavoura e o Card Central de 2 colunas.
     */
    private StackPane criarAreaCentralComCard() {
        StackPane stackCentral = new StackPane();

        // Camada de fundo: carrega images/Tela_Login.png com leve desfoque para preservar o cenário
        // do campo agrícola ao pôr do sol em qualquer resolução, ou usa gradiente paisagístico caso ausente
        Node backgroundNode = criarBackgroundCampoAgricola(stackCentral);

        // Card Central (Painel Esquerdo de Branding + Painel Direito de Login/Cadastro/Termo)
        HBox cardCentral = new HBox(0);
        cardCentral.setMaxWidth(880);
        cardCentral.setMaxHeight(550);
        cardCentral.setPrefWidth(880);
        cardCentral.setPrefHeight(550);
        cardCentral.setAlignment(Pos.CENTER);

        // Sombra e bordas arredondadas no Card Central
        DropShadow sombraCard = new DropShadow();
        sombraCard.setRadius(32);
        sombraCard.setOffsetY(10);
        sombraCard.setColor(Color.rgb(0, 0, 0, 0.35));
        cardCentral.setEffect(sombraCard);

        // Coluna da Esquerda (Identidade Visual AGROGESTÃO + Benefícios + Ilustração das Colinas)
        VBox colunaEsquerda = criarColunaEsquerdaBranding();
        colunaEsquerda.setPrefWidth(395);
        colunaEsquerda.setMinWidth(395);
        colunaEsquerda.setMaxWidth(395);

        // Coluna da Direita (Container dinâmico para SolicitacaoInterface, CadastroInterface e Sessão)
        containerDireitoCard = new StackPane();
        containerDireitoCard.setPrefWidth(485);
        containerDireitoCard.setMinWidth(485);
        containerDireitoCard.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 0 16 16 0;");
        HBox.setHgrow(containerDireitoCard, Priority.ALWAYS);

        containerDireitoCard.getChildren().add(solicitacaoInterface);

        cardCentral.getChildren().addAll(colunaEsquerda, containerDireitoCard);

        stackCentral.getChildren().addAll(backgroundNode, cardCentral);
        return stackCentral;
    }

    /**
     * Constrói o painel esquerdo do Card Central reproduzindo fielmente {@code images/Tela_Login.png}.
     */
    private VBox criarColunaEsquerdaBranding() {
        VBox painelEsquerdo = new VBox();
        painelEsquerdo.setStyle("-fx-background-color: #EEF3ED; -fx-background-radius: 16 0 0 16;");
        painelEsquerdo.setAlignment(Pos.TOP_LEFT);

        // Conteúdo superior (Logo + Texto + 4 itens)
        VBox conteudoSuperior = new VBox(20);
        conteudoSuperior.setPadding(new Insets(42, 34, 16, 38));

        // Logotipo AGROGESTÃO com ícone de folha dupla
        HBox boxLogo = new HBox(12);
        boxLogo.setAlignment(Pos.CENTER_LEFT);

        SVGPath iconeFolhaLogo = new SVGPath();
        iconeFolhaLogo.setContent("M17,8C8,10 5.9,16.17 3.82,21.34L5.71,22L6.66,19.7C7.14,19.87 7.64,20 8,20C19,20 22,3 22,3C21,5 14,5.25 9,6.25C4,7.25 2,11.5 2,13.5C2,15.5 3.75,17.25 3.75,17.25C7,8 17,8 17,8Z");
        iconeFolhaLogo.setFill(Color.web("#3D7A36"));
        iconeFolhaLogo.setScaleX(1.8);
        iconeFolhaLogo.setScaleY(1.8);

        HBox textoLogo = new HBox(0);
        textoLogo.setAlignment(Pos.CENTER_LEFT);
        Label lblAgro = new Label("AGRO");
        lblAgro.setStyle("-fx-text-fill: #15442D; -fx-font-size: 29px; -fx-font-weight: bold;");
        Label lblGestao = new Label("GESTÃO");
        lblGestao.setStyle("-fx-text-fill: #54883B; -fx-font-size: 29px; -fx-font-weight: normal;");
        textoLogo.getChildren().addAll(lblAgro, lblGestao);

        boxLogo.getChildren().addAll(iconeFolhaLogo, textoLogo);

        // Descrição abaixo do logo
        Label lblDescricao = new Label("Gestão completa para o seu\nplantio, do campo ao resultado.");
        lblDescricao.setStyle("-fx-text-fill: #3A5847; -fx-font-size: 14.5px; -fx-line-spacing: 2px;");

        // Lista de 4 recursos com ícones vetoriais
        VBox listaRecursos = new VBox(16);
        VBox.setMargin(listaRecursos, new Insets(8, 0, 0, 0));

        listaRecursos.getChildren().addAll(
                criarItemRecurso(
                        "M17,8C8,10 5.9,16.17 3.82,21.34L5.71,22L6.66,19.7C7.14,19.87 7.64,20 8,20C19,20 22,3 22,3C21,5 14,5.25 9,6.25C4,7.25 2,11.5 2,13.5C2,15.5 3.75,17.25 3.75,17.25C7,8 17,8 17,8Z",
                        "Controle de plantio"
                ),
                criarItemRecurso(
                        "M5 9.2h3V19H5zM10.6 5h2.8v14h-2.8zm5.6 8H19v6h-2.8z",
                        "Gestão de custos e faturamento"
                ),
                criarItemRecurso(
                        "M21 16.5c0 .38-.21.71-.53.88l-7.9 4.44c-.16.12-.36.18-.57.18-.21 0-.41-.06-.57-.18l-7.9-4.44A.991.991 0 0 1 3 16.5v-9c0-.38.21-.71.53-.88l7.9-4.44c.16-.12.36-.18.57-.18.21 0 .41.06.57.18l7.9 4.44c.32.17.53.5.53.88v9zM12 4.15L6.04 7.5 12 10.85l5.96-3.35L12 4.15zM5 15.91l6 3.38v-6.71L5 9.21v6.7zm14 0v-6.7l-6 3.37v6.71l6-3.38z",
                        "Controle de estoque"
                ),
                criarItemRecurso(
                        "M16 6l2.29 2.29-4.88 4.88-4-4L2 16.59 3.41 18l6-6 4 4 6.3-6.29L22 12V6z",
                        "Relatórios e lucratividade"
                )
        );

        conteudoSuperior.getChildren().addAll(boxLogo, lblDescricao, listaRecursos);

        Region espacadorVertical = new Region();
        VBox.setVgrow(espacadorVertical, Priority.ALWAYS);

        // Ilustração inferior das colinas agrícolas e árvores (fiel ao rodapé esquerdo de Tela_Login.png)
        Canvas canvasColinas = desenharIlustracaoColinas(395, 130);
        Rectangle clipColinas = new Rectangle(395, 130);
        clipColinas.setArcWidth(32);
        clipColinas.setArcHeight(32);

        StackPane containerIlustracao = new StackPane(canvasColinas);
        containerIlustracao.setAlignment(Pos.BOTTOM_CENTER);

        painelEsquerdo.getChildren().addAll(conteudoSuperior, espacadorVertical, containerIlustracao);
        return painelEsquerdo;
    }

    private HBox criarItemRecurso(String svgPathContent, String texto) {
        HBox item = new HBox(14);
        item.setAlignment(Pos.CENTER_LEFT);

        StackPane iconeBox = new StackPane();
        iconeBox.setPrefSize(26, 26);
        SVGPath svg = new SVGPath();
        svg.setContent(svgPathContent);
        svg.setFill(Color.web("#215738"));
        svg.setScaleX(0.95);
        svg.setScaleY(0.95);
        iconeBox.getChildren().add(svg);

        Label lbl = new Label(texto);
        lbl.setStyle("-fx-text-fill: #345242; -fx-font-size: 14px; -fx-font-weight: 500;");

        item.getChildren().addAll(iconeBox, lbl);
        return item;
    }

    /**
     * Desenha no Canvas as colinas rurais verdes com divisões de talhões e duas árvores no horizonte,
     * reproduzindo a arte vetorial presente no canto inferior esquerdo de {@code images/Tela_Login.png}.
     */
    private Canvas desenharIlustracaoColinas(double largura, double altura) {
        Canvas canvas = new Canvas(largura, altura);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Colina de fundo (direita clara)
        gc.setFill(Color.web("#B7CCB2"));
        gc.beginPath();
        gc.moveTo(largura * 0.42, altura * 0.55);
        gc.quadraticCurveTo(largura * 0.72, altura * 0.15, largura, altura * 0.40);
        gc.lineTo(largura, altura);
        gc.lineTo(largura * 0.42, altura);
        gc.closePath();
        gc.fill();

        // Árvore menor no horizonte
        gc.setFill(Color.web("#588157"));
        gc.fillOval(largura * 0.80, altura * 0.22, 12, 16);
        gc.setStroke(Color.web("#3A5A40"));
        gc.setLineWidth(2);
        gc.strokeLine(largura * 0.80 + 6, altura * 0.35, largura * 0.80 + 6, altura * 0.43);

        // Árvore maior no horizonte
        gc.setFill(Color.web("#3B6E4C"));
        gc.fillOval(largura * 0.86, altura * 0.08, 18, 22);
        gc.fillOval(largura * 0.85, altura * 0.15, 20, 18);
        gc.setStroke(Color.web("#264631"));
        gc.setLineWidth(2.5);
        gc.strokeLine(largura * 0.86 + 9, altura * 0.28, largura * 0.86 + 9, altura * 0.41);

        // Colina intermediária esquerda (verde médio-claro)
        gc.setFill(Color.web("#8FB18B"));
        gc.beginPath();
        gc.moveTo(0, altura * 0.22);
        gc.quadraticCurveTo(largura * 0.36, altura * 0.20, largura * 0.75, altura * 0.52);
        gc.lineTo(largura, altura * 0.48);
        gc.lineTo(largura, altura);
        gc.lineTo(0, altura);
        gc.closePath();
        gc.fill();

        // Colina frontal principal (verde médio)
        gc.setFill(Color.web("#6B976B"));
        gc.beginPath();
        gc.moveTo(0, altura * 0.45);
        gc.quadraticCurveTo(largura * 0.48, altura * 0.35, largura, altura * 0.48);
        gc.lineTo(largura, altura);
        gc.lineTo(0, altura);
        gc.closePath();
        gc.fill();

        // Colina inferior direita (verde escuro profundo)
        gc.setFill(Color.web("#487552"));
        gc.beginPath();
        gc.moveTo(largura * 0.18, altura);
        gc.quadraticCurveTo(largura * 0.55, altura * 0.50, largura, altura * 0.56);
        gc.lineTo(largura, altura);
        gc.closePath();
        gc.fill();

        // Linhas curvas claras representando os talhões da lavoura
        gc.setStroke(Color.web("#DCE7DA"));
        gc.setLineWidth(2.2);
        gc.beginPath();
        gc.moveTo(0, altura * 0.45);
        gc.quadraticCurveTo(largura * 0.48, altura * 0.35, largura, altura * 0.48);
        gc.stroke();

        gc.beginPath();
        gc.moveTo(largura * 0.14, altura);
        gc.quadraticCurveTo(largura * 0.42, altura * 0.52, largura * 0.78, altura * 0.44);
        gc.stroke();

        gc.beginPath();
        gc.moveTo(largura * 0.32, altura);
        gc.quadraticCurveTo(largura * 0.62, altura * 0.58, largura, altura * 0.56);
        gc.stroke();

        return canvas;
    }

    /**
     * Carrega a imagem {@code images/Tela_Login.png} aplicando um desfoque artístico para compor
     * o plano de fundo da janela com a lavoura e o pôr do sol.
     */
    private Node criarBackgroundCampoAgricola(StackPane parent) {
        File arquivoImagem = localizarArquivoImagem("Tela_Login.png");
        if (arquivoImagem != null && arquivoImagem.exists()) {
            try {
                Image img = new Image(arquivoImagem.toURI().toString(), true);
                ImageView imageView = new ImageView(img);
                imageView.setPreserveRatio(false);
                imageView.fitWidthProperty().bind(parent.widthProperty());
                imageView.fitHeightProperty().bind(parent.heightProperty());
                imageView.setEffect(new GaussianBlur(22));

                Rectangle overlay = new Rectangle();
                overlay.widthProperty().bind(parent.widthProperty());
                overlay.heightProperty().bind(parent.heightProperty());
                overlay.setFill(Color.rgb(18, 42, 26, 0.18));

                return new StackPane(imageView, overlay);
            } catch (Exception ignored) {
                // Usa o gradiente fallback abaixo
            }
        }

        Region fallbackBg = new Region();
        LinearGradient gradiente = new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#9BB5AE")),
                new Stop(0.45, Color.web("#D8C39A")),
                new Stop(0.75, Color.web("#4D7738")),
                new Stop(1.0, Color.web("#1E4624"))
        );
        fallbackBg.setBackground(new javafx.scene.layout.Background(
                new javafx.scene.layout.BackgroundFill(gradiente, javafx.scene.layout.CornerRadii.EMPTY, Insets.EMPTY)
        ));
        return fallbackBg;
    }

    private File localizarArquivoImagem(String nomeArquivo) {
        String[] caminhosPossiveis = {
                Paths.get("images", nomeArquivo).toString(),
                Paths.get("Agrogerencia", "images", nomeArquivo).toString(),
                Paths.get("..", "images", nomeArquivo).toString()
        };
        for (String caminho : caminhosPossiveis) {
            File f = new File(caminho);
            if (f.exists()) {
                return f;
            }
        }
        return null;
    }

    private void mostrarVisaoLogin() {
        containerDireitoCard.getChildren().setAll(solicitacaoInterface);
    }

    private void mostrarVisaoCadastro() {
        cadastroInterface.ocultarMensagem();
        containerDireitoCard.getChildren().setAll(cadastroInterface);
    }

    /**
     * Trata o pós-autenticação aplicando rigorosamente os requisitos RF1.7, RF1.8, RF1.9 e RN-10:
     * - No primeiro acesso do produtor, exibe obrigatoriamente o Termo de Consentimento LGPD.
     * - Caso o produtor recuse o termo (RF1.9), o sistema desloga imediatamente o usuário e bloqueia
     *   o acesso a qualquer tela operacional.
     * - Caso o produtor confirme o aceite, registra/mantém o aceite imutável e libera o acesso.
     */
    private void tratarSucessoAutenticacao(ProdutorRural produtor) {
        AceiteTermo ultimoAceite = repositorioAceiteTermo.buscarUltimoAceitePorProdutor(produtor);
        String chaveProdutor = produtor.getEmail().toLowerCase();

        // RF1.7 [RN-10]: Exibir obrigatoriamente, no primeiro acesso do produtor, o Termo de Consentimento e Privacidade
        if (!primeiroAcessoConfirmadoNaSessao.contains(chaveProdutor)) {
            boolean aceitouNoPrimeiroAcesso = TermoConsentimentoModal.exibirModalConsentimento(
                    primaryStage,
                    "Primeiro Acesso — Termo de Consentimento e Privacidade (LGPD)",
                    ultimoAceite
            );

            if (!aceitouNoPrimeiroAcesso) {
                // RF1.9 [RN-10]: "O sistema deve deslogar imediatamente o usuário e bloquear o acesso
                // a qualquer tela operacional caso o termo seja recusado."
                controladorAutenticacao.encerrarSessao();
                mostrarVisaoLogin();
                solicitacaoInterface.exibirMensagem(
                        "Sessão encerrada (RF1.9 / RN-10): Você recusou o Termo de Consentimento LGPD. O acesso às telas operacionais foi bloqueado.",
                        true
                );
                return;
            }

            // Se ainda não havia registro de aceite (ou para registrar a confirmação caso necessário)
            if (ultimoAceite == null) {
                ultimoAceite = new AceiteTermo(
                        LocalDateTime.now(),
                        ControladorDeCadastrarProdutorRural.VERSAO_VIGENTE_TERMO,
                        produtor
                );
                repositorioAceiteTermo.registrarAceiteTermo(ultimoAceite);
            }
            primeiroAcessoConfirmadoNaSessao.add(chaveProdutor);
        }

        // Acesso liberado: apresenta o painel de sessão autenticada da Sprint 1
        VBox painelSessaoAutenticada = criarPainelSessaoAutenticada(produtor, ultimoAceite);
        containerDireitoCard.getChildren().setAll(painelSessaoAutenticada);
    }

    /**
     * Cria o painel exibido após a autenticação e confirmação do Termo de Consentimento LGPD,
     * demonstrando os dados do Produtor Rural e os metadados auditáveis exigidos pela RN-10.
     */
    private VBox criarPainelSessaoAutenticada(ProdutorRural produtor, AceiteTermo aceiteTermo) {
        VBox box = new VBox(14);
        box.setPadding(new Insets(32, 38, 32, 38));
        box.setAlignment(Pos.CENTER_LEFT);
        box.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 0 16 16 0;");

        Label badgeSucesso = new Label("✓ ACESSO AUTENTICADO E CONSENTIMENTO LGPD ATIVO");
        badgeSucesso.setStyle("-fx-text-fill: #067647; -fx-background-color: #ECFDF3; "
                + "-fx-padding: 5 12 5 12; -fx-background-radius: 12; -fx-font-size: 11px; -fx-font-weight: bold;");

        Label lblBoasVindas = new Label("Olá, " + produtor.getNomeCompleto() + "!");
        lblBoasVindas.setStyle("-fx-text-fill: #183D2B; -fx-font-size: 22px; -fx-font-weight: bold;");
        lblBoasVindas.setWrapText(true);

        Label lblDescricao = new Label("Sua autenticação e seu Termo de Consentimento LGPD foram validados com sucesso.");
        lblDescricao.setStyle("-fx-text-fill: #5F7066; -fx-font-size: 13px;");
        lblDescricao.setWrapText(true);

        // Card de informações cadastrais e comprovante LGPD (RN-10)
        VBox cardDados = new VBox(8);
        cardDados.setPadding(new Insets(14));
        cardDados.setStyle("-fx-background-color: #F6FAF6; -fx-border-color: #C7DEC7; "
                + "-fx-border-radius: 8; -fx-background-radius: 8;");

        Label lblTituloDados = new Label("Dados do Produtor Rural e Registro Imutável LGPD (RF1.8 / RN-10)");
        lblTituloDados.setStyle("-fx-text-fill: #1D4430; -fx-font-size: 12.5px; -fx-font-weight: bold;");

        String dataExibicao = aceiteTermo != null ? aceiteTermo.getDataHoraFormatoExibicao() : "N/A";
        String dataPersistencia = aceiteTermo != null ? aceiteTermo.getDataHoraFormatoPersistencia() : "N/A";
        String versaoTermo = aceiteTermo != null ? aceiteTermo.getVersaoTermo() : ControladorDeCadastrarProdutorRural.VERSAO_VIGENTE_TERMO;

        cardDados.getChildren().addAll(
                lblTituloDados,
                criarLinhaDetalhe("E-mail:", produtor.getEmail()),
                criarLinhaDetalhe("CPF / CNPJ:", produtor.getCpfOuCnpj()),
                criarLinhaDetalhe("Telefone / WhatsApp:", produtor.getTelefone()),
                criarLinhaDetalhe("Versão do Termo Aceito:", versaoTermo),
                criarLinhaDetalhe("Data/Hora Aceite (Interface):", dataExibicao),
                criarLinhaDetalhe("Timestamp Domínio (ISO):", dataPersistencia)
        );

        // Botão para acessar o painel principal do sistema (CU03, CU04 e CU05)
        Button btnAcessarSistema = new Button("Acessar o Sistema  →");
        btnAcessarSistema.setMaxWidth(Double.MAX_VALUE);
        btnAcessarSistema.setPrefHeight(42);
        btnAcessarSistema.setStyle("-fx-background-color: #23533B; -fx-text-fill: #FFFFFF; "
                + "-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-cursor: hand;");
        btnAcessarSistema.setOnAction(e -> abrirTelaPrincipal(produtor));

        // Botão para revisar o Termo de Consentimento (permite testar também a recusa RF1.9)
        Button btnRevisarTermo = new Button("📄 Visualizar / Revisar Termo de Consentimento LGPD");
        btnRevisarTermo.setMaxWidth(Double.MAX_VALUE);
        btnRevisarTermo.setPrefHeight(38);
        btnRevisarTermo.setStyle("-fx-background-color: #EEF4EF; -fx-text-fill: #1D4A34; "
                + "-fx-border-color: #B7CEBC; -fx-border-radius: 8; -fx-background-radius: 8; "
                + "-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-cursor: hand;");
        btnRevisarTermo.setOnAction(e -> {
            boolean manteveAceite = TermoConsentimentoModal.exibirModalConsentimento(
                    primaryStage,
                    "Consulta ao Termo de Consentimento e Privacidade (LGPD)",
                    aceiteTermo
            );
            if (!manteveAceite) {
                // RF1.9: Deslogar imediatamente caso o termo seja recusado
                primeiroAcessoConfirmadoNaSessao.remove(produtor.getEmail().toLowerCase());
                controladorAutenticacao.encerrarSessao();
                mostrarVisaoLogin();
                solicitacaoInterface.exibirMensagem(
                        "Sessão encerrada imediatamente (RF1.9): O Termo de Consentimento LGPD foi recusado.",
                        true
                );
            }
        });

        // Botão Sair (Logout)
        Button btnSair = new Button("Sair da Conta (Logout)");
        btnSair.setMaxWidth(Double.MAX_VALUE);
        btnSair.setPrefHeight(42);
        btnSair.setStyle("-fx-background-color: #23533B; -fx-text-fill: #FFFFFF; "
                + "-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-cursor: hand;");
        btnSair.setOnAction(e -> {
            controladorAutenticacao.encerrarSessao();
            mostrarVisaoLogin();
            solicitacaoInterface.exibirMensagem("Sessão encerrada com segurança.", false);
        });

        box.getChildren().addAll(
                badgeSucesso,
                lblBoasVindas,
                lblDescricao,
                cardDados,
                btnAcessarSistema,
                btnRevisarTermo,
                btnSair
        );
        return box;
    }

    private void abrirTelaPrincipal(ProdutorRural produtor) {
        TelaPrincipalAgroGestao telaPrincipal = new TelaPrincipalAgroGestao(
                produtor,
                controladorCadastroPropriedade,
                controladorGerenciarTalhoes,
                controladorGerenciarCulturas,
                controladorPlantios,
                controladorManejosEPrazos,
                controladorCustosEFechamento,
                controladorIndicadoresEDashboard,
                () -> {
                    controladorAutenticacao.encerrarSessao();
                    primaryStage.setScene(cenaLogin);
                    mostrarVisaoLogin();
                    solicitacaoInterface.exibirMensagem("Sessão encerrada com segurança.", false);
                }
        );
        double largura = primaryStage.getWidth() > 0 ? primaryStage.getWidth() : 1180;
        double altura = primaryStage.getHeight() > 0 ? primaryStage.getHeight() : 740;
        primaryStage.setScene(new Scene(telaPrincipal, largura, altura));
    }

    private HBox criarLinhaDetalhe(String rotulo, String valor) {
        HBox linha = new HBox(6);
        linha.setAlignment(Pos.CENTER_LEFT);
        Label lblRotulo = new Label(rotulo);
        lblRotulo.setStyle("-fx-text-fill: #4A5D52; -fx-font-size: 12px; -fx-font-weight: bold;");
        Label lblValor = new Label(valor);
        lblValor.setStyle("-fx-text-fill: #183D2B; -fx-font-size: 12px;");
        linha.getChildren().addAll(lblRotulo, lblValor);
        return linha;
    }

    public static void main(String[] args) {
        launch(args);
    }
}

