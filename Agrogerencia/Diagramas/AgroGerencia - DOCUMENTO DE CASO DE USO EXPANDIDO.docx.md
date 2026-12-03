**UNIVERSIDADE ESTADUAL PAULISTA "JÚLIO DE MESQUITA FILHO"**

**FACULDADE DE CIÊNCIAS E TECNOLOGIA (FCT) \- UNESP**

**DOCUMENTO DE CASO DE USO EXPANDIDO**

Agrogerência

**2026**

# **SUMÁRIO**

# **1\. Casos de Usos Expandidos**

    CU01 – Cadastrar Produtor Rural

    CU02  – Autenticar Produtor Rural

    CU03 – Cadastrar Propriedade Rural

    CU04 – Gerenciar Talhões

    CU05 – Gerenciar Culturas Agrícolas

    CU06 – Implantar Plantio

    CU07 – Ajustar Previsão de Colheita

    CU08 – Consultar Quadro de Avisos e Prazos

    CU09 – Registrar Manejo Agrícola

    CU10 – Registrar Precipitação Pluviométrica

    CU11 – Encerrar Plantio por Sinistro

    CU12 – Registrar Despesa de Plantio

    CU13 – Realizar Fechamento de Safra

    CU14 – Consultar Indicadores da Safra

    CU15 – Consultar Dashboard Gerencial

**CU01:**

| Caso de uso: | Cadastrar Produtor Rural |
| :---- | :---- |
| **Atores:** | Produtor Rural |
| **Finalidade:** | O Produtor Rural é cadastrado no Sistema. |
| **Visão Geral:** | O Produtor Rural, entra no sistema para se cadastrar, informando nome completo, CPF/CNPJ, telefone, e-mail e senha. O sistema verifica a validade e a unicidade dos dados, além de exigir a leitura e aceitação dos Termos de Serviço e da Política de Privacidade. |
| **Tipo:** | Primário |
| **ReferênciasCruzadas:** | RF1.1, RF1.2, RF1.3, RF1.6, RF1.7, RF1.8, RF1.9, RN-10 |

**Sequência Típica de Eventos**

| Ação do Ator | Resposta do Sistema |
| :---- | :---- |
| O Produtor Rural solicita se cadastrar no Sistema, passando seus dados Nome Completo, CPF ou CNPJ, Telefone ou Whatsapp, E-mail e Senha. Lê o Termo de Aceite e Indica o Aceite do Termo. | O Sistema valida os dados informados e o aceite do Termo. |
|  | O Sistema registra a data, a hora e a versão do termo aceito pelo produtor rural. |
|  | O Sistema registra o Produtor na persistência do Sistema, armazenando sua senha em formato protegido, com o armazenamento em texto criptografado. |
|  | O Sistema disponibiliza acesso a todas as telas operacionais ao Produtor Rural. |

**Sequências Alternativas de Eventos**

Linha  2a – CPF, CNPJ não válido

2a1. O Sistema Informa que o CPF ou o CNPJ está inválido, solicita ao Produtor Rural que coloque um válido e proíbe que ele confirme seu cadastro.

2a2. O Caso de Uso continua a partir do passo 1\.

Linha 2b \- E-mail, CPF ou CNPJ já cadastrados

2b1. O Sistema Informa que o E-mail ou o CPF ou o CNPJ já se encontra cadastrado, solicita ao Produtor Rural que coloque um ainda não cadastrado e proíbe que ele confirme seu cadastro.

2b2. O Caso de Uso continua a partir do passo 1\.

Linha 2c \- Aceite de Termo não aceito. (Deve ser feito em Interface)

2c1. O Sistema Informa que o Termo não foi aceito, solicita ao Produtor Rural que o aceite e proíbe que ele confirme seu cadastro.

2c2. O Caso de Uso continua a partir do passo 1\.

Linha 2d \- Senha em formato inválido. (Deve ser feito em Interface)

2d1. O Sistema informa que a Senha está em formato inválido (mínimo de 8 dígitos, ao menos uma letra maiúscula e ao menos um número), solicita ao Produtor Rural que coloque uma senha válida e proíbe que ele confirme seu cadastro.

2d2. O Caso de Uso continua a partir do passo 1\.

Linha 2e \- Dados não fornecidos. (Deve ser feito em Interface)

2e1. O Sistema informa que faltam dados serem preenchidos, solicita ao Produtor Rural que coloque os dados a e proíbe que ele confirme seu cadastro.

2e2. O Caso de Uso continua a partir do passo 1\.

**CU02:**

| Caso de uso: | Autenticar Produtor Rural |
| :---- | :---- |
| **Atores:** | Produtor Rural |
| **Finalidade:** | O Produtor Acessa o Sistema após autenticar sua identidade. |
| **Visão Geral:** | O Produtor Rural acessa o sistema mediante o fornecimento de e-mail e senha. O sistema valida as credenciais informadas e autoriza o acesso. |
| **Tipo:** | Primário |
| **ReferênciasCruzadas:** | RF1.4, RF1.5, RN-10 |

**Sequência Típica de Eventos**

| Ação do Ator | Resposta do Sistema |
| :---- | :---- |
| O Produtor Rural solicita acessar o Sistema informando seu E-mail e sua senha. | O Sistema valida os dados fornecidos com a base de dados do Sistema. |
|  | O Sistema disponibiliza o acesso ao Sistema. |

**Sequências Alternativas de Eventos**

Linha  2a \- E-mail fornecido não encontrado na Base de Dados

2a1. O Sistema informa que o e-mail fornecido não está cadastrado no Sistema, solicita ao Produtor Rural que coloque um existente e proíbe que ele confirme seu login.

