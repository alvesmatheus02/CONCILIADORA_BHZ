package br.com.sankhya.bh.conciliadora.api.models;

import br.com.sankhya.bh.conciliadora.api.commons.Mensagens;
import br.com.sankhya.bh.conciliadora.api.commons.Parametros;
import br.com.sankhya.bh.conciliadora.api.helpers.RESTHelper;
import br.com.sankhya.bh.conciliadora.utils.JSONUtils;
import com.google.gson.JsonElement;
import okhttp3.Response;

import java.util.HashMap;

public class PagamentoAPI {

    private final String URI = "https://api.conciliadora.com.br/api/ConsultaPagamento";
    private final String URI_CANCELAMENTOS = "https://api.conciliadora.com.br/api/CancelamentoVenda";

    private final RESTHelper restHelper;

    private String responseBody;

    public PagamentoAPI(){
        this.restHelper = new RESTHelper();
    }

    private void buscar(String uri, HashMap<String,String> filterMap, HashMap<String,String> queryMap) throws Exception {

        HashMap<String,String> headers;
        Response response;

        headers = new HashMap<>();
        headers.put("Authorization", Parametros.getParamTokenApi());
        headers.put("Content-Type", "application/json");
        headers.put("Cache-Control", "no-cache");

        response = restHelper.get(
            uri,
            headers,
            filterMap,
            queryMap
        );

        if(response.body() == null)
            throw new IllegalStateException(Mensagens.MSG_RESPOSTA_WS_INVALIDA);

        responseBody = response.body().string();

    }

    public void buscarPagamentos(HashMap<String,String> filterMap, HashMap<String,String> queryMap) throws Exception {
        buscar(URI, filterMap, queryMap);
    }

    public void buscarCancelamentos(HashMap<String,String> filterMap, HashMap<String,String> queryMap) throws Exception {
        buscar(URI_CANCELAMENTOS, filterMap, queryMap);
    }

    public JsonElement getResponseBody() throws Exception {
        return JSONUtils.convertStringToJSON(responseBody);
    }
}
