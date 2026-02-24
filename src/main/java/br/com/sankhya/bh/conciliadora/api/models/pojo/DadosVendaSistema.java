package br.com.sankhya.bh.conciliadora.api.models.pojo;

import com.squareup.moshi.Json;

import java.util.Collections;
import java.util.List;

public class DadosVendaSistema {
    @Json(name = "@odata.count")
    private Integer odataCount;

    @Json(name = "@odata.context")
    private String odataContext;

    @Json(name = "value")
    private final List<VendaSistema> vendasEnviadas = Collections.emptyList();

    public Integer getOdataCount() {
        return odataCount;
    }

    public String getOdataContext() {
        return odataContext;
    }

    public List<VendaSistema> getVendasEnviadas() {
        return vendasEnviadas;
    }

}