2a2. O Caso de Uso continua a partir do passo 1\.

Linha 2b \- Senha não correspondente ao E-mail fornecido

2b1. O Sistema informa que a senha fornecida está incorreta, solicita ao Produtor Rural que tente novamente e proíbe que ele confirme seu login.

2b2. O Caso de Uso continua a partir do passo 1\.

Linha 2e \- Dados não fornecidos. (Deve ser feito em Interface)

2e1. O Sistema informa que faltam dados serem preenchidos, solicita ao Produtor Rural que coloque os dados e proíbe que ele confirme seu cadastro.

2e2. O Caso de Uso continua a partir do passo 1\.

**CU03:**

| Caso de uso: | Cadastrar Propriedade Rural |
| :---- | :---- |
| **Atores:** | Produtor Rural |
| **Finalidade:** | A propriedade rural é cadastrada com sua área total validada e registrada em hectares. |
| **Visão Geral:** | Permite ao produtor rural cadastrar sua propriedade, informando denominação, endereço, município, estado e área territorial total. A área pode ser informada em hectares ou alqueires paulistas, sendo convertida internamente para hectares e validada para garantir um valor estritamente positivo. |
| **Tipo:** | Primário |
| **ReferênciasCruzadas:** | RF2.1, RF2.2, RF2.3, RN-08 |

**Sequência Típica de Eventos**

| Ação do Ator | Resposta do Sistema |
| :---- | :---- |
| 1\.  O Produtor Rural solicita o cadastro de uma propriedade rural. Informa os dados da propriedade, seleciona a unidade de área e confirma o cadastro. | 2\.  O Sistema apresenta os campos de denominação, endereço, município, UF, área total e unidade de medida (ha ou alq). |
|  | 3\.  O Sistema verifica os dados informados e se a área territorial total é numérica e estritamente maior que zero. |
|  | 4\.  O Sistema converte a área informada em alqueires paulistas para hectares, quando necessário, utilizando 1 alq \= 2,42 ha e cálculo decimal exato. |
|  | 5\.  O Sistema registra a propriedade e sua área territorial em hectares. |
|  | 6\.  O Sistema informa que a propriedade foi cadastrada com sucesso. |

**Sequências Alternativas de Eventos**

Linha 3a \- Área territorial total igual a zero ou negativa

3a1. O Sistema informa que a área total deve ser maior que zero e impede o cadastro.

3a2. O Caso de Uso continua a partir do passo 1\.

Linha 3b \- Área total não numérica ou dados obrigatórios ausentes

3b1. O Sistema informa quais dados são inválidos ou não foram fornecidos e não registra a propriedade.

3b2. O Caso de Uso continua a partir do passo 1\.

Linha 3c \- Unidade de medida não informada ou diferente das admitidas

3c1. O Sistema solicita uma unidade válida (hectares ou alqueires paulistas), sem realizar a conversão nem o cadastro.

3c2. O Caso de Uso continua a partir do passo 1\.

**CU04:**

| Caso de uso: | Gerenciar Talhões |
| :---- | :---- |
| **Atores:** | Produtor Rural |
| **Finalidade:** | Os talhões da propriedade são gerenciados sem ultrapassar a área total e sem perder o histórico de plantios. |
| **Visão Geral:** | Permite ao produtor rural cadastrar, editar e desativar talhões de sua propriedade, informando identificação, descrição e dimensão territorial. O sistema controla o estado operacional dos talhões, calcula a área territorial remanescente e impede que a soma das áreas cadastradas ultrapasse a dimensão total da propriedade, preservando o histórico de plantios vinculados. |
| **Tipo:** | Primário |
| **ReferênciasCruzadas:** | RF2.4, RF2.5, RF2.6, RF2.7, RF2.8, RN-01, RN-08, RN-09 |

**Sequência Típica de Eventos**

| Ação do Ator | Resposta do Sistema |
| :---- | :---- |
| 1\.  O Produtor Rural solicita gerenciar os talhões da propriedade. | 2\.  O Sistema apresenta os talhões existentes, seus estados operacionais e a área disponível, obtida pela diferença entre a área total e a soma das áreas cadastradas. |
| 3\.  O Produtor Rural solicita cadastrar um talhão e informa o código/identificador, a descrição e a área. | 4\.  O Sistema valida os dados do talhão e verifica se a soma das áreas, incluindo o novo talhão, não excederá a área total da propriedade. |
|  | 5\.  O Sistema registra o talhão, mantém seu estado operacional controlado e recalcula a área territorial remanescente com precisão decimal. |
|  | 6\.  O Sistema informa o sucesso do cadastro e exibe a área remanescente atualizada. |

**Sequências Alternativas de Eventos**

Linha 3b \- Produtor solicita editar um talhão

3b1. O Sistema apresenta os dados atuais; o Produtor Rural informa as alterações. O Sistema valida novamente a soma das áreas, substituindo a área anterior pela área editada, e atualiza o talhão e a área remanescente quando a operação for válida.

3b2. O Caso de Uso é encerrado após apresentar o resultado da edição.

Linha 3c \- Produtor solicita desativar um talhão

3c1. O Sistema identifica o talhão e efetua sua desativação lógica, preservando seus vínculos históricos e o controle de seu estado operacional.

3c2. O Sistema confirma a desativação do talhão.

Linha 4d \- Soma das áreas dos talhões supera a área total

4d1. O Sistema informa que a área solicitada excede a capacidade territorial da propriedade, impede o cadastro ou a edição e preserva os dados anteriores.

4d2. O Caso de Uso continua a partir do passo 3\.

