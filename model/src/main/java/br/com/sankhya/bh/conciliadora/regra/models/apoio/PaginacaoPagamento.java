package br.com.sankhya.bh.conciliadora.regra.models.apoio;

import br.com.sankhya.bh.conciliadora.api.controllers.PagamentoAPIController;
import br.com.sankhya.bh.conciliadora.regra.commons.ChainResponsability;
import br.com.sankhya.bh.conciliadora.regra.commons.EntityNames;
import br.com.sankhya.bh.conciliadora.regra.dao.GenericDAO;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.ConciliacaoPojo;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.PaginacaoPojo;
import br.com.sankhya.bh.conciliadora.utils.ExceptionUtils;
import br.com.sankhya.bh.conciliadora.utils.TimeStampUtils;
import br.com.sankhya.jape.vo.DynamicVO;
import com.google.gson.JsonElement;

import java.sql.Timestamp;
import java.util.HashMap;

public class PaginacaoPagamento extends ChainResponsability {

    private JsonElement response;

    @Override
    public boolean run(ConciliacaoPojo conciliacaoPojo) throws Exception {
        carregarDadosEmpresa(conciliacaoPojo);
        carregarDadosPaginacao(conciliacaoPojo);
        runNext(conciliacaoPojo);
        return true;

    }

    private void carregarDadosEmpresa(ConciliacaoPojo conciliacaoPojo) throws Exception {
        DynamicVO empVO = GenericDAO.findByPkJape(EntityNames.EMPRESA, conciliacaoPojo.getGeralCodEmp());
        conciliacaoPojo.setGeralEmpresaVO(empVO);
        conciliacaoPojo.setPagamentoCnpj(empVO.asString("CGC"));
    }

    public void carregarDadosPaginacao(ConciliacaoPojo conciliacaoPojo) throws Exception {

        response = PagamentoAPIController.buscar(
            getFilters(conciliacaoPojo),
            getQuerys(conciliacaoPojo)
        );

        System.out.println("Response recebido"+ response);
        if(response.isJsonObject()){

            conciliacaoPojo.setPagamentoResponseBody(response.getAsJsonObject());

            boolean temError = response.getAsJsonObject().get("error") != null;
            if(temError)
                throw new Exception(response.getAsJsonObject().get("error").toString());

            Integer countRegistros = response.getAsJsonObject()
                .get("@odata.count")
                .getAsInt();

            PaginacaoPojo paginacaoPojo = new PaginacaoPojo();
            paginacaoPojo.setQtdRegistros(countRegistros);
            conciliacaoPojo.setPagamentoPaginacaoPojo(paginacaoPojo);

        }else{
            ExceptionUtils.disparaErro("Não foi possível tratar a resposta da API. Verifique no repositório.");
        }

    }

    private HashMap<String,String> getFilters(ConciliacaoPojo conciliacaoPojo){
        HashMap<String, String> filter = conciliacaoPojo.getPagamentoPaginacaoFilter();

        boolean filtroJaPreenchido = filter != null && !filter.isEmpty();

        if (!filtroJaPreenchido) {
            Timestamp data = conciliacaoPojo.getPagamentoDataSolicitada();
            filter = new HashMap<>();
            filter.put("DataPagamento", String.format("eq %s", TimeStampUtils.formataYYYYMMDD(data)));
            conciliacaoPojo.setPagamentoPaginacaoFilter(filter);
        }

        // filtros globais
        String cnpj = conciliacaoPojo.getPagamentoCnpj();
        filter.put("CNPJ", String.format("eq '%s'", cnpj));

        String estabelecimento = conciliacaoPojo.getGeralNuEstabelecimento();
        filter.put("Estabelecimento", String.format("eq '%s'", estabelecimento));
        //filter.put("TipoTransacao", "eq 'Pagamento'");
        filter.put("idTipoTransacao", String.format("eq %s", conciliacaoPojo.getTipoPagamento()));
        return filter;
    }

    private HashMap<String,String> getQuerys(ConciliacaoPojo conciliacaoPojo){
        HashMap<String,String> querys = new HashMap<>();
        querys.put("$count", "=true");
        return querys;
    }

}
