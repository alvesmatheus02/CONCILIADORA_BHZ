package br.com.sankhya.bh.conciliadora.financeiro.listener;

import br.com.lugh.dao.MGEParameters;
import br.com.lughconsultoria.sankhyaw.services.boot.Listener;
import br.com.sankhya.jape.event.PersistenceEvent;
import br.com.sankhya.jape.event.PersistenceEventAdapter;
import br.com.sankhya.jape.vo.DynamicVO;
import br.com.sankhya.jape.wrapper.JapeFactory;
import br.com.sankhya.jape.wrapper.JapeWrapper;
import br.com.sankhya.modelcore.util.DynamicEntityNames;

import java.math.BigDecimal;

@Listener(instanceNames = "Financeiro")
public class ValidaTipoTituloEvento extends PersistenceEventAdapter {
    private final JapeWrapper tipoTituloDAO = JapeFactory.dao(DynamicEntityNames.TIPO_TITULO);
    private final JapeWrapper cabecalhoNotaDAO = JapeFactory.dao(DynamicEntityNames.CABECALHO_NOTA);

    private void atualizarParceiro(DynamicVO financeiroVO, DynamicVO tipoTituloVO) throws Exception {
        final BigDecimal nuNota = financeiroVO.asBigDecimal("NUNOTA");
        final DynamicVO cabecalhoNotaVO = cabecalhoNotaDAO.findByPK(nuNota);
        BigDecimal parcOrigem = cabecalhoNotaVO.asBigDecimal("CODPARC");
        BigDecimal parcAdm = tipoTituloVO.asBigDecimal("CODPARCTEF");
        financeiroVO.setProperty("BH_CODPARCORIG", parcOrigem);
        financeiroVO.setProperty("CODPARC", parcAdm);
    }

    @Override
    public void beforeInsert(PersistenceEvent event) throws Exception {
        String paramGroup = "conciliadora";
        String paramName = "br.com.sankhya.bh.conciliadora.financeiro.validatiptit";
        boolean parametroEstaAtivado = MGEParameters.requiredAsBoolean(paramGroup, paramName);
        if (parametroEstaAtivado) {
            DynamicVO financeiroVO = (DynamicVO) event.getVo();

            boolean ehReceita = financeiroVO.asBigDecimal("RECDESP").intValue() == 1;
            if(!ehReceita){
                return;
            }

            final boolean temNuNota = null != financeiroVO.asBigDecimal("NUNOTA");
            if(!temNuNota){
                return;
            }

            DynamicVO tipoTituloVO = tipoTituloDAO.findOne("this.CODTIPTIT = ? AND CODPARCTEF <> 0",
                financeiroVO.asBigDecimal("CODTIPTIT"));

            boolean existeParcAdmTipTitulo = tipoTituloVO != null;
            if (existeParcAdmTipTitulo) {
                atualizarParceiro(financeiroVO, tipoTituloVO);
            }
        }
    }
}
