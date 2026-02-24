package br.com.sankhya.bh.conciliadora.regra.commons;

import br.com.sankhya.bh.conciliadora.regra.dao.GenericDAO;
import br.com.sankhya.jape.core.JapeSession;
import br.com.sankhya.jape.util.JapeSessionContext;
import br.com.sankhya.modelcore.auth.AuthenticationInfo;
import br.com.sankhya.modelcore.util.MGECoreParameter;

import java.math.BigDecimal;

public class GenericChainController {

    public static final BigDecimal codUsuLogado = getUsuarioLogado();

    protected JapeSession.SessionHandle hnd;

    protected void openTransaction(){
        hnd = JapeSession.open();
        BigDecimal userID =  getUsuarioLogado();
        JapeSession.putProperty("usuario_logado", userID);
        JapeSessionContext.putProperty("usuario_logado", userID);

        hnd.setFindersMaxRows(-1);
        hnd.setCanTimeout(false);

        GenericDAO.openNativeSql();
    }

    protected void closeTransaction(){
        JapeSession.close(hnd);
        GenericDAO.closeNativeSql();
    }

    public static BigDecimal getUsuarioLogado() {
        final AuthenticationInfo currentOrNull = AuthenticationInfo.getCurrentOrNull();
        if(currentOrNull != null) return currentOrNull.getUserID();
        try{
            return (BigDecimal) MGECoreParameter
                .getParameter("conciliadora", "br.com.sankhya.bh.conciliadora.codusupdr");
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }
}
