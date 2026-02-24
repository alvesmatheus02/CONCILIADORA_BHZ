package br.com.sankhya.bh.conciliadora.api.commons.interfaces;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface Vendas {

    @Headers(
        {
            "Content-Type: text/xml",
            "Cache-Control: no-cache"
        }
    )
    @POST("WSConciliadoraCliente/WSCACliente.svc")
    Call<String> enviarVendas(@Body String xmlVenda);
}
