package br.com.sankhya.bh.conciliadora.regra.models.apoio;

import br.com.sankhya.bh.conciliadora.api.models.pojo.Pagamentos;
import br.com.sankhya.bh.conciliadora.regra.commons.ChainResponsability;
import br.com.sankhya.bh.conciliadora.regra.commons.EntityNames;
import br.com.sankhya.bh.conciliadora.regra.commons.interfaces.RegraLogger;
import br.com.sankhya.bh.conciliadora.regra.dao.GenericDAO;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.ConciliacaoPojo;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.FeedBackPojo;
import br.com.sankhya.bh.conciliadora.utils.ExceptionUtils;
import br.com.sankhya.bh.conciliadora.utils.FileUtils;
import br.com.sankhya.bh.conciliadora.utils.SkwUtils;
import br.com.sankhya.bh.conciliadora.utils.TimeStampUtils;
import br.com.sankhya.jape.vo.DynamicVO;

import java.io.File;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Optional;

public class LoggerAluguelPontoVenda extends ChainResponsability implements RegraLogger {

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

        HashMap<String, Object> chaves = new HashMap<>();
        chaves.put("CODEMP", c.getGeralCodEmp());
        chaves.put("CODPARCADMIN", c.getGeralCodParcAdmin());
        chaves.put("ESTABELECIMENTO", c.getGeralNuEstabelecimento());

        Pagamentos vendasNaoEnviadasPojo = c.getVendasNaoEnviadasPojo();

        String tid = vendasNaoEnviadasPojo.getTid() == null ? "0" : vendasNaoEnviadasPojo.getTid();
        String nsu = vendasNaoEnviadasPojo.getNsu();
        BigDecimal parcela = BigDecimal.valueOf(vendasNaoEnviadasPojo.getParcela());

        chaves.put("TID", tid);
        chaves.put("NSU", nsu);
        chaves.put("PARCELA", parcela);

        HashMap<String, Object> values = new HashMap<>();
        values.put("DATA", vendasNaoEnviadasPojo.getDataVenda());

        final FeedBackPojo aluguelPVFeedBackPojo = c.getAluguelPontoVendaFeedBackPojo();
        String retorno = String.format("%s%n%n%s", aluguelPVFeedBackPojo.toString(),
            c.getVendasNaoEnviadasPojo().toString());
        values.put("RETORNO", SkwUtils.cortarString(retorno, 4000).toCharArray());

        values.put("SUCESSO", SkwUtils.booleanToSOuN(aluguelPVFeedBackPojo.getSucesso()));
        values.put("LOCPONTOVENDA", "S");

        if (aluguelPVFeedBackPojo.temErro())
            values.put("STACK", ExceptionUtils.getStack(aluguelPVFeedBackPojo.getException(), 4000).toCharArray());
        else
            values.put("STACK", "");

        Optional<DynamicVO> finVO = Optional.ofNullable(c.getPagamentoFinVO());
        finVO.ifPresent(vo -> values.put("NUFIN", vo.asBigDecimalOrZero("NUFIN")));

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
