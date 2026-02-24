package br.com.sankhya.bh.conciliadora.financeiro.actions;


import br.com.lughconsultoria.sankhyaw.services.boot.BotaoAcao;
import br.com.lughconsultoria.sankhyaw.services.boot.enums.BotaoControlaAcesso;
import br.com.lughconsultoria.sankhyaw.services.boot.enums.BotaoRefresh;
import br.com.lughconsultoria.sankhyaw.services.boot.enums.BotaoTransacao;
import br.com.sankhya.bh.conciliadora.financeiro.model.StatusConciliacao;
import br.com.sankhya.bh.conciliadora.regra.dao.GenericDAO;
import br.com.sankhya.extensions.actionbutton.AcaoRotinaJava;
import br.com.sankhya.extensions.actionbutton.ContextoAcao;
import br.com.sankhya.extensions.actionbutton.Registro;
import com.sankhya.util.BigDecimalUtil;

import java.math.BigDecimal;
import java.time.Duration;

@BotaoAcao(
    descricao = "(Conciliadora) Consultar status concilia\u00e7\u00e3o",
    instancia = "Financeiro",
    controlaAcesso = BotaoControlaAcesso.SIM,
    modoRefresh = BotaoRefresh.SELECIONADOS,
    transacao = BotaoTransacao.AUTOMATICA
)
public class ConsultarStatusConciliacaoAcao implements AcaoRotinaJava {
    public static final String PROCESSAMENTO_FINALIZADO = "Processamento finalizado. \n %s financeiros atualizados.";

    @Override
    public void doAction(ContextoAcao contextoAcao) throws Exception {
        int iProcessados = 0;
        try {
            GenericDAO.openNativeSql();
            for (Registro linha : contextoAcao.getLinhas()) {
                iProcessados++;
                BigDecimal nuFin = BigDecimalUtil.getBigDecimal(linha.getCampo("NUFIN"));
                StatusConciliacao statusConciliacao = StatusConciliacao.fromNuFin(nuFin);
                statusConciliacao.getVendaNaConciliadoraPorNuFin()
                    .ifPresent(statusConciliacao::atualizarStatusNoFinanceiro);
                verificarSeDeveEsperarParaEvitarSobreCarga(iProcessados);
            }
        }finally {
            GenericDAO.closeNativeSql();
            contextoAcao.setMensagemRetorno(String.format(PROCESSAMENTO_FINALIZADO, iProcessados));
        }
    }

    private void verificarSeDeveEsperarParaEvitarSobreCarga(int i) throws InterruptedException {
        int limiteBuscaPorSegundo = 2;
        if(i % limiteBuscaPorSegundo == 0){
            Thread.sleep(Duration.ofSeconds(1).toMillis());
        }
    }

}
