package br.com.sankhya.bh.conciliadora.regra.controllers;

import br.com.sankhya.bh.conciliadora.regra.services.LocacaoPontoVendaService;
import br.com.sankhya.studio.annotations.Controller;
import br.com.sankhya.studio.annotations.enums.EJBTransactionType;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;

@Controller(serviceName = "bhConcLocacaoPvSP",transactionType = EJBTransactionType.Supports)
public class LocacaoPontoVendaController {

    public static final String RETORNO_USUARIO = "Processado. Verifique a aba de Pagamentos e/ou Logger.";

    public String buscarLocacaoPontoVenda(String est, BigDecimal codEmp, BigDecimal codParc,
                                          String dataInicial, String dataFinal)  {

        Timestamp dataIniStr = Timestamp.from(Instant.parse(dataInicial));
        Timestamp dataFinStr = Timestamp.from(Instant.parse(dataFinal));

        LocacaoPontoVendaService locacaoPontoVendaService = new LocacaoPontoVendaService(est, codEmp, codParc);
        try {
            locacaoPontoVendaService.buscar(dataIniStr, dataFinStr);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return RETORNO_USUARIO;
    }
}
