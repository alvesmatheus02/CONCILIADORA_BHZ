package br.com.sankhya.bh.conciliadora.regra.controllers;

import br.com.lughconsultoria.sankhyaw.services.boot.RemoteController;
import br.com.lughconsultoria.sankhyaw.services.ejb2.annotations.EJB2TransactionType;
import br.com.sankhya.bh.conciliadora.regra.controllers.pojo.EnvioVendasPojo;
import br.com.sankhya.bh.conciliadora.regra.controllers.pojo.EstabelecimentoPojo;
import br.com.sankhya.bh.conciliadora.regra.services.EnvioVendaService;
import br.com.sankhya.bh.conciliadora.utils.TimeStampUtils;

@RemoteController(serviceName = "bhConcEnvioVenda",transactionType = EJB2TransactionType.Supports)
public class EnvioVendaController {

    public static final String RETORNO_USUARIO = "Processado. Verifique a aba de Vendas e/ou Logger.";

    public String enviarVendas(EnvioVendasPojo envioVendasPojo)  {
        if (envioVendasPojo.getDtFin() == null){
            envioVendasPojo.setDtFin(envioVendasPojo.getDtIni());
        }
        for (EstabelecimentoPojo estabelecimento : envioVendasPojo.getEstabelecimentos()) {
            while (envioVendasPojo.getDtIni().compareTo(envioVendasPojo.getDtFin()) <= 0) {
                EnvioVendaService envioVendaService = new EnvioVendaService(
                    estabelecimento.getEstabelecimento(),
                    estabelecimento.getCodEmp(),
                    estabelecimento.getCodParcAdmin()
                );
                try {
                    envioVendaService.enviar(envioVendasPojo.getDtIni());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                envioVendasPojo.setDtIni(TimeStampUtils.somaDia(envioVendasPojo.getDtIni()));
            }

        }

        return RETORNO_USUARIO;
    }


}
