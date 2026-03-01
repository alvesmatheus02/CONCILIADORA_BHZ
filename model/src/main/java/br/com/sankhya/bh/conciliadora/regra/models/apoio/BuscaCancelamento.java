package br.com.sankhya.bh.conciliadora.regra.models.apoio;

import br.com.sankhya.bh.conciliadora.api.controllers.APIController;
import br.com.sankhya.bh.conciliadora.regra.commons.ChainResponsability;
import br.com.sankhya.bh.conciliadora.regra.commons.interfaces.RegraPagamento;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.ConciliacaoPojo;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.PaginacaoPojo;
import br.com.sankhya.bh.conciliadora.utils.TimeStampUtils;
import com.google.gson.JsonElement;

import java.sql.Timestamp;
import java.util.HashMap;

public class BuscaCancelamento extends ChainResponsability implements RegraPagamento {

    @Override
    public boolean run(ConciliacaoPojo conciliacaoPojo) throws Exception {
        buscar(conciliacaoPojo);
        runNext(conciliacaoPojo);
        return true;
    }

    @Override
    public void buscar(ConciliacaoPojo conciliacaoPojo) throws Exception {

        JsonElement response = APIController.buscarCancelamentos(
            getFilters(conciliacaoPojo),
            getQuerys(conciliacaoPojo)
        );

        conciliacaoPojo.setCancelamentoResponseBody(response);

    }

    private HashMap<String,String> getFilters(ConciliacaoPojo conciliacaoPojo){
        Timestamp data = conciliacaoPojo.getCancelamentoData();
        String estabelecimento = conciliacaoPojo.getGeralNuEstabelecimento();

        HashMap<String,String> filter = new HashMap<>();
        filter.put("DataCancelamento", String.format("eq %s", TimeStampUtils.formataYYYYMMDD(data)));
        filter.put("Estabelecimento", String.format("eq '%s'",estabelecimento));

        return filter;
    }

    /**
     * Utiliza os dados de paginção já calculados, para filtrar a quantidade deregistros desejados na API
     * @param conciliacaoPojo Objeto para transportar dados entre os metódos
     */
    private HashMap<String,String> getQuerys(ConciliacaoPojo conciliacaoPojo){
//        PaginacaoPojo pgPojo = conciliacaoPojo.getPagamentoPaginacaoPojo();
//
//        HashMap<String,String> querys = new HashMap<>();
//        querys.put("$top", String.format(" = %s", pgPojo.getRegistrosPorPagina()));
//        querys.put("$skip",String.format(" = %s", pgPojo.getPaginaAtual()));
        //todo: verificar se será necessário paginar dados de cancelamento.
        return new HashMap<>();
    }

}
