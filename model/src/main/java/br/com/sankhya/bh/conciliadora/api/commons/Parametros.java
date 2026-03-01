package br.com.sankhya.bh.conciliadora.api.commons;

import br.com.lugh.dao.MGEParameters;

public class Parametros {

    public static String groupName = "conciliadora";

    public static String getUrlEnvioVenda(){
        return MGEParameters.requiredAsString(
            groupName,
            "br.com.sankhya.bh.conciliadora.urlvenda"
        );
    }

    public static String getParamHostEnvioVenda(){
        return MGEParameters.requiredAsString(
            groupName,
            "br.com.sankhya.bh.conciliadora.hostvenda"
        );
    }

    public static String getParamSoapActionEnvioVenda(){
        return MGEParameters.requiredAsString(
            groupName,
            "br.com.sankhya.bh.conciliadora.soapvenda"
        );
    }

    public static String getParamTokenApi(){
        return MGEParameters.requiredAsString(
            groupName,
            "br.com.sankhya.bh.conciliadora.tokenapi"
        );
    }

    public static Boolean getParamFilrarEstabelecimentoRetornos(){
        return MGEParameters.requiredAsBoolean(
            groupName,
            "br.com.sankhya.bh.conciliadora.filtrarestabelecimento"
        );
    }
}
