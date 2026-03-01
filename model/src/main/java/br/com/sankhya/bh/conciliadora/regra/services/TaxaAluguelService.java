package br.com.sankhya.bh.conciliadora.regra.services;

import br.com.lugh.performance.ExtensaoLogger;
import br.com.sankhya.bh.conciliadora.regra.commons.ChainResponsability;
import br.com.sankhya.bh.conciliadora.regra.commons.ConciliacaoFactory;
import br.com.sankhya.bh.conciliadora.regra.commons.Constantes;
import br.com.sankhya.bh.conciliadora.regra.commons.GenericChainController;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.*;
import br.com.sankhya.bh.conciliadora.utils.JSONUtils;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import org.jetbrains.annotations.Nullable;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Optional;

public class TaxaAluguelService extends GenericChainController {

    private final ConciliacaoPojo conciliacaoPojo;
    private ChainResponsability chainPagamento;
    private ChainResponsability chainLogger;
    private ExtensaoLogger logger = ExtensaoLogger.getLogger();

    public TaxaAluguelService(String est, BigDecimal codEmp, BigDecimal codParc) {
        this.conciliacaoPojo = new ConciliacaoPojo();
        this.conciliacaoPojo.setGeralNuEstabelecimento(est);
        this.conciliacaoPojo.setGeralCodEmp(codEmp);
        this.conciliacaoPojo.setGeralCodParcAdmin(codParc);
        this.conciliacaoPojo.setEhParaConciliar(Constantes.ehParaConciliar());
    }

    public void buscar(Timestamp dt) throws Exception {
        try {
            super.openTransaction();
            conciliacaoPojo.setPagamentoDataSolicitada(dt);
            conciliacaoPojo.setTipoPagamento("4");
            PaginacaoPojo pgPojo = buscarDadosDePaginacao(conciliacaoPojo);
            while (pgPojo.next()) {
                processarTaxaPorPagina(conciliacaoPojo);
            }
        }catch (Exception e){
            super.hnd.execWithTX(() -> processarErro(conciliacaoPojo, e));
        }finally {
            super.closeTransaction();
        }
    }

    public void buscar(Timestamp dt, @Nullable String nsu,@Nullable String tid) throws Exception {
        HashMap<String,String> filter = new HashMap<>();
        if(nsu != null && !nsu.isEmpty())
            filter.put("Nsu", String.format(" eq '%s' ", nsu));
        if(tid != null && !tid.isEmpty())
            filter.put("Tid", String.format(" eq '%s' ", tid));
        this.conciliacaoPojo.setPagamentoPaginacaoFilter(filter);
        buscar(dt);
    }

    private void processarTaxaPorPagina(ConciliacaoPojo conciliacaoPojo) throws Exception {

        final ChainResponsability buscaPagamentosPorPagina = ConciliacaoFactory.getBuscaPagamento();

        // carrega pagamentos utilizando a paginacao
        buscaPagamentosPorPagina.run(conciliacaoPojo);

        JsonElement pagamentoResponseBody = conciliacaoPojo.getPagamentoResponseBody();

        Optional<JsonArray> listaPagamentos = getListaPagamentos(pagamentoResponseBody);

        if (listaPagamentos.isPresent()){

            for (JsonElement p : listaPagamentos.get()) {

                PagamentoPojo pagamentoPojo = JSONUtils.fromJson(p.toString(), PagamentoPojo.class);
                conciliacaoPojo.setPagamentoPojo(pagamentoPojo);

                try{
                    super.hnd.execWithTX( () -> processar(conciliacaoPojo) );
                }catch (Exception e){
                    super.hnd.execWithTX(() -> processarFalha(conciliacaoPojo, e));
                }

            }
        }
    }

