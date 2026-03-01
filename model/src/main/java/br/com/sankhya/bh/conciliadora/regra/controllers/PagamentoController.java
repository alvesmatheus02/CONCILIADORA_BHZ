package br.com.sankhya.bh.conciliadora.regra.controllers;

import br.com.sankhya.bh.conciliadora.regra.services.PagamentoService;
import br.com.sankhya.studio.annotations.Controller;
import br.com.sankhya.studio.annotations.enums.EJBTransactionType;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;

@Controller(serviceName = "bhConcPagamentoSP",transactionType = EJBTransactionType.Supports)
public class PagamentoController {

    public static final String SELECIONE_APENAS_1_REGISTRO = "Selecione apenas 1 registro.";
    public static final String RETORNO_USUARIO = "Processado. Verifique a aba de Pagamentos e/ou Logger.";

    public String buscarPagamentos(String tid,String nsu,String dt, String est, BigDecimal codEmp, BigDecimal codParc)  {

        Timestamp dataStr = Timestamp.from(Instant.parse(dt));
        PagamentoService pagamentoService = new PagamentoService(est, codEmp, codParc);
        try {
            pagamentoService.buscar(dataStr, nsu, tid);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return RETORNO_USUARIO;
    }
}
