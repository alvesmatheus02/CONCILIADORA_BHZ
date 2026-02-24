package br.com.sankhya.bh.conciliadora.api.controllers;

import br.com.sankhya.bh.conciliadora.api.commons.Parametros;
import br.com.sankhya.bh.conciliadora.api.models.PagamentoAPI;
import com.google.gson.JsonElement;

import java.util.HashMap;

public class PagamentoAPIController {
    public static JsonElement buscar(HashMap<String,String> filterMap, HashMap<String,String> queryMap) throws Exception {
        PagamentoAPI pagamentoAPI = new PagamentoAPI();
        Boolean filtrarEstabelecimento = Parametros.getParamFilrarEstabelecimentoRetornos();
        if(!filtrarEstabelecimento){
            filterMap.remove("Estabelecimento");
        }
        pagamentoAPI.buscarPagamentos(filterMap,queryMap);
        return pagamentoAPI.getResponseBody();
    }
}
