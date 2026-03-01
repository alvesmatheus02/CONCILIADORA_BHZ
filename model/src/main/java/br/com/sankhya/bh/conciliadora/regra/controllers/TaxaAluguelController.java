package br.com.sankhya.bh.conciliadora.regra.controllers;

import br.com.sankhya.bh.conciliadora.regra.services.TaxaAluguelService;
import br.com.sankhya.studio.annotations.Controller;
import br.com.sankhya.studio.annotations.enums.EJBTransactionType;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;

@Controller(serviceName = "bhConcTaxaAluguelSP",transactionType = EJBTransactionType.Supports)
public class TaxaAluguelController {

    public static final String RETORNO_USUARIO = "Processado. Verifique a aba de Pagamentos e/ou Logger.";

    public String buscarTaxas(String tid,String nsu,String dt, String est, BigDecimal codEmp, BigDecimal codParc)  {

        Timestamp dataStr = Timestamp.from(Instant.parse(dt));
        TaxaAluguelService taxaAluguelService = new TaxaAluguelService(est, codEmp, codParc);
        try {
            taxaAluguelService.buscar(dataStr, nsu, tid);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return RETORNO_USUARIO;
    }
}
