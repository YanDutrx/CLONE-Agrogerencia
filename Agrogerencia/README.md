# AGROGESTÃO — Etapa 1 (Sprint 1): Autenticação, Cadastro e Consentimento LGPD

Implementação em **Java 25+** e **JavaFX** da **Primeira Etapa (Sprint 1)** do sistema **AgroGestão**, obedecendo à arquitetura **MVC (Model-View-Controller)**, aos padrões **GRASP** e às especificações do Documento de Requisitos e dos Diagramas da Sprint 1.

---

## 1. Arquitetura MVC e Padrões GRASP Aplicados

### Camada Model (`src/model`)
- [`ProdutorRural`](src/model/ProdutorRural.java)
  - **GRASP Information Expert & High Cohesion**: Encapsula os dados cadastrais do produtor rural (`nomeCompleto`, `cpfOuCnpj`, `telefone`, `email`, `senhaHash`) e implementa o método estático `verificarCpfOuCnpj(String cpfOuCnpj)` com o algoritmo oficial **Módulo 11** para CPF (11 dígitos) e CNPJ (14 posições numéricas/alfanuméricas), rejeitando documentos com todos os dígitos iguais (**RF1.2, RN-11, F-11**).
- [`AceiteTermo`](src/model/AceiteTermo.java)
  - **GRASP Information Expert**: Mantém o registro imutável do consentimento à Política de Privacidade (**RF1.7, RF1.8, RN-10**) com `dataHoraAceite : LocalDateTime`, `versaoTermo : String` e associação ao `ProdutorRural`, provendo formatação para persistência de domínio (`AAAA-MM-DDTHH:mm:ss`) e para exibição na interface (`DD/MM/AAAA HH:mm:ss`).
- [`CodificadorSenha`](src/model/CodificadorSenha.java)
  - **GRASP Pure Fabrication, High Cohesion & Low Coupling**: Isola a derivação criptográfica segura (`PBKDF2WithHmacSHA256` com Salt aleatório) nos métodos `gerarHash(String senha)` e `verificarSenha(String senha, String senhaHash)` (**RF1.6, RNF1.2**).

### Camada Repository (`src/repository`)
- [`RepositorioProdutorRural`](src/repository/RepositorioProdutorRural.java)
  - **GRASP Pure Fabrication**: Responsável pela persistência de `ProdutorRural`, consulta por e-mail (`buscarProdutorRuralEmail`) e verificação de unicidade (`verificarDuplicidade(email, cpfOuCnpj)` — **RF1.3**), com suporte a transação atômica e *rollback* (**RNF2.1**).
- [`RepositorioAceiteTermo`](src/repository/RepositorioAceiteTermo.java)
  - **GRASP Pure Fabrication**: Responsável pela gravação imutável dos registros de `AceiteTermo` (`registrarAceiteTermo`) com suporte a transação atômica e *rollback*.

### Camada Controller (`src/controller`)
- [`ControladorDeCadastrarProdutorRural`](src/controller/ControladorDeCadastrarProdutorRural.java)
  - **GRASP Controller & Creator**: Coordena o **Caso de Uso 01 (Cadastrar Produtor Rural)** conforme o **Diagrama de Comunicação 01**:
    1. Garante a validação dos dados obrigatórios e do consentimento LGPD antes da persistência;
    2. `1.2.1`: Chama `validarDadosCadastro(cpfOuCnpj, email)` que aciona `ProdutorRural.verificarCpfOuCnpj(cpfOuCnpj)` (`1.2.1.1`) e `RepositorioProdutorRural.verificarDuplicidade(email, cpfOuCnpj)` (`1.2.1.2`);
    3. `1.2.2`: Gera o hash da senha via `CodificadorSenha.gerarHash(senha)`;
    4. `1.2.3`: Instancia `ProdutorRural` (*GRASP Creator*);
    5. `1.2.4`: Instancia `AceiteTermo` com a data/hora do servidor e versão vigente (*GRASP Creator*);
    6. `1.2.5` e `1.2.6`: Registra `ProdutorRural` e `AceiteTermo` em uma **única transação atômica** com *rollback* integral em caso de falha.
