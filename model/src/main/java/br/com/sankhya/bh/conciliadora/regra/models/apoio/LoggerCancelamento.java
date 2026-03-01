package br.com.sankhya.bh.conciliadora.regra.models.apoio;

import br.com.sankhya.bh.conciliadora.regra.commons.ChainResponsability;
import br.com.sankhya.bh.conciliadora.regra.commons.EntityNames;
import br.com.sankhya.bh.conciliadora.regra.commons.interfaces.RegraLogger;
import br.com.sankhya.bh.conciliadora.regra.dao.GenericDAO;
import br.com.sankhya.bh.conciliadora.regra.models.pojo.ConciliacaoPojo;
import br.com.sankhya.bh.conciliadora.utils.ExceptionUtils;
import br.com.sankhya.bh.conciliadora.utils.FileUtils;
import br.com.sankhya.bh.conciliadora.utils.SkwUtils;
import br.com.sankhya.bh.conciliadora.utils.TimeStampUtils;
import br.com.sankhya.modelcore.util.SWRepositoryUtils;

import java.io.File;
import java.math.BigDecimal;
import java.util.HashMap;

public class LoggerCancelamento extends ChainResponsability implements RegraLogger {

    private final String PATH_ARQUIVOS = "conciliadora/cancelamento";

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
        criarLogEmArquivo(c, PATH_ARQUIVOS, c.getCancelamentoResponseBody().toString());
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
        FileUtils fileUtils = new FileUtils();

        File f = new File(SWRepositoryUtils.getFile(""), path);
        if (!f.exists())
            f.mkdirs();

        fileUtils.criarArquivo(
            String.format(
                "%s/Dia%s_Empresa%s_Est%s.xml",
                path,
                TimeStampUtils.formata(c.getCancelamentoData(), "ddMMyyyy"),
                c.getGeralCodEmp(),
                c.getGeralNuEstabelecimento()
            ),
            conteudo
        );
    }

    @Override
    public void gravarFalha(ConciliacaoPojo conciliacaoPojo) {
    }

    public static void limparLogsObsoletos(BigDecimal dias) throws Exception {
        GenericDAO.delete(EntityNames.AD_EST_CANCELAMENTO, "(dbDate() - ?) >= DATA ", dias);
    }

}