    private PaginacaoPojo buscarDadosDePaginacao(ConciliacaoPojo conciliacaoPojo) throws Exception {
        carregarPaginacao(conciliacaoPojo);
        PaginacaoPojo pgPojo = conciliacaoPojo.getPagamentoPaginacaoPojo();

        if(!pgPojo.temRegistros())
            throw new IllegalStateException(Constantes.ERRO_PAGAMENTOS_REGISTROS_NAO_ENCONTRADOS);
        return pgPojo;
    }

    /**
     * Capaz de buscar e armazenar no objeto mensageiro (pojo), dados sobre a quantidade de registros disponíveis na API.
     * Estes dados leva em consideração os filtros repassados para o pojo, como estabelecimento, data e etc.
     * @param conciliacaoPojo Objeto mensageiro com os dados de paginação.
     */
    private void carregarPaginacao(ConciliacaoPojo conciliacaoPojo) throws Exception {
        ConciliacaoFactory.getPaginacaoPagamento().run(conciliacaoPojo);
    }

    /**
     * Retorna a lista de pagamentos contidos na resposta da API da conciliadora.
     * @param pgResBody ResponseJson recebido na busca por pagamentos da API conciliadora.
     * @return Optional com array de pagamentos, se a API tiver retornado.
     */
    private Optional<JsonArray> getListaPagamentos(JsonElement pgResBody) {
        Optional<JsonArray> pagamentos = Optional.empty();
        if(pgResBody.isJsonObject() && pgResBody.getAsJsonObject().get("value").isJsonArray()){
            JsonArray arrayOfPagamentos = pgResBody.getAsJsonObject().get("value").getAsJsonArray();
            if(arrayOfPagamentos.size() > 0){
                pagamentos = Optional.of(arrayOfPagamentos);
            }
        }
        return pagamentos;
    }

    /**
     * Retorna os objetos necessários para processar os pagamentos retornados pela conciliadora.
     * Um a Um, os objetos são processados levando em consideração os dados armazenados no objeto mensageiro,
     * @return Objetos encadeados para processamento do pagamento no Sankhya.
     */
    private ChainResponsability obterCorrenteProcessamento() {
        if(this.chainPagamento == null){
            this.chainPagamento = ConciliacaoFactory.getNovoFinanceiro();
            this.chainPagamento
                .linkWith(ConciliacaoFactory.getBaixa())
                .linkWith(ConciliacaoFactory.getConciliacao())
                .linkWith(ConciliacaoFactory.getLoggerPagamento());
        }
        return this.chainPagamento;
    }

    private void processar(ConciliacaoPojo conciliacaoPojo) throws Exception {
        this.chainPagamento = obterCorrenteProcessamento();
        this.chainPagamento.run(conciliacaoPojo);
    }

    private void processarErro(ConciliacaoPojo conciliacaoPojo, Exception e) throws Exception {
        conciliacaoPojo.setGeralErro(new ErroPojo(e.getMessage(), e));
        obterCorrenteLogger().run(conciliacaoPojo);
        if(e instanceof IllegalArgumentException ||e instanceof IllegalStateException){
            logger.info(e.getMessage(), e);
        }else{
            logger.severe(e.getMessage(), e);
        }
    }

    private void processarFalha(ConciliacaoPojo conciliacaoPojo, Exception e) throws Exception {
        FeedBackPojo feedBackPojo = new FeedBackPojo().setFalha("Falha ao realizar pagamento.", e);
        conciliacaoPojo.setPagamentoFeedBackPojo(feedBackPojo);
        obterCorrenteLogger().run(conciliacaoPojo);
        if(e instanceof IllegalArgumentException ||e instanceof IllegalStateException){
            logger.info("Falha ao realizar pagamento.", e);
        }else{
            logger.severe("Falha ao realizar pagamento.", e);
        }
    }

    private ChainResponsability obterCorrenteLogger() {
        if(this.chainLogger == null){
            this.chainLogger = ConciliacaoFactory.getLoggerPagamento();
        }
        return this.chainLogger;
    }
}

