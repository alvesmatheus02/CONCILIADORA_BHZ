package br.com.sankhya.bh.conciliadora.utils;

import br.com.sankhya.bh.conciliadora.regra.models.pojo.CancelamentoPojo;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

public class JSONUtils {

    public static JsonElement convertStringToJSON(String jsonStr) throws Exception {
        return new JsonParser().parse(jsonStr);
    }

    public static <T> T fromJson(String jsonStr, Class<T> classOfT) throws Exception {
        return new Gson().fromJson(jsonStr, classOfT);
    }

    public static void main(String[] args) throws Exception {
        String teste ="{\"Id\":2394155027,\"RefoId\":13947,\"Empresa\":\"Matriz 0149\",\"AdqId\":36,\"Adquirente\":\"Safra Pay\",\"DataVenda\":\"2021-06-18\",\"DataPagto\":\"2021-07-14\",\"DataCancelamento\":\"2021-07-14\",\"CodigoProduto\":6,\"Produto\":\"MASTER PARCELADO\",\"Autorizacao\":\"083293\",\"Nsu\":\"22013076675\",\"Tid\":null,\"Terminal\":\"19261355\",\"ResumoVenda\":null,\"ValorBruto\":-109.60,\"Taxa\":1.50,\"OutrasDespesas\":0.000000,\"ValorLiquido\":-107.960000,\"Estabelecimento\":\"017281973000149\",\"Cartao\":\"000530033******2680\",\"NumParcela\":0,\"TotalParcelas\":0,\"Banco\":422,\"Agencia\":\"162\",\"Conta\":\"5818545\",\"Motivo\":\"Cancelamento\"}";
        CancelamentoPojo teste2 = JSONUtils.fromJson(teste, CancelamentoPojo.class);

        System.out.println(teste2);

    }
}
