package br.com.sankhya.bh.conciliadora.regra.controllers;

import br.com.lugh.dao.MGEParameters;
import br.com.sankhya.bh.conciliadora.regra.commons.Constantes;
import br.com.sankhya.bh.conciliadora.regra.commons.EntityNames;
import br.com.sankhya.bh.conciliadora.regra.controllers.pojo.EstabelecimentoPojo;
import br.com.sankhya.bh.conciliadora.regra.controllers.pojo.EstabelecimentoPojoKt;
import br.com.sankhya.bh.conciliadora.regra.dao.GenericDAO;
import br.com.sankhya.bh.conciliadora.regra.services.EnvioVendaService;
import br.com.sankhya.bh.conciliadora.utils.TimeStampUtils;
import br.com.sankhya.jape.core.JapeSession;
import br.com.sankhya.jape.util.JapeSessionContext;
import br.com.sankhya.jape.vo.DynamicVO;
import br.com.sankhya.jape.wrapper.JapeFactory;
import br.com.sankhya.modelcore.auth.AuthenticationInfo;
import br.com.sankhya.studio.annotations.Job;
import br.com.sankhya.studio.annotations.enums.EJBTransactionType;
import br.com.sankhya.studio.stereotypes.IJob;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Job(serviceName = "bhConcEnvioVendaJob", transactionType = EJBTransactionType.Supports)
public class EnvioVendaJob extends IJob {

    @Override
    public void onSchedule() {
        try {
            Thread.sleep(Duration.ofMinutes(1).toMillis());
            List<EstabelecimentoPojo> ests = new ArrayList<>();
            carregarEstabelecimentosAtivos(ests);
            for (EstabelecimentoPojo estVO : ests) {
                String estabelecimento = estVO.getEstabelecimento();
                BigDecimal codemp = estVO.getCodEmp();
                BigDecimal codparcadmin = estVO.getCodParcAdmin();
                new EnvioVendaService(estabelecimento, codemp, codparcadmin).enviar(TimeStampUtils.ontem());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public String getScheduleConfig() {
        return new MGEParameters("conciliadora")
            .asString("br.com.sankhya.bh.conciliadora.cronjobvenda");
    }

    private void carregarEstabelecimentosAtivos(List<EstabelecimentoPojo> ests) {
        try {
            openTransaction();
            Collection<DynamicVO> estsVOs = JapeFactory.dao(EntityNames.AD_ESTABELECIMENTO).find(" nullValue(ATIVO,'N') = 'S' ");
            for (DynamicVO estVO : estsVOs)
                ests.add(EstabelecimentoPojoKt.toEstabelecimentoPojo(estVO));
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }finally {
            closeTransaction();
        }
    }

    protected JapeSession.SessionHandle hnd;

    protected void openTransaction() throws Exception {
        hnd = JapeSession.open();
        BigDecimal userID = Constantes.getCodUsuPadraoParaOsJobs();
        JapeSession.putProperty("usuario_logado", userID);
        JapeSessionContext.putProperty("usuario_logado", userID);

        AuthenticationInfo auth = new AuthenticationInfo("SUP", BigDecimal.ZERO, BigDecimal.ZERO, 1);
        auth.makeCurrent();

        hnd.setFindersMaxRows(-1);
        hnd.setCanTimeout(false);

        GenericDAO.openNativeSql();
    }

    protected void closeTransaction() {
        JapeSession.close(hnd);
        GenericDAO.closeNativeSql();
    }

}