- [`ControladorDeAutenticarProdutorRural`](src/controller/ControladorDeAutenticarProdutorRural.java)
  - **GRASP Controller**: Coordena o **Caso de Uso 02 (Autenticar Produtor Rural)** conforme o **Diagrama de Comunicação 02**:
    1. `1.1.1`: Busca o produtor via `RepositorioProdutorRural.buscarProdutorRuralEmail(email)`, retornando `"E-mail não cadastrado"` caso não exista;
    2. `1.1.2`: Valida a senha via `CodificadorSenha.verificarSenha(senha, produtorRural.getSenhaHash())`, retornando `"Senha Inválida"` caso não corresponda, ou `null` liberando o acesso.

### Camada View em JavaFX (`src/view`)
- [`SolicitacaoInterface`](src/view/SolicitacaoInterface.java): Fronteira de Login que implementa `solicitarAcesso(email, senha)` seguindo a identidade visual de `images/Tela_Login.png`.
- [`CadastroInterface`](src/view/CadastroInterface.java): Fronteira de Cadastro e Aceite de Termo que implementa `solicitarCadastro(...)` e `validarFormatoDados(...)`.
- [`TermoConsentimentoModal`](src/view/TermoConsentimentoModal.java): Modal de leitura e aceite/recusa do Termo de Consentimento e Privacidade LGPD (**RF1.7, RF1.8, RF1.9, RN-10**), bloqueando o acesso e encerrando imediatamente a sessão caso o termo seja recusado.
- [`TelaLoginAgroGestao`](src/view/TelaLoginAgroGestao.java): Janela principal em JavaFX inspirada em `images/Tela_Login.png` e `images/Logotipo_AgroGestao.pdf`.

---

## Etapa 2 — CU03, CU04 e CU05 (Propriedade Rural, Talhões e Culturas Agrícolas)

### Camada Model (`src/model`)
- [`UnidadeMedidaArea`](src/model/UnidadeMedidaArea.java): Enumeração das unidades agrárias (`ha` e `alq`) para conversão oficial (`1 alq = 2,42 ha` — **F-01 / RF2.2**).
- [`ConversorDecimal`](src/model/ConversorDecimal.java) (**GRASP Pure Fabrication**): Conversão e formatação decimal exata com `BigDecimal` e arredondamento `HALF_UP` (**RN-08 / RNF2.2**).
- [`PropriedadeRural`](src/model/PropriedadeRural.java) (**GRASP Information Expert & Creator**): Representa a propriedade rural, realiza a conversão de área, calcula área ocupada/remanescente (**F-02**), valida capacidade territorial (**RN-01**) e gera códigos sequenciais `TAL-XX` (**RN-12**).
- [`EstadoTalhao`](src/model/EstadoTalhao.java): Estados operacionais do talhão (`DISPONIVEL`, `PLANTIO_ATIVO`, `EM_DESCANSO`, `INATIVO` — **RN-13 / RF2.8**).
- [`Talhao`](src/model/Talhao.java) (**GRASP Information Expert**): Encapsula dados do talhão, valida transições permitidas (`DISPONÍVEL ⇄ EM DESCANSO`), desativação lógica e bloqueio de exclusão física quando houver histórico (**RF2.8 / RN-09**).
- [`CulturaAgricola`](src/model/CulturaAgricola.java) (**GRASP Information Expert**): Modela os parâmetros agronômicos da cultura com validação de dias entre `1` e `9999` (**RF3.4**) e suporte ao padrão *Item Specification* (`copiarEspecificacao()` — **RF3.3**).

