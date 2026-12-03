package controller;

import model.ProdutorRural;
import model.PropriedadeRural;
import model.UnidadeMedidaArea;
import model.ConversorDecimal;
import repository.RepositorioPropriedadeRural;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;

/**
 * Controlador responsável por coordenar o Caso de Uso 03 - Cadastrar Propriedade Rural.
 *
 * Segue estritamente o Diagrama de Colaboração DSS03 - solicitarCadastroPropriedade:
 * - 1.2: cadastrarPropriedadeRural(nome, endereco, municipio, UF, areaTotal, unidadeDeMedida)
 * - 1.2.1: msgErro = validarDadosCadastroPropriedade(...)
 * - 1.2.2: [unidadeDeMedida == alq && msgErro == null] areaTotal, unidadeDeMedida = converteArea(...)
 * - 1.2.3: [msgErro == null] <<create>> PropriedadeRural(...)
 * - 1.2.4: [msgErro == null] registrarPropriedade(propriedadeRural)
 *
 * Padrões GRASP aplicados:
 * - Controller (Controlador): Recebe os eventos de sistema da {@code CadastroPropriedadeInterface}.
 * - Creator (Criador): Instancia {@link PropriedadeRural} após validar e converter a área.
 * - Low Coupling (Baixo Acoplamento): Delega conversão ao especialista e persistência ao repositório.
 */
public class ControladorDeCadastrarPropriedadeRural {

    private final RepositorioPropriedadeRural repositorioPropriedadeRural;
    private ProdutorRural produtorLogado;
    private PropriedadeRural ultimaPropriedadeCadastrada;

    public ControladorDeCadastrarPropriedadeRural(RepositorioPropriedadeRural repositorioPropriedadeRural) {
        this.repositorioPropriedadeRural = repositorioPropriedadeRural;
    }

    public void definirProdutorLogado(ProdutorRural produtorLogado) {
        this.produtorLogado = produtorLogado;
    }

    /**
     * Cadastra uma nova propriedade rural garantindo todas as validações no controlador
     * independentemente da camada de interface (CU03 / RF2.1 / RF2.2 / RF2.3 / RN-08).
     *
     * @return {@code null} se o cadastro for concluído; ou {@code msgErro} caso haja inconsistência.
     */
    public String cadastrarPropriedadeRural(
            String nome,
            String endereco,
            String municipio,
            String uf,
            String areaTotal,
            String unidadeDeMedida) {

        this.ultimaPropriedadeCadastrada = null;

        // 1.2.1: msgErro = validarDadosCadastroPropriedade(...)
        String msgErro = validarDadosCadastroPropriedade(nome, endereco, municipio, uf, areaTotal, unidadeDeMedida);
        if (msgErro != null) {
            return msgErro;
        }

        BigDecimal valorArea = ConversorDecimal.converter(areaTotal);
        UnidadeMedidaArea unidade = UnidadeMedidaArea.deSigla(unidadeDeMedida);

        // 1.2.2: [unidadeDeMedida == alq && msgErro == null] areaTotal, unidadeDeMedida = converteArea(areaTotal, unidadeDeMedida)
        BigDecimal areaConvertida;
        UnidadeMedidaArea unidadeNormalizada = unidade;
        if (unidade == UnidadeMedidaArea.ALQUEIRE_PAULISTA) {
            areaConvertida = PropriedadeRural.converteArea(valorArea, unidade);
            unidadeNormalizada = UnidadeMedidaArea.HECTARE;
        } else {
            areaConvertida = valorArea.setScale(4, RoundingMode.HALF_UP);
        }

        // Garante que após arredondamento HALF_UP para 2 casas a área permaneça estritamente positiva
        BigDecimal areaPersistida = areaConvertida.setScale(2, RoundingMode.HALF_UP);
        if (areaPersistida.compareTo(BigDecimal.ZERO) <= 0) {
            return "A área territorial total em hectares deve permanecer estritamente maior que zero após arredondamento.";
        }

        // 1.2.3: [msgErro == null] <<create>> PropriedadeRural(...)
        PropriedadeRural propriedadeRural = new PropriedadeRural(
                nome,
                endereco,
                municipio,
                uf,
                areaConvertida,
                unidadeNormalizada
        );
        propriedadeRural.setEmailProdutor(produtorLogado.getEmail());

        // 1.2.4: [msgErro == null] registrarPropriedade(propriedadeRural)
        msgErro = repositorioPropriedadeRural.registrarPropriedade(propriedadeRural);
        if (msgErro == null) {
            this.ultimaPropriedadeCadastrada = propriedadeRural;
        }
        return msgErro;
    }

    /**
     * Valida no controlador todos os campos obrigatórios, UF, valor decimal positivo da área,
     * unidade admitida (ha ou alq) e unicidade no repositório (DSS03 - 1.2.1).
     */
    private String validarDadosCadastroPropriedade(
            String nome,
            String endereco,
            String municipio,
            String uf,
            String areaTotal,
            String unidadeDeMedida) {

        if (produtorLogado == null || produtorLogado.getEmail().isEmpty()) {
            return "É necessário estar autenticado como produtor rural para cadastrar uma propriedade.";
        }
        if (nome == null || nome.trim().isEmpty()) {
            return "A Denominação/Nome da propriedade rural é obrigatória.";
        }
        if (endereco == null || endereco.trim().isEmpty()) {
            return "O Endereço da propriedade rural é obrigatório.";
        }
        if (municipio == null || municipio.trim().isEmpty()) {
            return "O Município da propriedade rural é obrigatório.";
        }
        if (uf == null || !PropriedadeRural.UFS_VALIDAS.contains(uf.trim().toUpperCase())) {
            return "Informe uma UF brasileira válida (ex: SP, MG, PR).";
        }

        BigDecimal valorArea = ConversorDecimal.converter(areaTotal);
        if (valorArea == null) {
            return "A Área Territorial Total deve ser um valor numérico válido.";
        }
        if (valorArea.compareTo(BigDecimal.ZERO) <= 0) {
            return "A Área Territorial Total deve ser estritamente maior que zero (Área Total > 0).";
        }

        UnidadeMedidaArea unidade = UnidadeMedidaArea.deSigla(unidadeDeMedida);
        if (unidade == null) {
            return "Informe uma unidade válida: hectares (ha) ou alqueires paulistas (alq).";
        }

        return repositorioPropriedadeRural.verificarDuplicidade(nome, municipio, uf, produtorLogado.getEmail());
    }

    public PropriedadeRural getUltimaPropriedadeCadastrada() {
        return ultimaPropriedadeCadastrada;
    }

    public List<PropriedadeRural> listarPropriedadesDoProdutor() {
        if (produtorLogado == null) {
            return Collections.emptyList();
        }
        return repositorioPropriedadeRural.buscarPropriedadesPorProdutor(produtorLogado.getEmail());
    }
}