Linha 4e \- Código, descrição ou área não informados ou inválidos

4e1. O Sistema informa quais dados precisam ser corrigidos e não registra as alterações.

4e2. O Caso de Uso continua a partir do passo 3\.

Linha 3f \- Tentativa de exclusão definitiva de talhão com histórico de plantios

3f1. O Sistema bloqueia a exclusão física e informa que o talhão com histórico somente pode ser desativado logicamente.

3f2. O Produtor Rural pode optar pelo caminho de desativação descrito na linha 3c.

Linha 5g \- Falha na alteração do estado do talhão ou na persistência

5g1. O Sistema reverte integralmente a operação, sem deixar dados territoriais ou estados parcialmente alterados, e informa a falha.

5g2. O Caso de Uso pode ser retomado a partir do passo 3\.

**CU05:**

| Caso de uso: | Gerenciar Culturas Agrícolas |
| :---- | :---- |
| **Atores:** | Produtor Rural |
| **Finalidade:** | O catálogo de culturas e variedades agrícolas é consultado e mantido com parâmetros agronômicos válidos. |
| **Visão Geral:** | Permite ao produtor rural consultar o catálogo de culturas agrícolas disponibilizado pelo sistema, cadastrar novas variedades e editar parâmetros agronômicos, incluindo ciclo de maturação, intervalos de manejo, período de carência e unidade de medida. O sistema valida os parâmetros informados e impede o cadastro de culturas com nomes duplicados. |
| **Tipo:** | Primário |
| **ReferênciasCruzadas:** | RF3.1, RF3.2, RF3.3, RF3.4, RF3.5 |

**Sequência Típica de Eventos**

| Ação do Ator | Resposta do Sistema |
| :---- | :---- |
| 1\.  O Produtor Rural solicita gerenciar o catálogo de culturas agrícolas. | 2\.  O Sistema apresenta o catálogo pré-carregado de culturas de referência e suas informações agronômicas disponíveis. |
| 3\.  O Produtor Rural solicita cadastrar uma nova cultura ou variedade. | 4\.  O Sistema apresenta os campos de nome da cultura, variedade, ciclo médio em dias, intervalos de rega, adubação e defensivo em dias, período de carência e unidade de medida padrão. |
| 5\.  O Produtor Rural informa os parâmetros solicitados e confirma o cadastro. | 6\.  O Sistema valida que o ciclo e os intervalos de intervenção sejam números inteiros maiores que zero e verifica se já existe cultura com nome idêntico. |
|  | 7\.  O Sistema registra a nova cultura ou variedade no catálogo, mantendo seus parâmetros agronômicos. |
|  | 8\.  O Sistema confirma o cadastro e apresenta a cultura no catálogo atualizado. |

**Sequências Alternativas de Eventos**

Linha 3a \- Produtor solicita editar os parâmetros de uma cultura existente

3a1. O Sistema apresenta os parâmetros já registrados; o Produtor Rural informa as alterações. O Sistema executa as validações do passo 6, salva os novos parâmetros e atualiza o catálogo.

3a2. O Caso de Uso é encerrado após a confirmação da edição.

Linha 6b \- Ciclo de maturação ou intervalo de intervenção não é inteiro positivo

6b1. O Sistema informa que os tempos devem ser números inteiros maiores que zero e impede o cadastro ou a edição.

6b2. O Caso de Uso continua a partir do passo 5\.

Linha 6c \- Nome de cultura já cadastrado em duplicidade

6c1. O Sistema informa a duplicidade do nome e impede o novo cadastro.

6c2. O Caso de Uso continua a partir do passo 5\.

Linha 6d \- Dados necessários para a cultura não fornecidos

6d1. O Sistema solicita o preenchimento dos parâmetros faltantes e impede a confirmação.

6d2. O Caso de Uso continua a partir do passo 5\.

Linha 7e \- Falha ao salvar a cultura ou a edição

7e1. O Sistema informa que não foi possível atualizar o catálogo e não confirma a operação.

7e2. O Caso de Uso pode ser retomado a partir do passo 5\.

**CU06:**

| Caso de uso: | Implantar Plantio |
| :---- | :---- |
| **Atores:** | Produtor Rural |
| **Finalidade:** | Um novo plantio é implantado em talhão disponível, com colheita prevista e calendário inicial calculados. |
| **Visão Geral:** | Permite ao produtor rural iniciar um novo plantio, vinculando uma cultura agrícola a um talhão disponível e informando a área ocupada e a data de semeadura. O sistema valida a área cultivada, calcula automaticamente a previsão de colheita, inicializa as datas das primeiras intervenções agrícolas e atualiza os estados do plantio e do talhão. |
| **Tipo:** | Primário |
| **ReferênciasCruzadas:** | RF4.1, RF4.2, RF4.3, RF4.5, RF4.6, RN-02, RN-08 |

**Sequência Típica de Eventos**

| Ação do Ator | Resposta do Sistema |
| :---- | :---- |
| 1\.  O Produtor Rural solicita implantar um novo plantio. | 2\.  O Sistema apresenta os talhões disponíveis e as culturas cadastradas para seleção. |
| 3\.  O Produtor Rural escolhe uma cultura e um talhão, informa a área efetivamente ocupada e a data de semeadura/plantio. | 4\.  O Sistema valida a disponibilidade do talhão e verifica se a área informada para o plantio é menor ou igual à área do talhão selecionado. |
|  | 5\.  O Sistema calcula a data estimada de colheita pela soma da data de plantio com o ciclo de maturação da cultura selecionada. |
|  | 6\.  O Sistema registra o plantio como EM ANDAMENTO, atualiza o talhão para PLANTIO ATIVO e inicializa no calendário as primeiras datas previstas de rega, adubação e aplicação de defensivo, de acordo com os intervalos da cultura, em uma operação atômica. |
|  | 7\.  O Sistema confirma a implantação e apresenta a previsão de colheita e as datas iniciais de manejo. |

