package br.com.sankhya.bh.conciliadora.api.controllers;

import br.com.sankhya.bh.conciliadora.api.models.PagamentoAPI;
import br.com.sankhya.bh.conciliadora.api.models.RetornoAPI;
import br.com.sankhya.bh.conciliadora.api.models.VendaAPI;
import br.com.sankhya.bh.conciliadora.api.models.pojo.DadosPagamentos;
import br.com.sankhya.bh.conciliadora.api.models.pojo.DadosVendaSistema;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.VendasPojo;
import com.google.gson.JsonElement;

import java.io.IOException;
import java.sql.Timestamp;
import java.util.HashMap;

public class APIController {

    public static String enviarVendas(VendasPojo vendasPojo) throws Exception {
        VendaAPI vendaAPI = new VendaAPI(vendasPojo);
        vendaAPI.enviar();
        return vendaAPI.getResponseBody();
    }

    public static JsonElement buscarCancelamentos(HashMap<String,String> filterMap, HashMap<String,String> queryMap) throws Exception {
        PagamentoAPI cancelamentoAPI = new PagamentoAPI();
        cancelamentoAPI.buscarCancelamentos(filterMap, queryMap);
        return cancelamentoAPI.getResponseBody();
    }

    public static DadosPagamentos buscarVendasNaoEnviadas(String estabelecimento, Timestamp dataInicial,
                                                          Timestamp dataFinal, boolean obterDadosPaginacao) throws Exception {
        RetornoAPI retornoAPI = new RetornoAPI();
        return retornoAPI.buscarVendasNaoEnviadas(estabelecimento, dataInicial, dataFinal, obterDadosPaginacao);
    }

    public static DadosVendaSistema consultarConciliacaoSistema(Timestamp dtNeg, int nuFin) throws IOException {
        RetornoAPI retornoAPI = new RetornoAPI();
        return retornoAPI.consultarConciliacaoSistema(dtNeg, nuFin);
    }
}
