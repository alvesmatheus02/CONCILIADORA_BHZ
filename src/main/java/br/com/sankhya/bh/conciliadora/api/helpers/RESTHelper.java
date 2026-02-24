package br.com.sankhya.bh.conciliadora.api.helpers;

import okhttp3.*;
import sun.reflect.generics.reflectiveObjects.NotImplementedException;

import java.io.IOException;
import java.util.HashMap;
import java.util.concurrent.TimeUnit;

public class RESTHelper {

    private OkHttpClient client;
    private MediaType mediaType;

    public Response post(String uriSemQuery, HashMap<String,String> headersMap, String body) throws IOException {
        throw new NotImplementedException();
    }

    public Response get(String uriSemQuery, HashMap<String,String> headersMap, HashMap<String,String> filterMap, HashMap<String,String> queryMap) throws IOException {
        Headers.Builder headers = new Headers.Builder();
        headersMap.forEach(headers::add);
        return get(uriSemQuery,headers.build(),filterMap, queryMap);
    }

    public Response get(String uriSemQuery, HashMap<String,String> headersMap, HashMap<String,String> filterMap) throws IOException {
        Headers.Builder headers = new Headers.Builder();
        headersMap.forEach(headers::add);
        return get(uriSemQuery,headers.build(),filterMap, new HashMap());
    }

    private Response get(String uri, Headers headers,HashMap<String,String> filterMap, HashMap<String,String> queryMap) throws IOException {

        client = new OkHttpClient()
            .newBuilder()
            .callTimeout(300, TimeUnit.SECONDS)
            .readTimeout(300, TimeUnit.SECONDS)
            .connectTimeout(300, TimeUnit.SECONDS)
            .writeTimeout(300, TimeUnit.SECONDS)
            .build();

        mediaType = MediaType.parse("application/json");

        boolean temFilter = filterMap.size() > 0;

        uri = String.format("%s%s%s",uri, toFilterString(filterMap), toQueryString(temFilter, queryMap));

        Request request = new Request.Builder()
            .url(uri)
            .method("GET", null)
            .headers(headers)
            .build();

        return client.newCall(request).execute();

    }

    private String toFilterString(HashMap<String,String> filterMap){
        StringBuilder filterString = new StringBuilder("?$filter= ");
        filterMap.forEach((chave, valor) ->
            filterString
                .append(chave).append(" ")
                .append(valor).append(" ")
                .append("AND").append(" ")
        );
        filterString.append("1 eq 1");
        return filterString.toString();
    }

    private String toQueryString(boolean temFilter,HashMap<String,String> queryMap){

        StringBuilder queryString;

        queryString = new StringBuilder(temFilter ? "&" : "");

        queryMap.forEach((chave, valor) ->
            queryString
                .append(chave.replaceAll("\\s",""))
                .append(valor.replaceAll("\\s",""))
                .append("&")
        );
        queryString.append("1=1");

        return queryString.toString();
    }
}
