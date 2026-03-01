package br.com.sankhya.bh.conciliadora.regra.controllers;

import br.com.lugh.dao.MGEParameters;
import br.com.sankhya.bh.conciliadora.regra.models.apoio.Logger;
import br.com.sankhya.bh.conciliadora.regra.models.apoio.LoggerCancelamento;
import br.com.sankhya.bh.conciliadora.regra.models.apoio.LoggerPagamento;
import br.com.sankhya.studio.annotations.Job;
import br.com.sankhya.studio.annotations.enums.EJBTransactionType;
import br.com.sankhya.studio.stereotypes.IJob;

import java.math.BigDecimal;

@Job(serviceName = "bhConcLoggerJob",transactionType = EJBTransactionType.Supports)
public class LoggerJob extends IJob {

    @Override
    public void onSchedule() {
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

    @Override
    public String getScheduleConfig() {
        return new MGEParameters("conciliadora")
            .asString("br.com.sankhya.bh.conciliadora.cronlimpalog");
    }

}


