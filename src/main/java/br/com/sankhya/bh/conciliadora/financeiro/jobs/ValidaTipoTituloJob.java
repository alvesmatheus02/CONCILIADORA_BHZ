package br.com.sankhya.bh.conciliadora.financeiro.jobs;

import br.com.lugh.dao.MGEParameters;
import br.com.lughconsultoria.sankhyaw.services.boot.LocalController;
import br.com.lughconsultoria.sankhyaw.services.boot.OnTime;
import br.com.lughconsultoria.sankhyaw.services.ejb2.annotations.EJB2TransactionType;
import br.com.sankhya.bh.conciliadora.financeiro.model.ParceiroAdministrador;
import br.com.sankhya.bh.conciliadora.regra.commons.Constantes;
import br.com.sankhya.bh.conciliadora.regra.dao.GenericDAO;
import br.com.sankhya.jape.core.JapeSession;
import br.com.sankhya.jape.util.JapeSessionContext;
import br.com.sankhya.modelcore.auth.AuthenticationInfo;

import java.math.BigDecimal;

@LocalController(serviceName = "bhConcCorrigeParceirosJob",
    transactionType = EJB2TransactionType.Supports,
    frequencyModule = "conciliadora",
    frequencyParam = "br.com.sankhya.bh.conciliadora.cronjobcorrigeparceiro")
public class ValidaTipoTituloJob {

    @OnTime
    public void onTime() {
        JapeSession.SessionHandle hnd = null;
        try{
            openTransaction(hnd);
            String paramGroup = "conciliadora";
            String paramName = "br.com.sankhya.bh.conciliadora.financeiro.validatiptit";
            boolean corrigirTipoTitulo = MGEParameters.requiredAsBoolean(paramGroup, paramName);
            if(corrigirTipoTitulo){
                new ParceiroAdministrador().corrigirFinanceiros();
            }
        }catch (Exception e){
            throw new IllegalStateException(e.getMessage(), e);
        }finally {
            closeTransaction(hnd);
        }
    }

    private void openTransaction(JapeSession.SessionHandle hnd) throws Exception {
        hnd = JapeSession.open();
        BigDecimal userID = Constantes.getCodUsuPadraoParaOsJobs();
        JapeSession.putProperty("usuario_logado", userID);
        JapeSessionContext.putProperty("usuario_logado", userID);

        AuthenticationInfo auth = new AuthenticationInfo("CONJOB", userID, BigDecimal.ZERO, 1);
        auth.makeCurrent();

        hnd.setFindersMaxRows(500);

        GenericDAO.openNativeSql();
    }

    private void closeTransaction(JapeSession.SessionHandle hnd) {
        JapeSession.close(hnd);
        GenericDAO.closeNativeSql();
    }
}
