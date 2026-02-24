package br.com.sankhya.bh.conciliadora.regra.controllers;

import br.com.lughconsultoria.sankhyaw.services.boot.RemoteController;
import br.com.lughconsultoria.sankhyaw.services.ejb2.annotations.EJB2TransactionType;
import br.com.sankhya.bh.conciliadora.regra.services.TaxaAluguelService;

import java.math.BigDecimal;
import java.sql.Timestamp;

@RemoteController(serviceName = "bhConcTaxaAluguel",transactionType = EJB2TransactionType.Supports)
public class TaxaAluguelController {

    public static final String RETORNO_USUARIO = "Processado. Verifique a aba de Pagamentos e/ou Logger.";

    public String buscarTaxas(String tid,String nsu,Timestamp dt, String est, BigDecimal codEmp, BigDecimal codParc)  {

        TaxaAluguelService taxaAluguelService = new TaxaAluguelService(est, codEmp, codParc);
        try {
            taxaAluguelService.buscar(dt, nsu, tid);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return RETORNO_USUARIO;
    }
}
