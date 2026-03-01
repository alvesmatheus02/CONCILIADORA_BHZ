package br.com.sankhya.bh.conciliadora.regra.models.apoio;

import br.com.sankhya.bh.conciliadora.api.controllers.PagamentoAPIController;
import br.com.sankhya.bh.conciliadora.regra.commons.ChainResponsability;
import br.com.sankhya.bh.conciliadora.regra.commons.interfaces.RegraPagamento;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.ConciliacaoPojo;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.PaginacaoPojo;
import com.google.gson.JsonElement;

import java.util.HashMap;

public class BuscaPagamento extends ChainResponsability implements RegraPagamento {

    @Override
    public boolean run(ConciliacaoPojo conciliacaoPojo) throws Exception {
        buscar(conciliacaoPojo);
        runNext(conciliacaoPojo);
        return true;
    }

    @Override
    public void buscar(ConciliacaoPojo conciliacaoPojo) throws Exception {

        JsonElement response = PagamentoAPIController.buscar(
            getFilters(conciliacaoPojo),
            getQuerys(conciliacaoPojo)
        );

        conciliacaoPojo.setPagamentoResponseBody(response);

    }

    private HashMap<String,String> getFilters(ConciliacaoPojo conciliacaoPojo){
        return conciliacaoPojo.getPagamentoPaginacaoFilter();
    }

    /**
     * Utiliza os dados de paginção já calculados, para filtrar a quantidade deregistros desejados na API
     * @param conciliacaoPojo Objeto para transportar dados entre os metódos
     */
    private HashMap<String,String> getQuerys(ConciliacaoPojo conciliacaoPojo){
        PaginacaoPojo pgPojo = conciliacaoPojo.getPagamentoPaginacaoPojo();

        HashMap<String,String> querys = new HashMap<>();
        querys.put("$top", String.format(" = %s", pgPojo.getTopAtual()));
        querys.put("$skip",String.format(" = %s", pgPojo.getSkipAtual()));

        return querys;
    }

}
