package br.com.sankhya.bh.conciliadora.api.models.pojo;

import com.squareup.moshi.Json;

import java.util.List;

public class DadosPagamentos {
    @Json(name = "@odata.count")
    private Integer odataCount;

    @Json(name = "@odata.context")
    private String odataContext;

    @Json(name = "value")
    private List<Pagamentos> pagamentos;

    public Integer getOdataCount() {
        return odataCount;
    }

    public String getOdataContext() {
        return odataContext;
    }

    public List<Pagamentos> getValue() {
        return pagamentos;
    }

}

