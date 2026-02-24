package br.com.sankhya.bh.conciliadora.regra.models.regra;

import br.com.sankhya.bh.conciliadora.api.controllers.APIController;
import br.com.sankhya.bh.conciliadora.regra.commons.ChainResponsability;
import br.com.sankhya.bh.conciliadora.regra.commons.Constantes;
import br.com.sankhya.bh.conciliadora.regra.commons.EntityNames;
import br.com.sankhya.bh.conciliadora.regra.commons.interfaces.RegraVenda;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.ConciliacaoPojo;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.VendasPojo;
import br.com.sankhya.bh.conciliadora.utils.ResultSetUtils;
import br.com.sankhya.bh.conciliadora.utils.XMLUtils;
import br.com.sankhya.jape.dao.JdbcWrapper;
import br.com.sankhya.jape.sql.NativeSql;
import br.com.sankhya.jape.vo.DynamicVO;
import br.com.sankhya.jape.wrapper.JapeFactory;
import br.com.sankhya.modelcore.util.EntityFacadeFactory;
import com.sankhya.util.TimeUtils;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Collection;
import java.util.List;

public class Venda extends ChainResponsability implements RegraVenda {

    private Collection<DynamicVO> vendas;
    private String responseBody;
    private JdbcWrapper jdbcWrapper;
    private NativeSql nativeSql;

    @Override
    public boolean run(ConciliacaoPojo conciliacaoPojo) throws Exception {

        try {
            openNativeSql();
            enviar(conciliacaoPojo);
            runNext(conciliacaoPojo);
            return true;
        } finally {
            closeNativeSql();
        }
    }

    @Override
    public void enviar(ConciliacaoPojo conciliacaoPojo) throws Exception {

        carregarDadosEstabelecimento(conciliacaoPojo);

        carregarVendas(conciliacaoPojo);

        if(this.vendas.size() <= 0)
            throw new Exception( Constantes.ERRO_VENDAS_VENDA_NAO_ENCONTRADA );

        VendasPojo vendasPojo = getVendasPojo(conciliacaoPojo);

        this.responseBody = APIController.enviarVendas(vendasPojo);

        gravarRetorno(conciliacaoPojo);

    }

    /**
     * Busca o dynamicvo do estabelecimento selecionado. Isso para que as próximas ações,
     * tenha todas as informações necessárias para criar o objeto xml de envio a conciliadora.
     * @param conciliacaoPojo Objeto para transportar dados entre os metódos
     */
    private void carregarDadosEstabelecimento(ConciliacaoPojo conciliacaoPojo) throws Exception {
        DynamicVO estVO = JapeFactory
            .dao(EntityNames.AD_ESTABELECIMENTO)
            .findByPK(
                conciliacaoPojo.getGeralCodEmp(),
                conciliacaoPojo.getGeralCodParcAdmin(),
                conciliacaoPojo.getGeralNuEstabelecimento()
            );

        if(estVO == null)
            throw new IllegalStateException("Estabelecimento não encontrado.");

        conciliacaoPojo.setVendaEstabelecimentoVO(estVO);

    }

    /**
     * Capaz de buscar a consulta SQL na View BH_CON_GET_FIN_VENDAS
     * Essa traz todas as vendas de acordo as regras da empresa.
     * @param conciliacaoPojo Objeto que para transportar dados entre os metódos
     */
    private void carregarVendas(ConciliacaoPojo conciliacaoPojo) throws Exception {

        Timestamp dtInicio = conciliacaoPojo.getGeralDtInicio();
        Timestamp dtFim = conciliacaoPojo.getGeralDtFim();

        this.nativeSql.loadSql(this.getClass(),"sql/getVendas.sql");
        this.nativeSql.setNamedParameter("CodEmpresa",conciliacaoPojo.getGeralCodEmp());
        this.nativeSql.setNamedParameter("CodParceiroAdmin",conciliacaoPojo.getGeralCodParcAdmin());
        this.nativeSql.setNamedParameter("Estabelecimento",conciliacaoPojo.getGeralNuEstabelecimento());
        this.nativeSql.setNamedParameter("DataInicio", TimeUtils.formataDDMMYYYY(dtInicio == null ? TimeUtils.clearTime(TimeUtils.getNow()) : TimeUtils.clearTime(dtInicio)));
        this.nativeSql.setNamedParameter("DataFinal", TimeUtils.formataDDMMYYYY(dtFim == null ? TimeUtils.clearTime(TimeUtils.getNow()) : TimeUtils.clearTime(dtFim)));

        ResultSet rsVendas = this.nativeSql.executeQuery();
        this.vendas = ResultSetUtils.rsToDynamicVO(rsVendas);

    }

    /**
     * Capaz de gerar um objeto pojo das vendas. Esse facilita a manipulação dos atributos que serão enviados a concilaidora.
     * Mais do que isso, é esse objeto que produz o xml nos padrões da API.
     * @param conciliacaoPojo Objeto que para transportar dados entre os metódos
     * @return Objeto VendaPojo com dados para envio a conciliadora
     */
    private VendasPojo getVendasPojo(ConciliacaoPojo conciliacaoPojo) {
        Timestamp dtInicio = conciliacaoPojo.getGeralDtInicio();
        Timestamp dtFim = conciliacaoPojo.getGeralDtFim();
        return new VendasPojo(dtInicio, dtFim, vendas, conciliacaoPojo.getVendaEstabelecimentoVO());
    }

    /**
     * Capaz de gravar os dados que, mais tarde, serão necessários para fornecer feedback ao usuário.
     * A gravação deste é feita mais tarde pela model Logger
     * @param conciliacaoPojo Objeto que para transportar dados entre os metódos
     */
    private void gravarRetorno(ConciliacaoPojo conciliacaoPojo) throws Exception {
        conciliacaoPojo.setVendaResponseBody(this.responseBody);
        List<String> responseMap = XMLUtils.responseEnvioVendasToMap(this.responseBody);
        conciliacaoPojo.setGeralSucesso(responseMap.toString());
    }

    private void openNativeSql(){
        this.jdbcWrapper = EntityFacadeFactory.getDWFFacade().getJdbcWrapper();
        this.nativeSql = new NativeSql(this.jdbcWrapper);
    }

    private void closeNativeSql(){
        NativeSql.releaseResources(this.nativeSql);
        this.jdbcWrapper.closeSession();
    }


}
