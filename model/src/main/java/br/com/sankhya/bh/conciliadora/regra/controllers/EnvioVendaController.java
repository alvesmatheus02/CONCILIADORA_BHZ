package br.com.sankhya.bh.conciliadora.regra.controllers;

import br.com.sankhya.bh.conciliadora.regra.controllers.pojo.EnvioVendasPojo;
import br.com.sankhya.bh.conciliadora.regra.controllers.pojo.EstabelecimentoPojo;
import br.com.sankhya.bh.conciliadora.regra.services.EnvioVendaService;
import br.com.sankhya.bh.conciliadora.utils.TimeStampUtils;
import br.com.sankhya.studio.annotations.Controller;
import br.com.sankhya.studio.annotations.enums.EJBTransactionType;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

@Controller(serviceName = "bhConcEnvioVendaSP",transactionType = EJBTransactionType.Supports)
public class EnvioVendaController {

    public static final String RETORNO_USUARIO = "Processado. Verifique a aba de Vendas e/ou Logger.";

    public String enviarVendas(EnvioVendasPojo envioVendasPojo) {

        LocalDate dtIni = Instant
            .parse(envioVendasPojo.getDtIni())
            .atZone(ZoneId.systemDefault())
            .toLocalDate();

        LocalDate dtFin = envioVendasPojo.getDtFin() != null
            ? Instant.parse(envioVendasPojo.getDtFin())
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            : dtIni;

        for (EstabelecimentoPojo estabelecimento : envioVendasPojo.getEstabelecimentos()) {

            LocalDate dataAtual = dtIni;

            while (!dataAtual.isAfter(dtFin)) {

                EnvioVendaService envioVendaService = new EnvioVendaService(
                    estabelecimento.getEstabelecimento(),
                    estabelecimento.getCodEmp(),
                    estabelecimento.getCodParcAdmin()
                );

                try {
                    Timestamp ts = Timestamp.valueOf(dataAtual.atStartOfDay());
                    envioVendaService.enviar(ts);
                } catch (Exception e) {
                    e.printStackTrace();
                }

                dataAtual = dataAtual.plusDays(1);
            }
        }

        return RETORNO_USUARIO;
    }


}
