package br.com.sankhya.bh.conciliadora.regra.controllers;

import br.com.lugh.dao.MGEParameters;
import br.com.lughconsultoria.sankhyaw.services.boot.LocalController;
import br.com.lughconsultoria.sankhyaw.services.boot.OnTime;
import br.com.lughconsultoria.sankhyaw.services.ejb2.annotations.EJB2TransactionType;
import br.com.sankhya.bh.conciliadora.regra.models.apoio.Logger;
import br.com.sankhya.bh.conciliadora.regra.models.apoio.LoggerCancelamento;
import br.com.sankhya.bh.conciliadora.regra.models.apoio.LoggerPagamento;

import java.math.BigDecimal;

@LocalController(serviceName = "bhConcLoggerJob",transactionType = EJB2TransactionType.Supports,
    frequencyModule = "conciliadora", frequencyParam = "br.com.sankhya.bh.conciliadora.cronlimpalog")
public class LoggerJob {

    @OnTime
    public void onTime(){
        try{
            BigDecimal dias = MGEParameters.requiredAsBigDecimal(
                    "conciliadora", "br.com.sankhya.bh.conciliadora.diaslimpalog");

            Logger.limparLogsObsoletos(dias);
            LoggerPagamento.limparLogsObsoletos(dias);
            LoggerCancelamento.limparLogsObsoletos(dias);

        } catch (Exception e){
            e.printStackTrace();
        }
    }

}