**Sequências Alternativas de Eventos**

Linha 2a \- Não há talhão disponível

2a1. O Sistema informa que não há talhão disponível para iniciar um novo plantio e não permite prosseguir.

2a2. O Caso de Uso é encerrado sem alterações.

Linha 2b \- Não há cultura disponível para seleção

2b1. O Sistema informa que é necessário possuir uma cultura cadastrada no catálogo.

2b2. O Caso de Uso é encerrado sem alterações.

Linha 4c \- Área ocupada pelo plantio superior à área do talhão

4c1. O Sistema informa que a área cultivada não pode exceder a área total do talhão e não registra o plantio.

4c2. O Caso de Uso continua a partir do passo 3\.

Linha 4d \- Talhão selecionado possui plantio ativo

4d1. O Sistema informa que o talhão não está disponível para um novo plantio e impede a implantação.

4d2. O Caso de Uso continua a partir do passo 3\.

Linha 4e \- Dados necessários para o plantio não informados ou inválidos

4e1. O Sistema solicita a correção da cultura, do talhão, da área ou da data de plantio antes de calcular a previsão.

4e2. O Caso de Uso continua a partir do passo 3\.

Linha 6f \- Falha no registro do plantio, no calendário ou na atualização do estado do talhão

6f1. O Sistema reverte a operação integralmente, mantendo consistentes os estados do plantio e do talhão, e informa a falha.

6f2. O Caso de Uso pode ser retomado a partir do passo 3\.

**CU07:**

| Caso de uso: | Ajustar Previsão de Colheita |
| :---- | :---- |
| **Atores:** | Produtor Rural |
| **Finalidade:** | A previsão de colheita de um plantio é ajustada manualmente e refletida no acompanhamento de prazos. |
| **Visão Geral:** | Permite ao produtor rural alterar manualmente a data prevista de colheita de um plantio, originalmente calculada com base na data de semeadura e no ciclo de maturação da cultura, atualizando a previsão utilizada pelo sistema no acompanhamento dos prazos. |
| **Tipo:** | Primário |
| **ReferênciasCruzadas:** | RF4.4, RN-02 |

**Sequência Típica de Eventos**

| Ação do Ator | Resposta do Sistema |
| :---- | :---- |
| 1\.  O Produtor Rural solicita ajustar a previsão de colheita de um plantio. | 2\.  O Sistema apresenta os plantios e a data estimada atualmente registrada para o plantio escolhido. |
| 3\.  O Produtor Rural seleciona o plantio, informa uma nova data prevista de colheita e confirma a alteração. | 4\.  O Sistema verifica se o plantio foi identificado e se a nova data informada é válida. |
|  | 5\.  O Sistema atualiza a data prevista de colheita do plantio, substituindo a estimativa calculada originalmente pela nova previsão informada pelo produtor. |
|  | 6\.  O Sistema atualiza a previsão utilizada na contagem regressiva da colheita e confirma o ajuste ao Produtor Rural. |

**Sequências Alternativas de Eventos**

Linha 2a \- Nenhum plantio disponível para ajuste

2a1. O Sistema informa que não há plantio a ser selecionado e não apresenta a confirmação do ajuste.

2a2. O Caso de Uso é encerrado sem alterações.

Linha 4b \- Nova data de colheita ausente ou inválida

4b1. O Sistema informa que a data deve ser preenchida corretamente e mantém a previsão anterior.

4b2. O Caso de Uso continua a partir do passo 3\.

Linha 4c \- Plantio selecionado não encontrado

4c1. O Sistema informa que o plantio não pôde ser localizado e impede a alteração.

4c2. O Caso de Uso continua a partir do passo 3\.

Linha 5d \- Falha ao atualizar a previsão

5d1. O Sistema informa a falha, conserva a data anteriormente registrada e não altera a contagem regressiva.

5d2. O Caso de Uso pode ser retomado a partir do passo 3\.

**CU08:**

| Caso de uso: | Consultar Quadro de Avisos e Prazos |
| :---- | :---- |
| **Atores:** | Produtor Rural |
| **Finalidade:** | O quadro central apresenta os prazos das atividades dos plantios ativos em ordem de urgência. |
| **Visão Geral:** | Permite ao produtor rural acompanhar os prazos das atividades agrícolas dos plantios ativos, incluindo irrigação, adubação, aplicação de defensivos e colheita. O sistema calcula e apresenta os dias restantes, identifica atividades atrasadas ou iminentes, ordena os avisos por urgência e exibe as alterações nos prazos de irrigação decorrentes de chuvas significativas. |
| **Tipo:** | Primário |
| **ReferênciasCruzadas:** | RF5.1, RF5.2, RF5.3, RF5.4, RF5.5, RF5.6, RF5.7, RF5.8, RN-02, RN-03, RN-04, RN-05, RN-06 |

**Sequência Típica de Eventos**