### Camada Repository (`src/repository`)
- [`RepositorioPropriedadeRural`](src/repository/RepositorioPropriedadeRural.java) (**GRASP Pure Fabrication**): Persistência em `dados/propriedades_rurais.txt` com verificação de duplicidade e rollback em falha de gravação.
- [`RepositorioTalhao`](src/repository/RepositorioTalhao.java) (**GRASP Pure Fabrication**): Persistência em `dados/talhoes.txt` vinculada às propriedades rurais, com reversão em memória em caso de falha (**RNF2.1**).
- [`RepositorioCulturaAgricola`](src/repository/RepositorioCulturaAgricola.java) (**GRASP Pure Fabrication**): Persistência em `dados/culturas_agricolas.txt` com pré-carregamento das 6 culturas de referência do Apêndice 4.1 (`CUL-01` a `CUL-06` — **RF3.2**) e validação de unicidade Nome + Variedade (**RF3.5**).

### Camada Controller (`src/controller`)
- [`ResultadoOperacao`](src/controller/ResultadoOperacao.java) e [`DadosTalhoes`](src/controller/DadosTalhoes.java): Estruturas de retorno composto para os diagramas de colaboração.
- [`ControladorDeCadastrarPropriedadeRural`](src/controller/ControladorDeCadastrarPropriedadeRural.java) (**GRASP Controller & Creator**): Coordena o **CU03 — Cadastrar Propriedade Rural**.
- [`ControladorDeGerenciarTalhoes`](src/controller/ControladorDeGerenciarTalhoes.java) (**GRASP Controller**): Coordena o **CU04 — Gerenciar Talhões** (consultar, cadastrar, editar, desativar logicamente, tratar exclusão física com histórico e alterar estado operacional).
- [`ControladorDeGerenciarCulturas`](src/controller/ControladorDeGerenciarCulturas.java) (**GRASP Controller & Creator**): Coordena o **CU05 — Gerenciar Culturas Agrícolas** (consultar catálogo, cadastrar nova variedade e editar parâmetros agronômicos).

### Camada View em JavaFX (`src/view`)
- [`EstiloAgroGestao`](src/view/EstiloAgroGestao.java) (**GRASP Pure Fabrication**): Componentes e estilos consistentes com a identidade visual do AGROGESTÃO.
- [`CadastroPropriedadeInterface`](src/view/CadastroPropriedadeInterface.java): Tela do **CU03** (`solicitarCadastroPropriedade(...)`).
- [`GerenciarTalhoesInterface`](src/view/GerenciarTalhoesInterface.java): Tela do **CU04** (`acessarTalhoes()`, `cadastrarTalhoes(...)`, `editarTalhao(...)`, `desativarTalhao(...)`, `excluirTalhao(...)`, `alterarEstadoTalhao(...)`).
- [`GerenciarCulturasInterface`](src/view/GerenciarCulturasInterface.java): Tela do **CU05** (`acessarCulturas()`, `cadastrarCulturas(...)`, `editarCultura(...)`).
- [`TelaPrincipalAgroGestao`](src/view/TelaPrincipalAgroGestao.java): Painel principal com navegação lateral entre Propriedade Rural, Talhões e Culturas Agrícolas.

### Fluxo de Navegação
Login (`SolicitacaoInterface`) / Cadastro e Termo LGPD (`CadastroInterface`) → Painel de Sessão Autenticada → Botão **"Acessar o Sistema →"** → [`TelaPrincipalAgroGestao`](src/view/TelaPrincipalAgroGestao.java).

---

## 2. Como Executar

### Opção 1: Via Maven
Na pasta `Agrogerencia`:
```bash
mvn clean javafx:run
```

### Opção 2: Via IDE (VS Code / IntelliJ / Eclipse)
Execute a classe principal [`App.java`](src/App.java) (ou [`TelaLoginAgroGestao.java`](src/view/TelaLoginAgroGestao.java)) com o SDK do JavaFX configurado no *module-path* / *classpath*.
