package br.com.sankhya.bh.conciliadora.regra.models.apoio;

import br.com.sankhya.bh.conciliadora.regra.commons.ChainResponsability;
import br.com.sankhya.bh.conciliadora.regra.commons.EntityNames;
import br.com.sankhya.bh.conciliadora.regra.commons.interfaces.RegraLogger;
import br.com.sankhya.bh.conciliadora.regra.dao.GenericDAO;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.ConciliacaoPojo;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.FeedBackPojo;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.PagamentoPojo;
import br.com.sankhya.bh.conciliadora.utils.ExceptionUtils;
import br.com.sankhya.bh.conciliadora.utils.FileUtils;
import br.com.sankhya.bh.conciliadora.utils.SkwUtils;
import br.com.sankhya.bh.conciliadora.utils.TimeStampUtils;
import com.sankhya.util.BigDecimalUtil;

import java.io.File;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;

public class LoggerPagamento extends ChainResponsability implements RegraLogger {

    private final String PATH_ARQUIVOS = "conciliadora/pagamento";

    @Override
    public boolean run(ConciliacaoPojo conciliacaoPojo) throws Exception {
        if (conciliacaoPojo.getGeralErro() != null) {
            gravarErroGeral(conciliacaoPojo);
        } else {
            gravarFeedBack(conciliacaoPojo);
        }
        return false;
    }

    @Override
    public void gravarFeedBack(ConciliacaoPojo c) throws Exception {

        boolean arquivoJaCriado = c.getPagamentoArquivoJaCriado() != null && c.getPagamentoArquivoJaCriado() == Boolean.TRUE;
        if (!arquivoJaCriado)
            criarLogEmArquivo(c, PATH_ARQUIVOS, c.getPagamentoResponseBody().toString());

        HashMap<String, Object> chaves = new HashMap<>();
        chaves.put("CODEMP", c.getGeralCodEmp());
        chaves.put("CODPARCADMIN", c.getGeralCodParcAdmin());
        chaves.put("ESTABELECIMENTO", c.getGeralNuEstabelecimento());

        PagamentoPojo pagamentoPojo = c.getPagamentoPojo();

        String tid = pagamentoPojo.getTid() == null ? "0" : pagamentoPojo.getTid();
        String nsu = pagamentoPojo.getNsu();
        BigDecimal parcela = BigDecimalUtil.getValueOrZero(pagamentoPojo.getParcela());

        chaves.put("TID", tid);
        chaves.put("NSU", nsu);
        chaves.put("PARCELA", parcela);

        HashMap<String, Object> values = new HashMap<>();
        values.put("DATA", pagamentoPojo.getDataPagamento());

        final FeedBackPojo pagamentoFeedBackPojo = c.getPagamentoFeedBackPojo();
        String retorno = String.format("%s%n%n%s", pagamentoFeedBackPojo.toString(), c.getPagamentoPojo().toString());
        retorno = new String(retorno.getBytes(StandardCharsets.US_ASCII), StandardCharsets.ISO_8859_1);
        values.put("RETORNO", SkwUtils.cortarString(retorno, 4000).toCharArray());

        values.put("SUCESSO", SkwUtils.booleanToSOuN(pagamentoFeedBackPojo.getSucesso()));
        values.put("LOCALIZADO", SkwUtils.booleanToSOuN((Boolean) SkwUtils.isnull(c.getGeralRastreado(), false)));
        values.put("BAIXADO", SkwUtils.booleanToSOuN((Boolean) SkwUtils.isnull(c.getPagamentoBaixado(), false)));
        values.put("CONCILIACAO", SkwUtils.booleanToSOuN((Boolean) SkwUtils.isnull(c.getPagamentoConciliado(), false)));

        final Boolean ehLocacaoPontoVenda = (Boolean) SkwUtils.isnull(c.getPagamentoLocacaoPontoVenda(), false);
        values.put("LOCPONTOVENDA", SkwUtils.booleanToSOuN(ehLocacaoPontoVenda));

        if (pagamentoFeedBackPojo.temErro())
            values.put("STACK", ExceptionUtils.getStack(pagamentoFeedBackPojo.getException(), 4000).toCharArray());
        else
            values.put("STACK", "");


        if(c.getPagamentoFinVO()!=null) {
            values.put("NUFIN", c.getPagamentoFinVO().asBigDecimalOrZero("NUFIN"));
        } else {
            values.put("NUFIN", null);
        }

        GenericDAO.updateOrCreateJape(EntityNames.AD_EST_PAGAMENTO, chaves, values);
    }

    @Override
    public void gravarErroGeral(ConciliacaoPojo c) throws Exception {
        HashMap<String, Object> values = new HashMap<>();
        values.put("CODEMP", c.getGeralCodEmp());
        values.put("CODPARCADMIN", c.getGeralCodParcAdmin());
        values.put("ESTABELECIMENTO", c.getGeralNuEstabelecimento());
        values.put("REGISTRO", SkwUtils.cortarString(c.toString(), 4000).toCharArray());
        values.put("STACK", ExceptionUtils.getStack(c.getGeralErro().getException(), 4000).toCharArray());

        GenericDAO.createJape(EntityNames.AD_LOGGER, values);
    }


    private void criarLogEmArquivo(ConciliacaoPojo c, String path, String conteudo) throws Exception {
        //:todo se o arquivo existir, não recria-lo...
        File f = new File(path);
        if (!f.exists())
            f.mkdirs();
        FileUtils fileUtils = new FileUtils();
        fileUtils.criarArquivo(
            String.format(
                "%s/Dia%s_Empresa%s_Est%s_%s.xml",
                path,
                TimeStampUtils.formata(c.getPagamentoDataSolicitada(), "ddMMyyyy"),
                c.getGeralCodEmp(),
                c.getGeralNuEstabelecimento(),
                c.getPagamentoPojo().getIdTipoTransacao()
            ),
            conteudo
        );
        c.setPagamentoArquivoJaCriado(true);
    }

    @Override
    public void gravarFalha(ConciliacaoPojo conciliacaoPojo) {
    }

    public static void limparLogsObsoletos(BigDecimal dias) throws Exception {
        GenericDAO.delete(EntityNames.AD_EST_PAGAMENTO, "(dbDate() - ?) >= DATA ", dias);
    }
}