| Ação do Ator | Resposta do Sistema |
| :---- | :---- |
| 1\.  O Produtor Rural solicita consultar o Quadro de Avisos e Prazos. | 2\.  O Sistema identifica todos os plantios ativos e as culturas e intervenções a eles relacionadas. |
|  | 3\.  O Sistema calcula, com a data atual, os dias restantes para a colheita de cada plantio: data prevista de colheita menos data atual. |
|  | 4\.  O Sistema calcula a data da próxima irrigação e seus dias restantes pelo intervalo de rega e pela última rega; considera as chuvas registradas com volume igual ou superior a 10 mm e data não anterior à última rega, adotando, quando aplicável, a data da chuva mais o intervalo de rega. |
|  | 5\.  O Sistema calcula a próxima data e os dias restantes para adubação com base na última adubação e seu intervalo e para defensivos com base na última aplicação e no intervalo cadastrado. |
|  | 6\.  O Sistema reúne os avisos de todas as atividades, identifica vencimentos atrasados ou iminentes e os ordena pelos dias restantes em ordem crescente, com os atrasados no topo. |
|  | 7\.  O Sistema apresenta o Quadro de Avisos e Prazos e sinaliza os adiamentos da irrigação decorrentes de chuvas significativas. |

**Sequências Alternativas de Eventos**

Linha 2a \- Não existem plantios ativos

2a1. O Sistema apresenta o Quadro de Avisos sem atividades pendentes e informa que não há plantios ativos.

2a2. O Caso de Uso é encerrado.

Linha 4b \- Precipitação registrada inferior a 10 mm

4b1. O Sistema mantém a previsão de rega calculada sem amortecimento para essa chuva e apresenta os prazos normalmente.

4b2. O Caso de Uso prossegue a partir do passo 5\.

Linha 4c \- Precipitação registrada em data anterior à última rega

4c1. O Sistema não utiliza esse registro de chuva para adiar a próxima irrigação e mantém a previsão aplicável.

4c2. O Caso de Uso prossegue a partir do passo 5\.

Linha 6d \- Uma ou mais atividades já ultrapassaram o vencimento

6d1. O Sistema mantém a contagem de dias correspondente e destaca as atividades atrasadas no início do quadro, conforme a ordenação crescente.

6d2. O Caso de Uso prossegue a partir do passo 7\.

**CU09:**

| Caso de uso: | Registrar Manejo Agrícola |
| :---- | :---- |
| **Atores:** | Produtor Rural |
| **Finalidade:** | Um manejo agrícola realizado é registrado no histórico e seus prazos futuros são reprogramados. |
| **Visão Geral:** | Permite ao produtor rural registrar intervenções agrícolas realizadas em um plantio, incluindo irrigação, adubação e aplicação de defensivos, informando data de execução, insumo utilizado e quantidade aplicada. O sistema valida a data informada, mantém o histórico das intervenções e atualiza automaticamente os prazos das próximas atividades de manejo. |
| **Tipo:** | Primário |
| **ReferênciasCruzadas:** | RF6.1, RF6.2, RF6.3, RF6.4, RN-04, RN-06 |

**Sequência Típica de Eventos**

| Ação do Ator | Resposta do Sistema |
| :---- | :---- |
| 1\.  O Produtor Rural solicita registrar um manejo agrícola realizado em um plantio. | 2\.  O Sistema apresenta os plantios para seleção e os campos de tipo de ação, data de execução, insumo utilizado e quantidade aplicada. |
| 3\.  O Produtor Rural seleciona o plantio, indica IRRIGAÇÃO, ADUBAÇÃO ou DEFENSIVO AGRÍCOLA e informa os demais dados do manejo. | 4\.  O Sistema verifica se a data de execução não antecede a data do plantio e não ultrapassa a data atual do sistema; valida os dados necessários. |
|  | 5\.  O Sistema registra a intervenção no histórico rastreável do plantio e atualiza a data da última intervenção do tipo informado. |
|  | 6\.  O Sistema recalcula a próxima data prevista para o manejo correspondente, usando o intervalo da cultura, e atualiza o Quadro de Prazos na mesma operação de registro. |
|  | 7\.  O Sistema confirma o apontamento e disponibiliza o histórico de intervenções atualizado. |

**Sequências Alternativas de Eventos**

Linha 2a \- Plantio não encontrado para o apontamento

2a1. O Sistema informa que não foi possível identificar o plantio e não recebe o registro.

2a2. O Caso de Uso é encerrado sem alterações.

Linha 4b \- Data de execução anterior à data de plantio

4b1. O Sistema informa a inconsistência temporal e impede o apontamento.

4b2. O Caso de Uso continua a partir do passo 3\.

Linha 4c \- Data de execução posterior à data atual do sistema

4c1. O Sistema informa que o manejo não pode ser registrado com uma data futura e impede o apontamento.

4c2. O Caso de Uso continua a partir do passo 3\.

Linha 4d \- Tipo de manejo inválido ou dados obrigatórios não informados

4d1. O Sistema informa os dados que devem ser corrigidos, aceitando apenas os tipos de ação previstos para o plantio.

4d2. O Caso de Uso continua a partir do passo 3\.

Linha 5e \- Falha ao registrar o manejo ou atualizar os prazos

5e1. O Sistema reverte integralmente o apontamento e a alteração de prazos e informa a falha, sem criar histórico parcial.

5e2. O Caso de Uso pode ser retomado a partir do passo 3\.

**CU10:**

| Caso de uso: | Registrar Precipitação Pluviométrica |
| :---- | :---- |
| **Atores:** | Produtor Rural |
| **Finalidade:** | A precipitação diária é registrada na propriedade e, quando significativa, reprograma a irrigação dos plantios afetados. |
| **Visão Geral:** | Permite ao produtor rural registrar as precipitações ocorridas na propriedade, informando a data e o volume de chuva em milímetros. Quando a precipitação registrada for igual ou superior a 10 mm e atender às condições temporais estabelecidas, o sistema recalcula automaticamente a previsão da próxima irrigação, atualizando os prazos correspondentes. |
| **Tipo:** | Primário |
| **ReferênciasCruzadas:** | RF6.5, RF5.4, RF5.5, RN-04, RN-05 |

