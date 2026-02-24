package br.com.sankhya.bh.conciliadora.regra.models.regra;

import br.com.sankhya.bh.conciliadora.regra.commons.ChainResponsability;
import br.com.sankhya.bh.conciliadora.regra.commons.EntityNames;
import br.com.sankhya.bh.conciliadora.regra.commons.interfaces.RegraCancelamento;
import br.com.sankhya.bh.conciliadora.regra.dao.GenericDAO;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.CancelamentoPojo;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.ConciliacaoPojo;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.FeedBackPojo;
import br.com.sankhya.bh.conciliadora.utils.SkwUtils;

import java.util.HashMap;

public class Cancelamento extends ChainResponsability implements RegraCancelamento {

    @Override
    public boolean run(ConciliacaoPojo conciliacaoPojo) throws Exception {
        cancelar(conciliacaoPojo);
        alimentarFeedBack(conciliacaoPojo);
        return true;
    }

    @Override
    public void cancelar(ConciliacaoPojo c) throws Exception {

        final HashMap<String, Object> values = new HashMap<>();
        values.put("CODEMP",c.getGeralCodEmp());
        values.put("CODPARCADMIN",c.getGeralCodParcAdmin());
        values.put("ESTABELECIMENTO",c.getGeralNuEstabelecimento());

        CancelamentoPojo cancelamentoPojo = c.getCancelamentoPojo();
        values.put("TID", (cancelamentoPojo.getTid()==null?"SEM TID":cancelamentoPojo.getTid()));
        values.put("NSU", cancelamentoPojo.getNsu());
        values.put("PARCELA", cancelamentoPojo.getNumParcela());
        values.put("DATA", c.getCancelamentoData());
        values.put("NUFIN",c.getRastreioNufin());
        values.put("DESDOBRAMENTO",cancelamentoPojo.getNumParcela());
        values.put("MOTIVO",cancelamentoPojo.getMotivo());
        values.put("ADQID",cancelamentoPojo.getAdqId());
        values.put("ADQUIRINTE", cancelamentoPojo.getAdquirente());
        values.put("VLRBRUTO", cancelamentoPojo.getValorBruto());

        GenericDAO.createJape(EntityNames.AD_EST_CANCELAMENTO, values);

    }

    private void alimentarFeedBack(ConciliacaoPojo conciliacaoPojo) {
        conciliacaoPojo.setCancelamentoCancelado(true);
        FeedBackPojo feedBackPojo = (FeedBackPojo) SkwUtils.isnull(conciliacaoPojo.getPagamentoFeedBackPojo(), new FeedBackPojo());
        feedBackPojo.setSucesso("Cancelamento efetuado com sucesso.");
        conciliacaoPojo.setPagamentoFeedBackPojo(feedBackPojo);
    }


}
