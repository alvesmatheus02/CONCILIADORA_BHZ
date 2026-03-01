package br.com.sankhya.bh.conciliadora.regra.models.regra;

import br.com.sankhya.bh.conciliadora.regra.commons.ChainResponsability;
import br.com.sankhya.bh.conciliadora.regra.commons.EntityNames;
import br.com.sankhya.bh.conciliadora.regra.commons.GenericChainController;
import br.com.sankhya.bh.conciliadora.regra.commons.interfaces.RegraConciliacao;
import br.com.sankhya.bh.conciliadora.regra.dao.GenericDAO;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.ConciliacaoPojo;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.FeedBackPojo;
import br.com.sankhya.bh.conciliadora.utils.SkwUtils;
import br.com.sankhya.bh.conciliadora.utils.TimeStampUtils;
import br.com.sankhya.jape.vo.DynamicVO;

import java.util.HashMap;

public class Conciliacao extends ChainResponsability implements RegraConciliacao {
    @Override
    public boolean run(ConciliacaoPojo conciliacaoPojo) throws Exception {
        try{
            conciliar(conciliacaoPojo);
            alimentarFeedBack(conciliacaoPojo);
            runNext(conciliacaoPojo);
            return true;
        }catch (Exception e){
            alimentarFeedBackError(conciliacaoPojo, e);
            throw e;
        }
    }

    @Override
    public void conciliar(ConciliacaoPojo conciliacaoPojo) throws Exception {

       DynamicVO finVO = conciliacaoPojo.getPagamentoFinVO();

        HashMap<String, Object> chaves = new HashMap<>();
        chaves.put("NUBCO",finVO.asBigDecimalOrZero("NUBCO"));

        HashMap<String, Object> values = new HashMap<>();
        values.put("CODCTABCOINT", finVO.asBigDecimalOrZero("CODCTABCOINT"));
        values.put("RECDESP", finVO.asBigDecimalOrZero("RECDESP"));
        values.put("VLRLANC", finVO.asBigDecimalOrZero("VLRBAIXA"));
        values.put("CODTIPOPER", finVO.asBigDecimalOrZero("CODTIPOPERBAIXA"));
        values.put("DHTIPOPER", finVO.asTimestamp("DHTIPOPERBAIXA"));
        values.put("DTALTER", TimeStampUtils.getNow());
        values.put("DTINCLUSAO", TimeStampUtils.getNow());
        values.put("DTLANC", finVO.asTimestamp("DHBAIXA"));
        if(conciliacaoPojo.ehParaConciliar()) {
            values.put("DHCONCILIACAO", finVO.asTimestamp("DHBAIXA"));
            values.put("CONCILIADO", "S");
        }
        values.put("HISTORICO", SkwUtils.cortarString(finVO.asString("HISTORICO"), 45));
        values.put("CODUSU", GenericChainController.codUsuLogado);

       GenericDAO.updateOrCreateJape(EntityNames.MOVIMENTO_BANCARIO, chaves, values);

    }

    private void alimentarFeedBack(ConciliacaoPojo conciliacaoPojo) {
        conciliacaoPojo.setPagamentoConciliado(true);
        FeedBackPojo feedBackPojo = (FeedBackPojo) SkwUtils.isnull(conciliacaoPojo.getPagamentoFeedBackPojo(), new FeedBackPojo());
        feedBackPojo.setSucesso("Conciliado com sucesso.");
        conciliacaoPojo.setPagamentoFeedBackPojo(feedBackPojo);
    }

    private void alimentarFeedBackError(ConciliacaoPojo conciliacaoPojo, Exception e) {
        conciliacaoPojo.setPagamentoConciliado(false);
        FeedBackPojo feedBackPojo = (FeedBackPojo) SkwUtils.isnull(conciliacaoPojo.getPagamentoFeedBackPojo(), new FeedBackPojo());
        feedBackPojo.setFalha(e.getMessage(), e);
        conciliacaoPojo.setPagamentoFeedBackPojo(feedBackPojo);
    }
}
