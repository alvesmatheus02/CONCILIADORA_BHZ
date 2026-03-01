package br.com.sankhya.bh.conciliadora.regra.controllers;

import br.com.lugh.dao.MGEParameters;
import br.com.sankhya.bh.conciliadora.regra.commons.Constantes;
import br.com.sankhya.bh.conciliadora.regra.commons.EntityNames;
import br.com.sankhya.bh.conciliadora.regra.controllers.pojo.EstabelecimentoPojo;
import br.com.sankhya.bh.conciliadora.regra.dao.GenericDAO;
import br.com.sankhya.bh.conciliadora.regra.services.PagamentoService;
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
import java.sql.Timestamp;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Job(serviceName = "bhConcEnvioPagamentoJob", transactionType = EJBTransactionType.Supports)
public class PagamentoJob extends IJob {

    @Override
    public void onSchedule() {
        try {
            if (!Constantes.ehParaBuscarPagamentos()) return;
            Thread.sleep(Duration.ofMinutes(1).toMillis());
            final BigDecimal diasRetroacao = Constantes.getDiasRetroacaoBuscaAPI();
            List<EstabelecimentoPojo> ests = new ArrayList<>();
            carregarEstabelecimentosAtivos(ests);
            for (EstabelecimentoPojo estVO : ests) {
                Timestamp dtRetroacao;
                if (estVO.getDtultPag() == null) {
                    dtRetroacao = TimeStampUtils.retroagirDiasAHoje(diasRetroacao.intValue());
                } else {
                    dtRetroacao = TimeStampUtils.somaDia(estVO.getDtultPag());
                }
                if (dtRetroacao.compareTo(TimeStampUtils.retroagirDiasAHoje(diasRetroacao.intValue())) <= 0) {
                    PagamentoService pagamentoService = new PagamentoService(
                        estVO.getEstabelecimento(),
                        estVO.getCodEmp(),
                        estVO.getCodParcAdmin()
                    );
                    pagamentoService.buscar(dtRetroacao, null, null);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    @Override
    public String getScheduleConfig() {
        return new MGEParameters("conciliadora")
            .asString("br.com.sankhya.bh.conciliadora.cronjobpagamento");
    }

    private void carregarEstabelecimentosAtivos(List<EstabelecimentoPojo> ests) {
        try {
            openTransaction();
            Collection<DynamicVO> estsVOs = JapeFactory.dao(EntityNames.AD_ESTABELECIMENTO).find(" nullValue(ATIVO,'N') = 'S' ");
            for (DynamicVO estVO : estsVOs)
                ests.add(new EstabelecimentoPojo(estVO.asString("ESTABELECIMENTO"), estVO.asBigDecimalOrZero("CODEMP"), estVO.asBigDecimalOrZero("CODPARCADMIN"), estVO.asTimestamp("DTULTPAG")));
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