**Sequência Típica de Eventos**

| Ação do Ator | Resposta do Sistema |
| :---- | :---- |
| 1\.  O Produtor Rural solicita registrar uma precipitação pluviométrica na propriedade. | 2\.  O Sistema solicita a data da precipitação e o volume de chuva em milímetros (mm). |
| 3\.  O Produtor Rural informa a data e o volume da chuva e confirma o registro. | 4\.  O Sistema verifica se os dados necessários foram informados e registra a precipitação diária na propriedade. |
|  | 5\.  O Sistema verifica os plantios afetados e identifica chuva significativa (volume maior ou igual a 10 mm) ocorrida em data igual ou posterior à última rega. |
|  | 6\.  Para os plantios que atendem às condições, o Sistema atualiza a data da próxima irrigação para a data da chuva mais o intervalo de rega da cultura e recalcula imediatamente os dias restantes. |
|  | 7\.  O Sistema confirma o registro pluviométrico e informa ao Produtor Rural os adiamentos de rega efetuados. |

**Sequências Alternativas de Eventos**

Linha 4a \- Data ou volume de precipitação não informados ou inválidos

4a1. O Sistema solicita a correção dos dados e não registra a precipitação.

4a2. O Caso de Uso continua a partir do passo 3\.

Linha 5b \- Volume de chuva inferior a 10 mm

5b1. O Sistema mantém o registro pluviométrico, não aplica o amortecimento e preserva as datas de rega.

5b2. O Caso de Uso prossegue para o passo 7 com a confirmação do registro, sem anúncio de adiamento.

Linha 5c \- Data da chuva anterior à última rega

5c1. O Sistema mantém o registro pluviométrico, mas não utiliza essa chuva para postergar a irrigação do plantio correspondente.

5c2. O Caso de Uso prossegue para o passo 7 sem adiamento para esse plantio.

Linha 5d \- Nenhum plantio ativo afetado pela chuva

5d1. O Sistema registra a precipitação e informa que não há prazo de irrigação a recalcular.

5d2. O Caso de Uso é encerrado após a confirmação do registro.

Linha 4e \- Falha ao salvar o registro pluviométrico

4e1. O Sistema informa a falha e não apresenta o registro como concluído nem aplica atualizações associadas.

4e2. O Caso de Uso pode ser retomado a partir do passo 3\.

**CU11:**

| Caso de uso: | Encerrar Plantio por Sinistro |
| :---- | :---- |
| **Atores:** | Produtor Rural |
| **Finalidade:** | O plantio com perda total é encerrado por sinistro e seu talhão é liberado para novo uso. |
| **Visão Geral:** | Permite ao produtor rural encerrar antecipadamente um plantio em decorrência de perda total da lavoura, correspondente a 100% da produção. O sistema registra o encerramento do ciclo produtivo e libera o talhão correspondente para utilização futura. |
| **Tipo:** | Primário |
| **ReferênciasCruzadas:** | RF6.6 |

**Sequência Típica de Eventos**

| Ação do Ator | Resposta do Sistema |
| :---- | :---- |
| 1\.  O Produtor Rural solicita encerrar antecipadamente um plantio por sinistro. | 2\.  O Sistema apresenta os plantios para seleção e solicita a indicação da perda da lavoura. |
| 3\.  O Produtor Rural identifica o plantio, informa a perda total de 100% e confirma o encerramento. | 4\.  O Sistema verifica o plantio selecionado e confirma que a perda informada corresponde à totalidade da lavoura. |
|  | 5\.  O Sistema registra o encerramento antecipado por sinistro, preservando o histórico do plantio, e altera o talhão vinculado para DISPONÍVEL em uma operação atômica. |
|  | 6\.  O Sistema informa o encerramento por sinistro e confirma que o talhão foi liberado. |

**Sequências Alternativas de Eventos**

Linha 2a \- Nenhum plantio encontrado para encerramento

2a1. O Sistema informa que não há plantio para seleção e não permite continuar.

2a2. O Caso de Uso é encerrado sem alterações.

Linha 4b \- Perda informada inferior a 100%

4b1. O Sistema informa que o encerramento antecipado por sinistro está previsto para perda total (100%) e não libera o talhão por esse caminho.

4b2. O Caso de Uso continua a partir do passo 3\.

Linha 4c \- Perda não informada ou plantio inválido

4c1. O Sistema solicita a informação necessária e impede o encerramento.

4c2. O Caso de Uso continua a partir do passo 3\.

Linha 5d \- Falha ao encerrar o plantio ou liberar o talhão

5d1. O Sistema reverte integralmente as alterações, preserva os estados anteriores e informa a falha.

5d2. O Caso de Uso pode ser retomado a partir do passo 3\.

**CU12:**

| Caso de uso: | Registrar Despesa de Plantio |
| :---- | :---- |
| **Atores:** | Produtor Rural |
| **Finalidade:** | Uma despesa é vinculada ao plantio e incorporada ao custo acumulado de produção. |
| **Visão Geral:** | Permite ao produtor rural registrar despesas vinculadas a um plantio, informando data, categoria, descrição e valor monetário. O sistema valida que o valor seja positivo e atualiza o custo acumulado de produção, permitindo seu acompanhamento ao longo do ciclo produtivo. |
| **Tipo:** | Primário |
| **ReferênciasCruzadas:** | RF7.1, RF7.2, RN-08 |

**Sequência Típica de Eventos**

