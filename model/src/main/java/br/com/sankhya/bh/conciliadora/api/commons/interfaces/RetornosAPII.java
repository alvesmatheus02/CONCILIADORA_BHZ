package br.com.sankhya.bh.conciliadora.api.commons.interfaces;

import br.com.sankhya.bh.conciliadora.api.models.pojo.DadosPagamentos;
import br.com.sankhya.bh.conciliadora.api.models.pojo.DadosVendaSistema;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface RetornosAPII {

    @GET("api/ConsultaVendaNaoEnviada/")
    Call<DadosPagamentos> consultaVendaNaoEnviada(@Query("$filter") String filter,
                                                  @Query("$count") boolean count);
    @GET("api/ConsultaConciliacaoSistema/")
    Call<DadosVendaSistema> consultarConciliacaoSistema(@Query("$filter") String filter,
                                                        @Query("$count") boolean count);

}
