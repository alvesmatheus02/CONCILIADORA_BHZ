package br.com.sankhya.bh.conciliadora.regra.services;

import br.com.sankhya.bh.conciliadora.regra.commons.*;
import br.com.sankhya.bh.conciliadora.regra.dao.GenericDAO;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.*;
import br.com.sankhya.bh.conciliadora.utils.JSONUtils;
import br.com.sankhya.bh.conciliadora.utils.NaoHaRegistroException;
import br.com.sankhya.jape.vo.DynamicVO;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.sankhya.util.BigDecimalUtil;
import org.jetbrains.annotations.Nullable;

import java.math.BigDecimal;
import java.net.SocketTimeoutException;
import java.sql.Timestamp;
import java.util.Collections;
import java.util.HashMap;
import java.util.Optional;

public class PagamentoService extends GenericChainController {

    private final ConciliacaoPojo conciliacaoPojo;
    private ChainResponsability chainPagamento;
    private ChainResponsability chainLogger;

    public PagamentoService(String est, BigDecimal codEmp, BigDecimal codParc) {
        this.conciliacaoPojo = new ConciliacaoPojo();
        this.conciliacaoPojo.setGeralNuEstabelecimento(est);
        this.conciliacaoPojo.setGeralCodEmp(codEmp);
        this.conciliacaoPojo.setGeralCodParcAdmin(codParc);
        this.conciliacaoPojo.setEhParaConciliar(Constantes.ehParaConciliar());
    }

    public void buscar(Timestamp dt) throws Exception {
        try {
            super.openTransaction();
            carregarDadosEmpresa(conciliacaoPojo);
            carregarDadosDoEstabelecimento(conciliacaoPojo);
            conciliacaoPojo.setPagamentoDataSolicitada(dt);
            conciliacaoPojo.setTipoPagamento("1");
            PaginacaoPojo pgPojo = buscarDadosDePaginacao(conciliacaoPojo);
            while (pgPojo.next()) {
                processarPagamentoPorPagina(conciliacaoPojo);
            }
            super.hnd.execWithTX(() -> gravarDataProcessamento(dt));
        }catch (SocketTimeoutException e){
            super.hnd.execWithTX(() -> {
                processarErro(conciliacaoPojo, e);
            });
        } catch (Exception e){
            super.hnd.execWithTX(() -> {
                processarErro(conciliacaoPojo, e);
                gravarDataProcessamento(dt);
            });
        }finally {
            super.closeTransaction();
        }
    }
    /**
     * Busca os dados da Empresa.
     * Só é necessário buscar uma vez, pois o estabelecimento não muda por interação do loop
     * @param conciliacaoPojo
     * @throws Exception
     */
    private void carregarDadosEmpresa(ConciliacaoPojo conciliacaoPojo) throws Exception {
        if(conciliacaoPojo.getGeralEmpresaVO()==null) {
            DynamicVO empVO = GenericDAO.findByPkJape(EntityNames.EMPRESA, conciliacaoPojo.getGeralCodEmp());
            conciliacaoPojo.setGeralEmpresaVO(empVO);
            conciliacaoPojo.setRastreioCnpj(empVO.asString("CGC"));
        }
    }

    /**
     * Busca os dados do estabelecimento.
     * Só é necessário buscar uma vez, pois o estabelecimento não muda por interação do loop
     * @param c
     * @throws Exception
     */
    private void carregarDadosDoEstabelecimento(ConciliacaoPojo c) throws Exception {
        if(c.getPagamentoEstabelecimentoVO()==null) {
            final DynamicVO estVO = GenericDAO.findByPkJape(EntityNames.AD_ESTABELECIMENTO,
                c.getGeralCodEmp(),
                c.getGeralCodParcAdmin(),
                c.getGeralNuEstabelecimento()
            );
            c.setPagamentoEstabelecimentoVO(estVO);
        }
    }

    public void buscar(Timestamp dt, @Nullable String nsu,@Nullable String tid) throws Exception {
        HashMap<String,String> filter = new HashMap<>();
        if(nsu != null && !nsu.isEmpty() && !nsu.contains("-"))
            filter.put("Nsu", String.format(" eq '%s' ", nsu));
        if(tid != null && !tid.isEmpty() && !tid.contains("-"))
            filter.put("Tid", String.format(" eq '%s' ", tid));
        this.conciliacaoPojo.setPagamentoPaginacaoFilter(filter);
        buscar(dt);
    }

    public void gravarDataProcessamento(Timestamp dt) throws Exception {
        GenericDAO.updateJapeByVO("bhConciliadoraEstabelecimento",
            Collections.singletonMap("DTULTPAG", dt),
            this.conciliacaoPojo.getPagamentoEstabelecimentoVO());
    }

    private void processarPagamentoPorPagina(ConciliacaoPojo conciliacaoPojo) throws Exception {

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
                    super.hnd.execWithTX(() -> {
                        resetarVariaveisPojoPagamento(conciliacaoPojo);
                        processar(conciliacaoPojo);
                    });
                }catch (Exception e){
                    super.hnd.execWithTX(() -> processarFalha(conciliacaoPojo, e));
                }

            }
        }
    }

    /**
     * Reseta as variáveis pojo que são reutilizadas para cada registro financeiro.
     */
    private void resetarVariaveisPojoPagamento(ConciliacaoPojo conciliacaoPojo) {
        conciliacaoPojo.setPagamentoFeedBackPojo(null);
        conciliacaoPojo.setPagamentoFinVO(null);
        conciliacaoPojo.setPagamentoBaixado(null);
        conciliacaoPojo.setPagamentoConciliado(null);
    }

    private PaginacaoPojo buscarDadosDePaginacao(ConciliacaoPojo conciliacaoPojo) throws Exception {
        carregarPaginacao(conciliacaoPojo);
        PaginacaoPojo pgPojo = conciliacaoPojo.getPagamentoPaginacaoPojo();

        if(!pgPojo.temRegistros())
            throw new NaoHaRegistroException(Constantes.ERRO_PAGAMENTOS_REGISTROS_NAO_ENCONTRADOS);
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
            this.chainPagamento = ConciliacaoFactory.getRastreio();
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
        conciliacaoPojo.setGeralErro(new ErroPojo(e.getMessage()+"-"+conciliacaoPojo.getPagamentoDataSolicitada(), e));
        obterCorrenteLogger().run(conciliacaoPojo);
    }

    private void processarFalha(ConciliacaoPojo conciliacaoPojo, Exception e) throws Exception {
        FeedBackPojo feedBackPojo = new FeedBackPojo().setFalha("Falha ao realizar pagamento.", e);
        conciliacaoPojo.setPagamentoFeedBackPojo(feedBackPojo);
        obterCorrenteLogger().run(conciliacaoPojo);
    }

    private ChainResponsability obterCorrenteLogger() {
        if(this.chainLogger == null){
            this.chainLogger = ConciliacaoFactory.getLoggerPagamento();
        }
        return this.chainLogger;
    }
}