| Ação do Ator | Resposta do Sistema |
| :---- | :---- |
| 1\.  O Produtor Rural solicita registrar uma despesa de plantio. | 2\.  O Sistema apresenta os plantios para seleção e solicita a data da despesa, sua categoria (Insumos, Adubos, Químicos ou Manutenção), descrição e valor monetário. |
| 3\.  O Produtor Rural escolhe o plantio, preenche os dados da despesa e confirma o lançamento. | 4\.  O Sistema verifica os dados informados e valida que o valor monetário é estritamente maior que zero. |
|  | 5\.  O Sistema registra a despesa vinculada ao plantio, utilizando representação monetária decimal exata. |
|  | 6\.  O Sistema recalcula o custo acumulado total do plantio como a soma dos valores de todas as suas despesas registradas. |
|  | 7\.  O Sistema confirma o lançamento e apresenta o custo acumulado atualizado. |

**Sequências Alternativas de Eventos**

Linha 2a \- Plantio não identificado

2a1. O Sistema informa que é necessário identificar um plantio para vincular a despesa e impede o lançamento.

2a2. O Caso de Uso é encerrado sem registro.

Linha 4b \- Valor da despesa igual a zero ou negativo

4b1. O Sistema informa que o valor da despesa deve ser maior que zero e impede o lançamento.

4b2. O Caso de Uso continua a partir do passo 3\.

Linha 4c \- Data, categoria, descrição ou valor não informados ou inválidos

4c1. O Sistema indica os campos a corrigir e impede a confirmação até que sejam fornecidos dados válidos.

4c2. O Caso de Uso continua a partir do passo 3\.

Linha 5d \- Falha no lançamento da despesa

5d1. O Sistema informa a falha e mantém o custo acumulado anterior, sem contabilizar uma despesa não registrada.

5d2. O Caso de Uso pode ser retomado a partir do passo 3\.

**CU13:**

| Caso de uso: | Realizar Fechamento de Safra |
| :---- | :---- |
| **Atores:** | Produtor Rural |
| **Finalidade:** | A safra é encerrada com dados de colheita e receita, controle de carência e liberação do talhão. |
| **Visão Geral:** | Permite ao produtor rural registrar a conclusão de um plantio, informando a data efetiva da colheita, o volume físico produzido e a receita bruta obtida com sua comercialização. O sistema valida os dados, verifica o período de carência dos defensivos agrícolas, registra o tempo real do ciclo produtivo, altera o estado do plantio para colhido e libera o talhão para novos cultivos. |
| **Tipo:** | Primário |
| **ReferênciasCruzadas:** | RF7.3, RF7.4, RF7.5, RF7.6, RF7.7, RN-07, RN-08, RN-09 |

**Sequência Típica de Eventos**

| Ação do Ator | Resposta do Sistema |
| :---- | :---- |
| 1\.  O Produtor Rural solicita realizar o fechamento da safra de um plantio. | 2\.  O Sistema apresenta os plantios para seleção e solicita a data efetiva da colheita, o volume físico total produzido e o valor da receita bruta da comercialização. |
| 3\.  O Produtor Rural seleciona o plantio, informa a data de colheita, o volume colhido e a receita bruta e solicita confirmar o fechamento. | 4\.  O Sistema verifica os dados, garantindo que a data da colheita não seja anterior à data do plantio e que a receita bruta seja maior ou igual a zero. |
|  | 5\.  O Sistema consulta o histórico da última aplicação de defensivo e verifica se o período de carência da cultura já venceu na data informada para colheita. |
|  | 6\.  O Sistema registra os dados de colheita e a receita, calcula o ciclo real em dias, altera o plantio para COLHIDO e o talhão para DISPONÍVEL, em uma única operação atômica. |
|  | 7\.  O Sistema confirma o fechamento da safra e a liberação do talhão. |

**Sequências Alternativas de Eventos**

Linha 2a \- Nenhum plantio encontrado para fechamento

2a1. O Sistema informa que não há plantio a ser selecionado e não inicia o encerramento.

2a2. O Caso de Uso é encerrado sem alterações.

Linha 4b \- Data de colheita anterior à data de semeadura

4b1. O Sistema informa a inconsistência entre as datas e impede o fechamento.

4b2. O Caso de Uso continua a partir do passo 3\.

Linha 4c \- Receita bruta informada com valor negativo

4c1. O Sistema informa que a receita bruta não pode ser negativa e impede o fechamento.

4c2. O Caso de Uso continua a partir do passo 3\.

Linha 4d \- Dados de colheita ou receita não fornecidos ou inválidos

4d1. O Sistema solicita a correção da data efetiva, do volume físico ou da receita, sem registrar o fechamento.

4d2. O Caso de Uso continua a partir do passo 3\.

Linha 5e \- Período de carência do defensivo ainda não vencido

5e1. O Sistema exibe alerta crítico de segurança, informa a existência de carência fitossanitária pendente e exige confirmação expressa do Produtor Rural antes de prosseguir.

5e2. Se o Produtor Rural confirmar expressamente a continuidade, o Caso de Uso prossegue a partir do passo 6, conforme RF7.5.

Linha 5f \- Produtor não confirma o fechamento diante do alerta de carência

5f1. O Sistema não efetiva o fechamento, não altera o estado do plantio e não libera o talhão.

5f2. O Caso de Uso é encerrado sem alterações.

Linha 6g \- Falha ao registrar a colheita, a receita ou alterar os estados

6g1. O Sistema reverte integralmente as mudanças e informa a falha, mantendo o plantio e o talhão nos estados anteriores.

6g2. O Caso de Uso pode ser retomado a partir do passo 3\.

