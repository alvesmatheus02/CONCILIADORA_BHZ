package br.com.sankhya.bh.conciliadora.regra.models.regra;

import br.com.sankhya.bh.conciliadora.regra.commons.ChainResponsability;
import br.com.sankhya.bh.conciliadora.regra.commons.EntityNames;
import br.com.sankhya.bh.conciliadora.regra.commons.interfaces.RegraRastreio;
import br.com.sankhya.bh.conciliadora.regra.dao.GenericDAO;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.ConciliacaoPojo;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.FeedBackPojo;
import br.com.sankhya.bh.conciliadora.utils.ExceptionUtils;
import br.com.sankhya.bh.conciliadora.utils.SkwUtils;
import br.com.sankhya.bh.conciliadora.utils.TimeStampUtils;
import br.com.sankhya.jape.vo.DynamicVO;

import java.sql.Timestamp;
import java.util.HashMap;

public class Rastreio extends ChainResponsability implements RegraRastreio {

    private final HashMap<String, Object> where = new HashMap<>();

    @Override
    public boolean run(ConciliacaoPojo conciliacaoPojo) throws Exception {
        try{
            carregarDadosEmpresa(conciliacaoPojo);
            carregarDadosDoEstabelecimento(conciliacaoPojo);

            boolean financeiroLocalizado = rastrear(conciliacaoPojo);
            if(financeiroLocalizado) {
                alimentarFeedBack(conciliacaoPojo);
                return runNext(conciliacaoPojo);
            }
            ExceptionUtils.disparaErro("Financeiro n\u00e3o localizado.");
        }catch (Exception e){
            alimentarFeedBackErro(conciliacaoPojo, e);
            throw e;
        }
        return false;
    }

    /**
     * Busca os dados do estabelecimento.
     * Só é necessário buscar uma vez, pois o estabelecimento não muda por interação do loop
     * @param c
     * @throws Exception
     */
    private void carregarDadosDoEstabelecimento(ConciliacaoPojo c) throws Exception {
        if(c.getPagamentoEstabelecimentoVO()==null) {
            final DynamicVO estVO = GenericDAO.findByPkJape(EntityNames.AD_ESTABELECIMENTO,
                c.getGeralCodEmp(),
                c.getGeralCodParcAdmin(),
                c.getGeralNuEstabelecimento()
            );
            c.setPagamentoEstabelecimentoVO(estVO);
        }
    }

    /**
     * Retorna verdadeiro ou falso caso o financeiro tenha sido localizado e inserido no objeto mensageiro.
     * @param conciliacaoPojo Objeto mensageiro com os dados da conciliação (pojo).
     */
    public boolean rastrear(ConciliacaoPojo conciliacaoPojo) throws Exception {

        DynamicVO finVO;

        finVO = buscarPorIdentificador(conciliacaoPojo);
        if(finVO != null){
            conciliacaoPojo.setPagamentoFinVO(finVO);
            return true;
        }

        conciliacaoPojo.setPagamentoFinVO(null);
        return false;
    }

    /**
     * Através de uma view que "resume" os dados financeiros necessários para os filtros.
     * Isso foi feito para aumentar a performance.
     * Se o financeiro for localizados pelos filtros, aí sim todoo o registro da TGFFIN é retornado.
     */
    private DynamicVO find() throws Exception {
        DynamicVO viewVO = GenericDAO.findOneViewNative(EntityNames.BH_VW_CON_GET_FIN_PAGAMENTOS, this.where);
        if(viewVO != null)
            return GenericDAO.findByPkJape(EntityNames.FINANCEIRO, viewVO.getProperty("NUFIN"));
        return null;
    }

    public DynamicVO buscarPorIdentificador(ConciliacaoPojo c) throws Exception {
        // pojo.IdPagamento == TGFFIN.NUFIN -> Enviamos assim na venda
        return GenericDAO.findByPkJape(EntityNames.FINANCEIRO, c.getPagamentoPojo().getIdPagamento());
    }

    public DynamicVO buscarPorTidEParcela(ConciliacaoPojo c) throws Exception {
        this.where.clear();
        this.where.put("TID",c.getPagamentoPojo().getTid() == null ? "0" : c.getPagamentoPojo().getTid());
        this.where.put("DESDOBRAMENTO",c.getPagamentoPojo().getParcela());
        return find();
    }

    public DynamicVO buscarPorCnpjNsuEParcela(ConciliacaoPojo c) throws Exception {
        this.where.clear();
        this.where.put("CGC",c.getRastreioCnpj());
        this.where.put("NSU",c.getPagamentoPojo().getNsu());
        this.where.put("DESDOBRAMENTO",c.getPagamentoPojo().getParcela());
        return find();
    }

    public DynamicVO buscarPorAutorizacaoeParcela(ConciliacaoPojo c) throws Exception {
        this.where.clear();
        this.where.put("AUTORIZACAO",c.getPagamentoPojo().getAutorizacao());
        this.where.put("DESDOBRAMENTO",c.getPagamentoPojo().getParcela());
        return find();
    }

    public DynamicVO buscarPorCnpjDtvendaParcelaeVlrbruto(ConciliacaoPojo c) throws Exception {
        Timestamp dtVenda = SkwUtils.objectToTimestamp(c.getPagamentoPojo().getDataVenda());
        this.where.clear();
        this.where.put("CGC",c.getPagamentoPojo().getCnpj());
        this.where.put("DTNEG", TimeStampUtils.formataDDMMYYYY(dtVenda));
        this.where.put("DESDOBRAMENTO",c.getPagamentoPojo().getParcela());
        this.where.put("VLRDESDOB",c.getPagamentoPojo().getValorBruto());
        return find();
    }

    /**
     * Busca os dados da Empresa.
     * Só é necessário buscar uma vez, pois o estabelecimento não muda por interação do loop
     * @param conciliacaoPojo
     * @throws Exception
     */
    private void carregarDadosEmpresa(ConciliacaoPojo conciliacaoPojo) throws Exception {
        if(conciliacaoPojo.getGeralEmpresaVO()==null) {
            DynamicVO empVO = GenericDAO.findByPkJape(EntityNames.EMPRESA, conciliacaoPojo.getGeralCodEmp());
            conciliacaoPojo.setGeralEmpresaVO(empVO);
            conciliacaoPojo.setRastreioCnpj(empVO.asString("CGC"));
        }
    }

    private void alimentarFeedBack(ConciliacaoPojo conciliacaoPojo) {
        conciliacaoPojo.setGeralRastreado(true);
        FeedBackPojo feedBackPojo = (FeedBackPojo) SkwUtils.isnull(conciliacaoPojo.getPagamentoFeedBackPojo(), new FeedBackPojo());
        feedBackPojo.setSucesso("Rastreio efetuado com sucesso.");
        conciliacaoPojo.setPagamentoFeedBackPojo(feedBackPojo);
    }

    private void alimentarFeedBackErro(ConciliacaoPojo conciliacaoPojo, Exception e) {
        conciliacaoPojo.setGeralRastreado(false);
        FeedBackPojo feedBackPojo = (FeedBackPojo) SkwUtils.isnull(conciliacaoPojo.getPagamentoFeedBackPojo(), new FeedBackPojo());
        feedBackPojo.setFalha(e.getMessage(), e);
        conciliacaoPojo.setPagamentoFeedBackPojo(feedBackPojo);
    }
}
