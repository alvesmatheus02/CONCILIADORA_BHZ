package br.com.sankhya.bh.conciliadora.regra.controllers;

import br.com.lughconsultoria.sankhyaw.services.boot.RemoteController;
import br.com.lughconsultoria.sankhyaw.services.ejb2.annotations.EJB2TransactionType;
import br.com.sankhya.bh.conciliadora.regra.services.PagamentoService;

import java.math.BigDecimal;
import java.sql.Timestamp;

@RemoteController(serviceName = "bhConcPagamento",transactionType = EJB2TransactionType.Supports)
public class PagamentoController {

    public static final String SELECIONE_APENAS_1_REGISTRO = "Selecione apenas 1 registro.";
    public static final String RETORNO_USUARIO = "Processado. Verifique a aba de Pagamentos e/ou Logger.";

    public String buscarPagamentos(String tid,String nsu,Timestamp dt, String est, BigDecimal codEmp, BigDecimal codParc)  {


        PagamentoService pagamentoService = new PagamentoService(est, codEmp, codParc);
        try {
            pagamentoService.buscar(dt, nsu, tid);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return RETORNO_USUARIO;
    }
}
