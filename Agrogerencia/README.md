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

## 2. Como Executar

### Opção 1: Via Maven
Na pasta `Agrogerencia`:
```bash
mvn clean javafx:run
```

### Opção 2: Via IDE (VS Code / IntelliJ / Eclipse)
Execute a classe principal [`App.java`](src/App.java) (ou [`TelaLoginAgroGestao.java`](src/view/TelaLoginAgroGestao.java)) com o SDK do JavaFX configurado no *module-path* / *classpath*.
