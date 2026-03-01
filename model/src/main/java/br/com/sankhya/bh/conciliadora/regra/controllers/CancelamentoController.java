package br.com.sankhya.bh.conciliadora.regra.controllers;

import br.com.sankhya.bh.conciliadora.regra.services.CancelamentoService;
import br.com.sankhya.studio.annotations.Controller;
import br.com.sankhya.studio.annotations.enums.EJBTransactionType;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;

@Controller(serviceName = "bhConcCancelamentoSP", transactionType = EJBTransactionType.Supports)
public class CancelamentoController {

    public static final String SELECIONE_APENAS_1_REGISTRO = "Selecione apenas 1 registro.";
    public static final String RETORNO_USUARIO = "Processado. Verifique a aba de Pagamentos e/ou Logger.";

    public String buscarCancelamentos(String tid, String nsu, String dt, String est, BigDecimal codEmp, BigDecimal codParc)  {

        Timestamp dataStr = Timestamp.from(Instant.parse(dt));
        CancelamentoService cancelamentoService = new CancelamentoService(est, codEmp, codParc);
        try {
            cancelamentoService.buscar(dataStr, nsu, tid);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return RETORNO_USUARIO;

    }
}