**CU14:**

| Caso de uso: | Consultar Indicadores da Safra |
| :---- | :---- |
| **Atores:** | Produtor Rural |
| **Finalidade:** | Os indicadores produtivos e financeiros de uma safra são calculados e apresentados ao produtor. |
| **Visão Geral:** | Permite ao produtor rural consultar os indicadores produtivos e financeiros de uma safra, incluindo produtividade por hectare, lucro líquido e margem de lucro percentual. O sistema calcula esses indicadores com base na área cultivada, no volume colhido, nas despesas registradas e na receita bruta obtida, possibilitando a avaliação dos resultados da produção. |
| **Tipo:** | Primário |
| **ReferênciasCruzadas:** | RF8.1, RF8.2, RF8.3, RN-08 |

**Sequência Típica de Eventos**

| Ação do Ator | Resposta do Sistema |
| :---- | :---- |
| 1\.  O Produtor Rural solicita consultar os indicadores de uma safra. | 2\.  O Sistema apresenta as safras disponíveis para consulta. |
| 3\.  O Produtor Rural seleciona a safra desejada. | 4\.  O Sistema recupera a área efetivamente cultivada em hectares, o volume total colhido, a receita bruta e as despesas registradas no plantio. |
|  | 5\.  O Sistema calcula a produtividade física por hectare, dividindo o volume total colhido pela área cultivada, e o lucro líquido, subtraindo da receita bruta o custo total das despesas. |
|  | 6\.  O Sistema calcula a margem de lucro como (lucro líquido / receita bruta) × 100, quando a receita é maior que zero, ou como 0,00% quando a receita é igual a zero; utiliza precisão decimal exata. |
|  | 7\.  O Sistema apresenta produtividade por hectare, lucro líquido e margem percentual da safra. |

**Sequências Alternativas de Eventos**

Linha 2a \- Não existem safras para consulta

2a1. O Sistema informa que não há dados de safra disponíveis e não apresenta indicadores calculados.

2a2. O Caso de Uso é encerrado.

Linha 4b \- Safra selecionada não localizada ou sem dados suficientes

4b1. O Sistema informa que não há dados suficientes para calcular os indicadores solicitados e não apresenta valores estimados como se fossem resultados válidos.

4b2. O Caso de Uso continua a partir do passo 3, permitindo outra seleção.

Linha 6c \- Receita bruta da safra igual a zero

6c1. O Sistema fixa a margem de lucro percentual em 0,00%, sem realizar divisão por zero; mantém o cálculo do lucro líquido pela receita menos os custos.

6c2. O Caso de Uso prossegue a partir do passo 7\.

Linha 5d \- Área cultivada indisponível ou igual a zero

5d1. O Sistema informa que não é possível calcular a produtividade por hectare sem área cultivada válida, evitando divisão por zero.

5d2. O Caso de Uso apresenta apenas os indicadores que puderem ser calculados validamente.

**CU15:**

| Caso de uso: | Consultar Dashboard Gerencial |
| :---- | :---- |
| **Atores:** | Produtor Rural |
| **Finalidade:** | O dashboard gerencial apresenta uma visão consolidada da área, dos plantios, das finanças e dos manejos. |
| **Visão Geral:** | Permite ao produtor rural visualizar uma visão consolidada das informações gerenciais da propriedade, incluindo área territorial total e cultivada, quantidade de plantios ativos, balanço financeiro acumulado e número de atividades de manejo iminentes ou atrasadas, auxiliando no acompanhamento e na tomada de decisões sobre a produção agrícola. |
| **Tipo:** | Primário |
| **ReferênciasCruzadas:** | RF8.4, RN-01, RN-03, RN-04, RN-06, RN-08 |

**Sequência Típica de Eventos**

| Ação do Ator | Resposta do Sistema |
| :---- | :---- |
| 1\.  O Produtor Rural solicita consultar o Dashboard Gerencial. | 2\.  O Sistema reúne os dados cadastrados da propriedade, dos talhões, dos plantios, das despesas, das receitas e dos prazos de manejo. |
|  | 3\.  O Sistema apura a área territorial total e a área em cultivo, a quantidade de plantios ativos e o balanço financeiro acumulado, utilizando os valores existentes no sistema e precisão decimal exata. |
|  | 4\.  O Sistema calcula, com os prazos das atividades de rega, adubação, defensivo e colheita, a quantidade de manejos iminentes ou atrasados. |
|  | 5\.  O Sistema apresenta no Dashboard os indicadores consolidados da propriedade para acompanhamento gerencial. |

**Sequências Alternativas de Eventos**

Linha 2a \- Propriedade ainda não cadastrada ou sem registros suficientes

2a1. O Sistema apresenta os indicadores disponíveis e informa quando ainda não existem dados cadastrados para determinado painel, sem inventar resultados.

2a2. O Caso de Uso é encerrado após a exibição.

Linha 3b \- Não existem plantios ativos

3b1. O Sistema indica quantidade zero de plantios ativos e não apresenta atividades pendentes associadas a plantios inexistentes.

3b2. O Caso de Uso prossegue a partir do passo 4\.

Linha 3c \- Não há despesas ou receitas registradas

3c1. O Sistema apresenta o balanço a partir dos valores efetivamente registrados, considerando zero para os totais sem lançamentos.

3c2. O Caso de Uso prossegue a partir do passo 4\.

Linha 4d \- Não existem manejos iminentes nem atrasados

4d1. O Sistema apresenta contagem zero para essas atividades no painel, mantendo os demais indicadores.

4d2. O Caso de Uso prossegue a partir do passo 5\.

