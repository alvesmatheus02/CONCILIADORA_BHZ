package br.com.sankhya.bh.conciliadora.regra.controllers;

import br.com.lughconsultoria.sankhyaw.services.boot.RemoteController;
import br.com.lughconsultoria.sankhyaw.services.ejb2.annotations.EJB2TransactionType;
import br.com.sankhya.bh.conciliadora.regra.services.LocacaoPontoVendaService;

import java.math.BigDecimal;
import java.sql.Timestamp;

@RemoteController(serviceName = "bhConcLocacaoPV",transactionType = EJB2TransactionType.Supports)
public class LocacaoPontoVendaController {

    public static final String RETORNO_USUARIO = "Processado. Verifique a aba de Pagamentos e/ou Logger.";

    public String buscarLocacaoPontoVenda(String est, BigDecimal codEmp, BigDecimal codParc,
                                          Timestamp dataInicial, Timestamp dataFinal)  {

        LocacaoPontoVendaService locacaoPontoVendaService = new LocacaoPontoVendaService(est, codEmp, codParc);
        try {
            locacaoPontoVendaService.buscar(dataInicial, dataFinal);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return RETORNO_USUARIO;
    }
}
