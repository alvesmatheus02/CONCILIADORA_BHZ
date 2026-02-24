package br.com.sankhya.bh.conciliadora.api.models;

import br.com.sankhya.bh.conciliadora.api.commons.Mensagens;
import br.com.sankhya.bh.conciliadora.api.commons.Parametros;
import br.com.sankhya.bh.conciliadora.api.commons.interfaces.Vendas;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.VendasPojo;
import br.com.sankhya.bh.http.RetrofitHttpBuilder;
import retrofit2.Call;
import retrofit2.Response;

import java.util.HashMap;

public class VendaAPI {

    private final VendasPojo vendasPojo;

    private String responseBody;

    public VendaAPI(VendasPojo vendasPojo){
        this.vendasPojo = vendasPojo;
    }

    public void enviar() throws Exception {

        HashMap<String,String> headers = new HashMap<>();
        headers.put("Host", Parametros.getParamHostEnvioVenda());
        headers.put("SOAPAction", Parametros.getParamSoapActionEnvioVenda());

        final RetrofitHttpBuilder httpBuilder = new RetrofitHttpBuilder(
            Parametros.getUrlEnvioVenda(),
            headers,
            "Conciliadora Vendas",
            true);

        final Vendas wsVendas = httpBuilder.getApi(Vendas.class);

        final Call<String> request = wsVendas.enviarVendas(vendasPojo.toXmlString());

        final Response<String> response = request.execute();

        if(response.isSuccessful() && response.body() != null){
            responseBody = response.body();
        }else{
            if(response.body() == null)
                throw new IllegalStateException(Mensagens.MSG_RESPOSTA_WS_INVALIDA);
        }
    }

    public String getResponseBody(){
        return responseBody;
    }

}
