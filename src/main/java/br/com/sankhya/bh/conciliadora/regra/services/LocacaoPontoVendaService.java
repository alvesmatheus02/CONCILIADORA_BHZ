package br.com.sankhya.bh.conciliadora.regra.services;

import br.com.sankhya.bh.conciliadora.api.controllers.APIController;
import br.com.sankhya.bh.conciliadora.api.models.pojo.DadosPagamentos;
import br.com.sankhya.bh.conciliadora.api.models.pojo.Pagamentos;
import br.com.sankhya.bh.conciliadora.regra.commons.ChainResponsability;
import br.com.sankhya.bh.conciliadora.regra.commons.ConciliacaoFactory;
import br.com.sankhya.bh.conciliadora.regra.commons.GenericChainController;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.ConciliacaoPojo;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.ErroPojo;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.FeedBackPojo;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.PaginacaoPojo;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class LocacaoPontoVendaService extends GenericChainController {

    private final ConciliacaoPojo conciliacaoPojo;
    private ChainResponsability chainAluguelPontovenda;
    private ChainResponsability chainLogger;

    public LocacaoPontoVendaService(String est, BigDecimal codEmp, BigDecimal codParc) {
        super();
        this.conciliacaoPojo = new ConciliacaoPojo();
        this.conciliacaoPojo.setGeralNuEstabelecimento(est);
        this.conciliacaoPojo.setGeralCodEmp(codEmp);
        this.conciliacaoPojo.setGeralCodParcAdmin(codParc);
    }

    public void buscar(Timestamp dataInicial, Timestamp dataFinal) throws Exception {
        try {
            super.openTransaction();
            conciliacaoPojo.setGeralDtInicio(dataInicial);
            conciliacaoPojo.setGeralDtFim(dataFinal);
            processarVendasNaoEnviadas(conciliacaoPojo);
        }catch (Exception e){
            super.hnd.execWithTX(() -> processarErro(conciliacaoPojo, e));
            e.printStackTrace();
        }finally {
            super.closeTransaction();
        }
    }

    private void processarVendasNaoEnviadas(ConciliacaoPojo conciliacaoPojo) throws Exception {

        final PaginacaoPojo paginacaoPojo = getPaginacaoPojo(conciliacaoPojo);

        while (paginacaoPojo.next()){
            DadosPagamentos dadosPagamentos = APIController.buscarVendasNaoEnviadas(
                conciliacaoPojo.getGeralNuEstabelecimento(),
                conciliacaoPojo.getGeralDtInicio(),
                conciliacaoPojo.getGeralDtFim(),
                false
            );

            for (Pagamentos vendaNaoEnviada : dadosPagamentos.getValue()) {
                conciliacaoPojo.setVendasNaoEnviadasPojo(vendaNaoEnviada);
                try{
                    super.hnd.execWithTX( () -> processar(conciliacaoPojo) );
                }catch (Exception e){
                    super.hnd.execWithTX(() -> processarFalha(conciliacaoPojo, e));
                }
            }
        }



    }

    @NotNull
    private PaginacaoPojo getPaginacaoPojo(ConciliacaoPojo conciliacaoPojo) throws Exception {
        DadosPagamentos dadosPagamentos = APIController.buscarVendasNaoEnviadas(
            conciliacaoPojo.getGeralNuEstabelecimento(),
            conciliacaoPojo.getGeralDtInicio(),
            conciliacaoPojo.getGeralDtFim(),
            true
        );

        final PaginacaoPojo paginacaoPojo = new PaginacaoPojo();
        paginacaoPojo.setQtdRegistros(dadosPagamentos.getOdataCount());
        return paginacaoPojo;
    }

    private void processar(ConciliacaoPojo conciliacaoPojo) throws Exception {
        if(this.chainAluguelPontovenda == null){
            this.chainAluguelPontovenda = ConciliacaoFactory.getLocacaoPontoVenda();
            this.chainAluguelPontovenda
                .linkWith(obterCorrenteLogger());
        }
        this.chainAluguelPontovenda.run(conciliacaoPojo);
    }

    private void processarErro(ConciliacaoPojo conciliacaoPojo, Exception e) throws Exception {
        conciliacaoPojo.setGeralErro(new ErroPojo(e.getMessage(), e));
        obterCorrenteLogger().run(conciliacaoPojo);
    }

    private void processarFalha(ConciliacaoPojo conciliacaoPojo, Exception e) throws Exception {
        FeedBackPojo feedBackPojo = new FeedBackPojo().setFalha("Falha ao criar Aluguel Ponto de Venda.", e);
        conciliacaoPojo.setAluguelPontoVendaFeedBackPojo(feedBackPojo);
        obterCorrenteLogger().run(conciliacaoPojo);
    }

    private ChainResponsability obterCorrenteLogger() {
        if(this.chainLogger == null){
            this.chainLogger = ConciliacaoFactory.getLoggerAluguelPontoVenda();
        }
        return this.chainLogger;
    }

}

