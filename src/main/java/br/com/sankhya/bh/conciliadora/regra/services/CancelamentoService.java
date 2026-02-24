package br.com.sankhya.bh.conciliadora.regra.services;

import br.com.sankhya.bh.conciliadora.regra.commons.ChainResponsability;
import br.com.sankhya.bh.conciliadora.regra.commons.ConciliacaoFactory;
import br.com.sankhya.bh.conciliadora.regra.commons.GenericChainController;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.CancelamentoPojo;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.ConciliacaoPojo;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.ErroPojo;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.FeedBackPojo;
import br.com.sankhya.bh.conciliadora.utils.JSONUtils;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Optional;

public class CancelamentoService extends GenericChainController {

    private final ConciliacaoPojo conciliacaoPojo;
    private ChainResponsability chainCancelamento;
    private ChainResponsability chainLogger;

    public CancelamentoService(String est, BigDecimal codEmp, BigDecimal codParc) {
        super();
        this.conciliacaoPojo = new ConciliacaoPojo();
        this.conciliacaoPojo.setGeralNuEstabelecimento(est);
        this.conciliacaoPojo.setGeralCodEmp(codEmp);
        this.conciliacaoPojo.setGeralCodParcAdmin(codParc);
    }

    public void buscar(Timestamp dt) throws Exception {
        try {
            super.openTransaction();
            conciliacaoPojo.setCancelamentoData(dt);
            processarCancelamento(conciliacaoPojo);
        }catch (Exception e){
            super.hnd.execWithTX(() -> processarErro(conciliacaoPojo, e));
        }finally {
            super.closeTransaction();
        }
    }

    public void buscar(Timestamp dt, String nsu, String tid) throws Exception {
        HashMap<String,String> filter = new HashMap<>();
        if(nsu != null && !nsu.isEmpty())
            filter.put("Nsu", String.format(" eq '%s' ", nsu));
        if(tid != null && !tid.isEmpty())
            filter.put("Tid", String.format(" eq '%s' ", tid));
        this.conciliacaoPojo.setCancelamentoPaginacaoFilter(filter);
        buscar(dt);
    }

    private void processarCancelamento(ConciliacaoPojo conciliacaoPojo) throws Exception {

        ConciliacaoFactory.getBuscaCancelamento().run(conciliacaoPojo);

        JsonElement cancelamentoResponseBody = conciliacaoPojo.getCancelamentoResponseBody();

        Optional<JsonArray> listaCancelamentos = getListaCancelamentos(cancelamentoResponseBody);

        if (listaCancelamentos.isPresent()){

            for (JsonElement p : listaCancelamentos.get()) {

                CancelamentoPojo CancelamentoPojo = JSONUtils.fromJson(p.toString(), CancelamentoPojo.class);
                conciliacaoPojo.setCancelamentoPojo(CancelamentoPojo);

                try{
                    super.hnd.execWithTX( () -> processar(conciliacaoPojo) );
                }catch (Exception e){
                    super.hnd.execWithTX(() -> processarFalha(conciliacaoPojo, e));
                }

            }
        }
    }

    /**
     * Retorna a lista de Cancelamentos contidos na resposta da API da conciliadora.
     * @param pgResBody ResponseJson recebido na busca por Cancelamentos da API conciliadora.
     * @return Optional com array de Cancelamentos, se a API tiver retornado.
     */
    private Optional<JsonArray> getListaCancelamentos(JsonElement pgResBody) {
        Optional<JsonArray> cancelamentos = Optional.empty();
        if(pgResBody.isJsonObject() && pgResBody.getAsJsonObject().get("value").isJsonArray()){
            JsonArray arrayOfCancelamentos = pgResBody.getAsJsonObject().get("value").getAsJsonArray();
            if(arrayOfCancelamentos.size() > 0){
                cancelamentos = Optional.of(arrayOfCancelamentos);
            }
        }
        return cancelamentos;
    }

    private void processar(ConciliacaoPojo conciliacaoPojo) throws Exception {
        if(this.chainCancelamento == null){
            this.chainCancelamento = ConciliacaoFactory.getCancelamento();
            this.chainCancelamento
                .linkWith(ConciliacaoFactory.getLoggerCancelamento());
        }
        this.chainCancelamento.run(conciliacaoPojo);
    }

    private void processarErro(ConciliacaoPojo conciliacaoPojo, Exception e) throws Exception {
        conciliacaoPojo.setGeralErro(new ErroPojo(e.getMessage(), e));
        obterCorrenteLogger().run(conciliacaoPojo);
    }

    private void processarFalha(ConciliacaoPojo conciliacaoPojo, Exception e) throws Exception {
        FeedBackPojo feedBackPojo = new FeedBackPojo().setFalha("Falha ao realizar Cancelamento.", e);
        conciliacaoPojo.setCancelamentoFeedBackPojo(feedBackPojo);
        obterCorrenteLogger().run(conciliacaoPojo);
    }

    private ChainResponsability obterCorrenteLogger() {
        if(this.chainLogger == null){
            this.chainLogger = ConciliacaoFactory.getLoggerCancelamento();
        }
        return this.chainLogger;
    }

}

