package br.com.sankhya.bh.conciliadora.api.models;

import br.com.sankhya.bh.conciliadora.api.commons.Mensagens;
import br.com.sankhya.bh.conciliadora.api.commons.Parametros;
import br.com.sankhya.bh.conciliadora.api.commons.interfaces.RetornosAPII;
import br.com.sankhya.bh.conciliadora.api.models.pojo.DadosPagamentos;
import br.com.sankhya.bh.conciliadora.api.models.pojo.DadosVendaSistema;
import br.com.sankhya.bh.conciliadora.utils.TimeStampUtils;
import br.com.sankhya.bh.http.RetrofitHttpBuilder;
import okhttp3.Interceptor;
import okhttp3.logging.HttpLoggingInterceptor;
import org.jetbrains.annotations.NotNull;
import retrofit2.Response;

import java.io.IOException;
import java.sql.Timestamp;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

public class RetornoAPI {

    private final RetrofitHttpBuilder httpBuilder;
    private final String URI = "https://api.conciliadora.com.br";

    public RetornoAPI() {
        HashMap<String,String> headers = new HashMap<>();
        headers.put("Authorization", Parametros.getParamTokenApi());
        headers.put("Content-Type", "application/json");
        headers.put("Cache-Control", "no-cache");

        this.httpBuilder = new RetrofitHttpBuilder(
            URI,
            headers,
            "Retorno - Conciliadora.",
            false,
            null,
            getInterceptors()
        );
    }

    public DadosPagamentos buscarVendasNaoEnviadas(String estabelecimento,
                                                   Timestamp dataInicial, Timestamp dataFinal, boolean paginar) throws IOException {
        StringBuilder filter = new StringBuilder();

        filter.append("Estabelecimento eq '").append(estabelecimento).append("'");
        filter.append(" AND ");
        filter.append("DataVenda ge ").append(TimeStampUtils.formataYYYYMMDD(dataInicial));
        filter.append(" AND ");
        filter.append("DataVenda le ").append(TimeStampUtils.formataYYYYMMDD(dataFinal));

        final RetornosAPII api = this.httpBuilder.getApi(RetornosAPII.class);
        final Response<DadosPagamentos> response = api
            .consultaVendaNaoEnviada(filter.toString(), paginar).execute();

        if(!response.isSuccessful() || response.body() == null)
            throw new IllegalStateException(Mensagens.MSG_RESPOSTA_WS_INVALIDA);

        return response.body();

    }

    public DadosVendaSistema consultarConciliacaoSistema(Timestamp dataVenda, int nuFin) throws IOException {
         StringBuilder filter = new StringBuilder();
        filter.append("DataVenda eq ").append(TimeStampUtils.formataYYYYMMDD(dataVenda));
        filter.append(" AND ");
        filter.append("IdPagamento eq '").append(nuFin).append("'");

        final RetornosAPII api = this.httpBuilder.getApi(RetornosAPII.class);
        final Response<DadosVendaSistema> response = api
            .consultarConciliacaoSistema(filter.toString(), false)
            .execute();

        if(!response.isSuccessful() || response.body() == null)
            throw new IllegalStateException(Mensagens.MSG_RESPOSTA_WS_INVALIDA);

        return response.body();
    }

    @NotNull
    private List<Interceptor> getInterceptors() {
        HttpLoggingInterceptor httpLoggingInterceptor = new HttpLoggingInterceptor();
        httpLoggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        return Collections.singletonList(httpLoggingInterceptor);
    }
}
