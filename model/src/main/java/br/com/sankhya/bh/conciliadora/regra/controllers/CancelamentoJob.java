package br.com.sankhya.bh.conciliadora.regra.controllers;

import br.com.lugh.dao.MGEParameters;
import br.com.sankhya.bh.conciliadora.regra.commons.Constantes;
import br.com.sankhya.bh.conciliadora.regra.commons.EntityNames;
import br.com.sankhya.bh.conciliadora.regra.controllers.pojo.EstabelecimentoPojo;
import br.com.sankhya.bh.conciliadora.regra.controllers.pojo.EstabelecimentoPojoKt;
import br.com.sankhya.bh.conciliadora.regra.dao.GenericDAO;
import br.com.sankhya.bh.conciliadora.regra.services.CancelamentoService;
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
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Job(serviceName = "bhConcCancelamentoJob",transactionType = EJBTransactionType.Supports)
public class CancelamentoJob extends IJob {

    @Override
    public void onSchedule() {
        try {
            if(!Constantes.ehParaBuscarCancelamentos()) return;

            final BigDecimal diasRetroacao = Constantes.getDiasRetroacaoBuscaAPI();
            List<EstabelecimentoPojo> ests = new ArrayList<>();
            carregarEstabelecimentosAtivos(ests);
            for (EstabelecimentoPojo estVO : ests) {
                CancelamentoService cancelamentoService = new CancelamentoService(
                    estVO.getEstabelecimento(),
                    estVO.getCodEmp(),
                    estVO.getCodParcAdmin()
                );
                cancelamentoService.buscar(TimeStampUtils.retroagirDiasAHoje(diasRetroacao.intValue()), null, null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    @Override
    public String getScheduleConfig() {
        return new MGEParameters("conciliadora")
            .asString("br.com.sankhya.bh.conciliadora.cronjobcancelamento");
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
        } finally {
            closeTransaction();
        }
    }

    protected JapeSession.SessionHandle hnd;

    protected void openTransaction() throws Exception {
        hnd = JapeSession.open();
        BigDecimal userID = Constantes.getCodUsuPadraoParaOsJobs();
        JapeSession.putProperty("usuario_logado", userID);
        JapeSessionContext.putProperty("usuario_logado", userID);

        AuthenticationInfo auth = new AuthenticationInfo("CONJOB", userID, BigDecimal.ZERO, 1);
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
